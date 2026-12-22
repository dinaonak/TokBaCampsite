package controller;

import dao.AccommodationDA;
import dao.UtilityDA;
import model.Accommodation;
import model.Utility;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling campsite Accommodations and add-on Utilities.
 */
@WebServlet(name = "AccommodationUtilityHandler", urlPatterns = {
        "/AccommodationUtilityHandler", "/AccommodationServlet", "/UtilityServlet"
})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class AccommodationUtilityHandler extends HttpServlet {
    private final AccommodationDA accommodationDA = new AccommodationDA();
    private final UtilityDA utilityDA = new UtilityDA();

    public Accommodation createAccommodation(String name, String type, double mapX, double mapY, int capacity,
            double price, String status) {
        return createAccommodation(name, type, mapX, mapY, capacity, price, status, null);
    }

    public Accommodation createAccommodation(String name, String type, double mapX, double mapY, int capacity,
            double price, String status, String imageAttachment) {
        Accommodation a = new Accommodation(0, name, type, mapX, mapY, capacity, price,
                status.isEmpty() ? "Active" : status);
        a.setPlotSize(Accommodation.defaultSizeForType(type));
        a.setImageAttachment(imageAttachment);
        return accommodationDA.save(a) ? a : null;
    }

    public boolean updateAccommodation(int id, String name, String type, double mapX, double mapY, int capacity,
            double price, String status) {
        return updateAccommodation(id, name, type, mapX, mapY, capacity, price, status, null);
    }

    public boolean updateAccommodation(int id, String name, String type, double mapX, double mapY, int capacity,
            double price, String status, String imageAttachment) {
        Accommodation a = accommodationDA.findByID(id);
        if (a == null)
            return false;
        a.setName(name);
        a.setType(type);
        a.setMaxCapacity(capacity);
        a.setPricePerNight(price);
        a.setMapXPosition(mapX);
        a.setMapYPosition(mapY);
        a.setPlotSize(Accommodation.defaultSizeForType(type));
        if (imageAttachment != null && !imageAttachment.isEmpty()) {
            a.setImageAttachment(imageAttachment);
        }
        a.setStatus(status.isEmpty() ? "Active" : status);
        return accommodationDA.update(a);
    }

    public boolean deleteAccommodation(int id) {
        return accommodationDA.delete(id);
    }

    public Utility createUtility(String name, double fee, String notes, boolean active) {
        Utility u = new Utility(0, name, fee, notes, active ? "Active" : "Inactive");
        return utilityDA.save(u) ? u : null;
    }

    public boolean updateUtility(int id, String name, double fee, String notes, boolean active) {
        Utility u = utilityDA.findByID(id);
        if (u == null)
            return false;
        u.setName(name);
        u.setFee(fee);
        u.setNotes(notes);
        u.setActive(active);
        return utilityDA.update(u);
    }

    public boolean deleteUtility(int id) {
        return utilityDA.delete(id);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String action = req.getParameter("action");
        int id = parseInt(req.getParameter("id"), 0);

        req.setAttribute("allAccommodations", accommodationDA.findAll());
        req.setAttribute("accommodations", filterAccommodations(req.getParameter("q"), req.getParameter("type")));
        req.setAttribute("utilities", filterUtilities(req.getParameter("q")));

        if ("/UtilityServlet".equals(path)) {
            if ("edit".equals(action) && id > 0) {
                req.setAttribute("utility", utilityDA.findByID(id));
            }
            req.getRequestDispatcher("/admin/UtilityForm.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action) && id > 0) {
            req.setAttribute("accommodation", accommodationDA.findByID(id));
        }
        req.getRequestDispatcher("/admin/ManageAccommodationUtilityForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        String action = req.getParameter("action");
        int id = parseInt(req.getParameter("id"), 0);

        if ("/UtilityServlet".equals(path)) {
            if ("delete".equals(action)) {
                // deleteUtility(id);
                // req.setAttribute("success", "Utility deleted.");
                Utility u = utilityDA.findByID(id);
                if (u != null && isInActiveBooking(u.getName(), true)) {
                    req.setAttribute("error", "Cannot delete: this utility is in an active reservation.");
                } else if (deleteUtility(id)) {
                    req.setAttribute("success", "Utility deleted successfully.");
                } else {
                    req.setAttribute("error", "Unable to delete utility.");
                }
            } else {
                String name = trim(req.getParameter("name"));
                double fee = parseDouble(req.getParameter("fee"), -1);
                String notes = trim(req.getParameter("notes"));
                boolean active = req.getParameter("active") != null;
                if (name.isEmpty() || fee < 0) {
                    req.setAttribute("error", "Input validation bounds error. Check price or asset text constraints.");
                    if ("update".equals(action) && id > 0) {
                        req.setAttribute("utility", utilityDA.findByID(id));
                    }
                } else if ("update".equals(action)) {
                    if (updateUtility(id, name, fee, notes, active)) {
                        req.setAttribute("success", "Utility updated successfully.");
                    } else {
                        req.setAttribute("error", "Unable to update utility.");
                    }
                } else {
                    if (createUtility(name, fee, notes, active) != null) {
                        req.setAttribute("success", "Utility added successfully.");
                    } else {
                        req.setAttribute("error", "Unable to save utility to database.");
                    }
                }
            }
            req.setAttribute("utilities", utilityDA.findAll());
            req.getRequestDispatcher("/admin/UtilityForm.jsp").forward(req, resp);
            return;
        }

        if ("delete".equals(action)) {
            // deleteAccommodation(id);
            // req.setAttribute("success", "Accommodation deleted.");
            Accommodation a = accommodationDA.findByID(id);
            if (a != null && isInActiveBooking(a.getName(), false)) {
                req.setAttribute("error", "Cannot delete: this accommodation is in an active reservation.");
            } else if (deleteAccommodation(id)) {
                req.setAttribute("success", "Accommodation deleted successfully.");
            } else {
                req.setAttribute("error", "Unable to delete accommodation.");
            }
        } else {
            String name = trim(req.getParameter("name"));
            String type = trim(req.getParameter("type"));
            int capacity = parseInt(req.getParameter("capacity"), 0);
            double price = parseDouble(req.getParameter("price"), 0);
            double mapX = parseDouble(req.getParameter("mapX"), -1);
            double mapY = parseDouble(req.getParameter("mapY"), -1);
            String status = trim(req.getParameter("status"));
            String uploadedImage = null;
            try {
                Part part = req.getPart("attachment");
                uploadedImage = UploadServlet.savePart(part);
            } catch (Exception ignored) {
            }
            if (name.isEmpty() || capacity <= 0 || price <= 0 || mapX < 0 || mapY < 0) {
                req.setAttribute("error",
                        "Input validation bounds error. Please set Name, Map Position, Capacity, and Price.");
                if ("update".equals(action) && id > 0) {
                    req.setAttribute("accommodation", accommodationDA.findByID(id));
                }
            } else if ("update".equals(action)) {
                if (updateAccommodation(id, name, type, mapX, mapY, capacity, price, status, uploadedImage)) {
                    req.setAttribute("success", "Accommodation updated successfully.");
                } else {
                    req.setAttribute("error", "Unable to update accommodation.");
                }
            } else {
                if (createAccommodation(name, type, mapX, mapY, capacity, price, status, uploadedImage) != null) {
                    req.setAttribute("success", "Accommodation created successfully.");
                } else {
                    req.setAttribute("error", "Unable to save accommodation to database.");
                }
            }
        }
        req.setAttribute("allAccommodations", accommodationDA.findAll());
        req.setAttribute("accommodations", accommodationDA.findAll());
        req.setAttribute("utilities", utilityDA.findAll());
        req.getRequestDispatcher("/admin/ManageAccommodationUtilityForm.jsp").forward(req, resp);
    }

    // check active booking
    private boolean isInActiveBooking(String name, boolean utility) {
        String today = java.time.LocalDate.now().toString();
        for (model.Reservation r : new dao.ReservationDA().findAll()) {
            if ("Rejected".equalsIgnoreCase(r.getReservationStatus())
                    || r.getCheckOutDate() == null || r.getCheckOutDate().compareTo(today) < 0)
                continue;
            String list = utility ? r.getAddOn() : r.getSiteNo();
            if (list == null)
                continue;
            for (String item : list.split(",")) {
                String t = item.trim();
                if (utility ? t.startsWith(name + " x") : t.equalsIgnoreCase(name))
                    return true;
            }
        }
        return false;
    }

    public List<Accommodation> filterAccommodations(String q, String type) {
        List<Accommodation> out = new ArrayList<Accommodation>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        for (Accommodation a : accommodationDA.findAll()) {
            if (type != null && !type.isEmpty() && !"Utility".equalsIgnoreCase(type)
                    && !type.equalsIgnoreCase(a.getType())) {
                continue;
            }
            if (!lowQ.isEmpty() && (a.getName() == null || !a.getName().toLowerCase().contains(lowQ))) {
                continue;
            }
            out.add(a);
        }
        return out;
    }

    public List<Utility> filterUtilities(String q) {
        List<Utility> out = new ArrayList<Utility>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        for (Utility u : utilityDA.findAll()) {
            if (!lowQ.isEmpty() && (u.getName() == null || !u.getName().toLowerCase().contains(lowQ))) {
                continue;
            }
            out.add(u);
        }
        return out;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }

    private static double parseDouble(String s, double def) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return def;
        }
    }
}