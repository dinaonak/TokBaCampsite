package controller;

import dao.ComplaintDA;
import dao.MaintenanceDA;
import dao.PhotoEvidenceDA;
import dao.ReservationDA;
import model.Complaint;
import model.MaintenanceTask;
import model.PhotoEvidence;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller handling customer complaints, photo evidence uploads, and admin responses.
 */
@WebServlet(name = "ComplaintHandler", urlPatterns = {"/ComplaintHandler", "/ComplaintServlet", "/AdminFeedbackServlet"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class ComplaintHandler extends HttpServlet {
    private final ComplaintDA complaintDA = new ComplaintDA();
    private final MaintenanceDA maintenanceDA = new MaintenanceDA();
    private final PhotoEvidenceDA photoDA = new PhotoEvidenceDA();
    private final ReservationDA reservationDA = new ReservationDA();
    private final ReviewHandler reviewHandler = new ReviewHandler();

    public Complaint fileComplaint(int custID, String custName, int reservationID, String loc, String date, String category, String desc, String urgency, String photoName) {
        Complaint c = new Complaint();
        c.setCustomerID(custID);
        c.setCustomerName(custName);
        c.setReservationID(reservationID);
        c.setCampsiteLocation(loc);
        c.setIncidentDate(date);
        c.setCategoryClassification(category);
        c.setDescription(desc);
        c.setUrgencyLevel(urgency);
        c.setEvidencePhoto(photoName);
        c.setStatus("Pending");
        return complaintDA.saveComplaint(c) ? c : null;
    }

    public Complaint fileComplaint(int custID, String custName, String loc, String date, String category, String desc, String urgency, String photoName) {
        return fileComplaint(custID, custName, 0, loc, date, category, desc, urgency, photoName);
    }

    public void populateComplaintForm(HttpServletRequest req, int custId) {
        req.setAttribute("myBookings", reservationDA.findByCustomerID(custId));
        List<Complaint> myComplaints = complaintDA.findByCustomerID(custId);
        req.setAttribute("myComplaints", myComplaints);
        Map<Integer, Boolean> complainedMap = new HashMap<Integer, Boolean>();
        for (Complaint cp : myComplaints) {
            if (cp.getReservationID() > 0) {
                complainedMap.put(cp.getReservationID(), Boolean.TRUE);
            }
        }
        req.setAttribute("complainedBookingIds", complainedMap);
    }

    public PhotoEvidence attachPhotoEvidence(int complaintID, byte[] fileData, String fileFormat, String fileName) {
        PhotoEvidence p = new PhotoEvidence();
        p.setComplaintID(complaintID);
        p.setFileData(fileData);
        p.setFileFormat(fileFormat);
        p.setFileSize(fileData != null ? fileData.length : 0);
        p.setFileName(fileName);
        photoDA.saveEvidence(p);
        return p;
    }

    public boolean resolveComplaint(int complaintID, String adminResponse, String status) {
        Complaint c = complaintDA.findByID(complaintID);
        if (c == null) return false;
        c.setAdminResponse(adminResponse);
        if (status != null && !status.isEmpty()) {
            c.setStatus(status);
        }
        return complaintDA.updateComplaint(c);
    }

    public boolean updateStatus(int complaintID, String status) {
        Complaint c = complaintDA.findByID(complaintID);
        if (c == null) return false;
        c.setStatus(status != null && !status.isEmpty() ? status : "Pending");
        return complaintDA.updateComplaint(c);
    }

    /** Maps a complaint category to the standardized MaintenanceTask category. */
    private static String mapMaintenanceCategory(String complaintCategory) {
        if ("Infrastructure".equalsIgnoreCase(complaintCategory)
                || "Utility Breakdown".equalsIgnoreCase(complaintCategory)
                || "Structural Damage".equalsIgnoreCase(complaintCategory)
                || "Specific Infrastructure Repair".equalsIgnoreCase(complaintCategory)) {
            return "Infrastructure";
        }
        if ("Safety".equalsIgnoreCase(complaintCategory)
                || "Environmental Safety Hazard".equalsIgnoreCase(complaintCategory)
                || "Safety Mitigation Hazards".equalsIgnoreCase(complaintCategory)) {
            return "Safety";
        }
        return "Environment";
    }

    /** Automatically creates a MaintenanceTask linked to the given complaint if one does not already exist. */
    public MaintenanceTask createMaintenanceFromComplaint(Complaint c, String actorName) {
        if (c == null) return null;
        MaintenanceTask existing = maintenanceDA.findByComplaintID(c.getComplaintID());
        if (existing != null) return existing;

        MaintenanceTask t = new MaintenanceTask();
        t.setComplaintID(c.getComplaintID());
        t.setTargetType(c.getCampsiteLocation() != null ? c.getCampsiteLocation() : "General");
        t.setCategory(mapMaintenanceCategory(c.getCategoryClassification()));
        String urgency = c.getUrgencyLevel();
        t.setPriorityLevel(("High".equalsIgnoreCase(urgency) || "Medium".equalsIgnoreCase(urgency) || "Low".equalsIgnoreCase(urgency))
                ? urgency : "Medium");
        t.setTargetScheduledDate(LocalDate.now().toString());
        String loc = c.getCampsiteLocation() != null ? c.getCampsiteLocation() : "";
        t.setTaskDescription("[Complaint #" + c.getComplaintID() + (loc.isEmpty() ? "" : " - " + loc) + "] " + c.getDescription());
        t.setExecutionStatus("Pending");
        t.addHistory(LocalDate.now().toString(), "Pending",
                actorName != null && !actorName.isEmpty() ? actorName : "Admin",
                "Auto-inserted from Complaint #" + c.getComplaintID() + ".");
        return maintenanceDA.saveTask(t) ? t : null;
    }

    private void loadAdminComplaints(HttpServletRequest req, String cq, String status) {
        req.setAttribute("complaints", filterComplaints(cq, status));
        req.setAttribute("maintenanceMap", maintenanceDA.findComplaintTaskMap());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String view = req.getParameter("view");
        int id = parseInt(req.getParameter("id"), 0);

        if ("respond".equals(view) && id > 0) {
            Complaint cp = complaintDA.findByID(id);
            req.setAttribute("complaint", cp);
            if (cp != null) {
                req.setAttribute("linkedTask", maintenanceDA.findByComplaintID(cp.getComplaintID()));
            }
            req.getRequestDispatcher("/admin/RespondForm.jsp").forward(req, resp);
            return;
        }
        if ("/AdminFeedbackServlet".equals(req.getServletPath()) || "complaints".equals(view)) {
            loadAdminComplaints(req, req.getParameter("cq"), req.getParameter("status"));
            req.setAttribute("reviews", reviewHandler.filterReviews(req.getParameter("q"), req.getParameter("rating"), true));
            req.getRequestDispatcher("/admin/ViewComplaintForm.jsp").forward(req, resp);
            return;
        }
        User user = (User) req.getSession().getAttribute("user");
        if (user != null) {
            populateComplaintForm(req, user.getUserID());
        } else {
            req.setAttribute("myBookings", java.util.Collections.emptyList());
            req.setAttribute("myComplaints", java.util.Collections.emptyList());
            req.setAttribute("complainedBookingIds", java.util.Collections.emptyMap());
        }
        req.getRequestDispatcher("/ComplaintForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("hideReview".equals(action) || "deleteReview".equals(action)) {
            reviewHandler.doPost(req, resp);
            return;
        }

        if ("sendToMaintenance".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            Complaint cp = complaintDA.findByID(id);
            if (cp == null) {
                req.setAttribute("error", "Complaint not found.");
            } else if (maintenanceDA.findByComplaintID(id) != null) {
                req.setAttribute("success", "This complaint is already in the maintenance task list.");
            } else {
                User adminUser = (User) req.getSession().getAttribute("user");
                String actor = adminUser != null ? adminUser.getFullName() : "Admin";
                MaintenanceTask createdTask = createMaintenanceFromComplaint(cp, actor);
                if (createdTask != null) {
                    req.setAttribute("success", "Complaint #" + id + " added to Maintenance Task list (#" + createdTask.getMaintenanceID() + ").");
                } else {
                    req.setAttribute("error", "Unable to insert maintenance task into database.");
                }
            }
            loadAdminComplaints(req, req.getParameter("cq"), req.getParameter("filterStatus"));
            req.getRequestDispatcher("/admin/ViewComplaintForm.jsp").forward(req, resp);
            return;
        }

        if ("updateStatus".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            String status = req.getParameter("status");
            if (updateStatus(id, status)) {
                req.setAttribute("success", "Complaint status updated to " + status + ".");
            } else {
                req.setAttribute("error", "Unable to update complaint status in database.");
            }
            loadAdminComplaints(req, null, null);
            req.getRequestDispatcher("/admin/ViewComplaintForm.jsp").forward(req, resp);
            return;
        }

        if ("respond".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            String responseText = req.getParameter("response");
            String status = req.getParameter("status");
            if (responseText == null || responseText.trim().isEmpty()) {
                req.setAttribute("error", "Please write an admin response before saving.");
                req.setAttribute("complaint", complaintDA.findByID(id));
                req.setAttribute("linkedTask", maintenanceDA.findByComplaintID(id));
                req.getRequestDispatcher("/admin/RespondForm.jsp").forward(req, resp);
                return;
            }
            if (resolveComplaint(id, responseText.trim(), status)) {
                String msg = "Complaint response saved.";
                if ("1".equals(req.getParameter("addToMaintenance"))) {
                    User adminUser = (User) req.getSession().getAttribute("user");
                    String actor = adminUser != null ? adminUser.getFullName() : "Admin";
                    MaintenanceTask mt = createMaintenanceFromComplaint(complaintDA.findByID(id), actor);
                    if (mt != null) {
                        msg += " Added to Maintenance Task #" + mt.getMaintenanceID() + ".";
                    }
                }
                req.setAttribute("success", msg);
            } else {
                req.setAttribute("error", "Unable to save complaint response in database.");
            }
            req.setAttribute("complaint", complaintDA.findByID(id));
            loadAdminComplaints(req, null, null);
            req.getRequestDispatcher("/admin/ViewComplaintForm.jsp").forward(req, resp);
            return;
        }

        if ("deleteComplaint".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (complaintDA.deleteComplaint(id)) {
                req.setAttribute("success", "Dispute element cleared from active notification registries.");
            } else {
                req.setAttribute("error", "Unable to remove complaint record.");
            }
            loadAdminComplaints(req, null, null);
            req.getRequestDispatcher("/admin/ViewComplaintForm.jsp").forward(req, resp);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            req.getSession().setAttribute("flashError", "Please sign in before submitting a complaint.");
            req.getSession().setAttribute("redirectAfterLogin", "/ComplaintForm.jsp");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        int custId = user.getUserID();
        String custName = user.getFullName() != null ? user.getFullName() : "Guest Camper";
        int bookingId = parseInt(req.getParameter("bookingId"), 0);
        String zone = req.getParameter("zone");
        String issueDate = req.getParameter("issueDate");
        String category = req.getParameter("category");
        String urgency = req.getParameter("urgency");
        String description = req.getParameter("description");

        model.Reservation ownedBooking = reservationDA.findByID(bookingId);
        if (bookingId <= 0 || ownedBooking == null || ownedBooking.getCustomerID() != custId
                || description == null || description.trim().isEmpty()) {
            req.setAttribute("error", "Please select a valid booking and describe the issue.");
            populateComplaintForm(req, custId);
            req.getRequestDispatcher("/ComplaintForm.jsp").forward(req, resp);
            return;
        }
        if (complaintDA.findByReservationID(bookingId) != null) {
            req.setAttribute("error", "You have already submitted a complaint for booking #" + bookingId + ".");
            populateComplaintForm(req, custId);
            req.getRequestDispatcher("/ComplaintForm.jsp").forward(req, resp);
            return;
        }
        String resCheckIn = ownedBooking.getCheckInDate();
        String resCheckOut = ownedBooking.getCheckOutDate();
        if (issueDate == null || issueDate.trim().isEmpty()
                || (resCheckIn != null && !resCheckIn.isEmpty() && issueDate.trim().compareTo(resCheckIn) < 0)
                || (resCheckOut != null && !resCheckOut.isEmpty() && issueDate.trim().compareTo(resCheckOut) > 0)) {
            req.setAttribute("error", "Complaint date must be within your reservation dates ("
                    + util.DateUtil.format(resCheckIn) + " to " + util.DateUtil.format(resCheckOut) + ").");
            populateComplaintForm(req, custId);
            req.getRequestDispatcher("/ComplaintForm.jsp").forward(req, resp);
            return;
        }

        String savedPhoto = null;
        byte[] bytes = new byte[0];
        String mime = "";
        try {
            Part photoPart = req.getPart("photo");
            if (photoPart != null && photoPart.getSize() > 0) {
                bytes = UploadServlet.readBytes(photoPart);
                mime = photoPart.getContentType();
                savedPhoto = UploadServlet.savePart(photoPart);
            }
        } catch (Exception ignored) {
        }

        Complaint created = fileComplaint(custId, custName, bookingId, zone, issueDate, category, description.trim(), urgency, savedPhoto);
        if (created == null) {
            req.setAttribute("error", "Could not save report to Java DB. Please check the database connection.");
            populateComplaintForm(req, custId);
            req.getRequestDispatcher("/ComplaintForm.jsp").forward(req, resp);
            return;
        }
        if (savedPhoto != null) {
            attachPhotoEvidence(created.getComplaintID(), bytes, mime, savedPhoto);
        }
        resp.sendRedirect(req.getContextPath() + "/ComplaintForm.jsp?status=submitted");
    }

    public List<Complaint> filterComplaints(String q, String status) {
        List<Complaint> out = new ArrayList<Complaint>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        for (Complaint c : complaintDA.findAll()) {
            if (status != null && !status.isEmpty() && !status.equalsIgnoreCase(c.getStatus())) continue;
            if (!lowQ.isEmpty()) {
                boolean match = (c.getDescription() != null && c.getDescription().toLowerCase().contains(lowQ))
                        || (c.getCategoryClassification() != null && c.getCategoryClassification().toLowerCase().contains(lowQ))
                        || (c.getCampsiteLocation() != null && c.getCampsiteLocation().toLowerCase().contains(lowQ));
                if (!match) continue;
            }
            out.add(c);
        }
        return out;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
