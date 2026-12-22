package controller;

import dao.*;
import model.*;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Populates request attributes automatically whenever Boundary JSPs are accessed directly.
 */
@WebFilter(urlPatterns = {"*.jsp"}, dispatcherTypes = {DispatcherType.REQUEST})
public class BoundaryDataFilter implements Filter {
    private final AccommodationDA accommodationDA = new AccommodationDA();
    private final UtilityDA utilityDA = new UtilityDA();
    private final AnnouncementDA announcementDA = new AnnouncementDA();
    private final ReservationDA reservationDA = new ReservationDA();
    private final MaintenanceDA maintenanceDA = new MaintenanceDA();
    private final ComplaintDA complaintDA = new ComplaintDA();
    private final CustomerDA customerDA = new CustomerDA();
    private final InquiryDA inquiryDA = new InquiryDA();
    private final ReviewHandler reviewHandler = new ReviewHandler();
    private final ComplaintHandler complaintHandler = new ComplaintHandler();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);

        if (session != null && session.getAttribute("flashSuccess") != null && req.getAttribute("success") == null) {
            req.setAttribute("success", session.getAttribute("flashSuccess"));
            session.removeAttribute("flashSuccess");
        }
        if (session != null && session.getAttribute("flashError") != null && req.getAttribute("error") == null) {
            req.setAttribute("error", session.getAttribute("flashError"));
            session.removeAttribute("flashError");
        }

        User user = session != null ? (User) session.getAttribute("user") : null;
        int custId = user != null ? user.getUserID() : 0;
        boolean isAdmin = user != null && "Admin".equalsIgnoreCase(user.getRole());
        
        if ("/admin/AdminDashboard.jsp".equals(path)) {
            int n = 0;
            for (model.Reservation r : reservationDA.findAll()) {
                if ("Submitted".equalsIgnoreCase(r.getPaymentStatus())
                        && "Pending".equalsIgnoreCase(r.getReservationStatus())) n++;
            }
            req.setAttribute("newPayments", n);
        }
        
        if ("/index.jsp".equals(path)) {
            req.setAttribute("latestAnnouncements", announcementDA.findLatest());
        } else if ("/ViewAnnouncementForm.jsp".equals(path)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (id > 0) {
                req.setAttribute("announcement", announcementDA.findByID(id));
            } else if (req.getAttribute("announcements") == null) {
                req.setAttribute("announcements", announcementDA.findByType(req.getParameter("type")));
            }
        } else if ("/ReservationForm.jsp".equals(path)) {
            if (req.getAttribute("plots") == null) {
                req.setAttribute("plots", accommodationDA.findAllAvailable(req.getParameter("checkIn"), req.getParameter("checkOut")));
            }
            if (req.getAttribute("utilities") == null) req.setAttribute("utilities", utilityDA.findAllAvailable());
        } else if ("/ViewHistoryForm.jsp".equals(path)) {
            if (req.getAttribute("bookings") == null) {
                req.setAttribute("bookings", custId > 0 ? reservationDA.findByCustomerID(custId) : Collections.emptyList());
            }
        } else if ("/ConfirmationForm.jsp".equals(path) || "/PaymentForm.jsp".equals(path)) {
            if (req.getAttribute("booking") == null && user != null) {
                int id = parseInt(req.getParameter("bookingId"), 0);
                if (id > 0) {
                    Reservation b = reservationDA.findByID(id);
                    if (b != null && (isAdmin || b.getCustomerID() == custId)) {
                        req.setAttribute("booking", b);
                    }
                }
            }
        } else if ("/ReviewForm.jsp".equals(path)) {
            if (req.getAttribute("myBookings") == null || req.getAttribute("myReviews") == null) {
                if (custId > 0) {
                    reviewHandler.populateReviewForm(req, custId);
                } else {
                    req.setAttribute("myBookings", Collections.emptyList());
                    req.setAttribute("myReviews", Collections.emptyList());
                    req.setAttribute("reviewedBookingIds", Collections.emptyMap());
                }
            }
        } else if ("/ComplaintForm.jsp".equals(path)) {
            if (req.getAttribute("myBookings") == null || req.getAttribute("myComplaints") == null) {
                if (custId > 0) {
                    complaintHandler.populateComplaintForm(req, custId);
                } else {
                    req.setAttribute("myBookings", Collections.emptyList());
                    req.setAttribute("myComplaints", Collections.emptyList());
                    req.setAttribute("complainedBookingIds", Collections.emptyMap());
                }
            }
        } else if ("/ViewReviewForm.jsp".equals(path)) {
            if (req.getAttribute("reviews") == null) {
                reviewHandler.populateReviewStats(req);
            }
        } else if ("/InquiryForm.jsp".equals(path)) {
            if (req.getAttribute("myTickets") == null) {
                if (custId > 0) {
                    List<Inquiry> list = inquiryDA.findByCustomerID(custId);
                    req.setAttribute("myTickets", list);
                    int tid = parseInt(req.getParameter("ticketId"), 0);
                    if (tid > 0) {
                        Inquiry t = inquiryDA.findInquiryByID(tid);
                        if (t != null && t.getCustomerID() == custId) {
                            req.setAttribute("ticket", t);
                        }
                    } else if (!"1".equals(req.getParameter("new")) && !list.isEmpty()) {
                        req.setAttribute("ticket", list.get(0));
                    }
                } else {
                    req.setAttribute("myTickets", Collections.emptyList());
                }
            }
        } else if ("/admin/AdminDashboard.jsp".equals(path)) {
            List<Reservation> allRes = reservationDA.findAll();
            double rev = 0;
            int activeRes = 0;
            for (Reservation r : allRes) {
                if ("Confirmed".equalsIgnoreCase(r.getReservationStatus())) {
                    rev += r.getPricingTotal();
                    activeRes++;
                } else if ("Pending".equalsIgnoreCase(r.getReservationStatus())) {
                    activeRes++;
                }
            }
            int pendMaint = 0;
            for (MaintenanceTask t : maintenanceDA.findAll()) {
                if (!"Completed".equalsIgnoreCase(t.getExecutionStatus())) pendMaint++;
            }
            int openComp = 0;
            for (Complaint c : complaintDA.findAll()) {
                if (!"Resolved".equalsIgnoreCase(c.getStatus())) openComp++;
            }
            req.setAttribute("revenue", String.format("%.2f", rev));
            req.setAttribute("totalBookings", activeRes);
            req.setAttribute("pendingMaintenance", pendMaint);
            req.setAttribute("openComplaints", openComp);
            req.setAttribute("recentBookings", allRes);
        } else if ("/admin/ManageCustomerForm.jsp".equals(path)) {
            if (req.getAttribute("customers") == null) req.setAttribute("customers", customerDA.findAll());
        } else if ("/admin/ManageAccommodationUtilityForm.jsp".equals(path) || "/admin/AccommodationForm.jsp".equals(path) || "/admin/UtilityForm.jsp".equals(path)) {
            if (req.getAttribute("allAccommodations") == null) req.setAttribute("allAccommodations", accommodationDA.findAll());
            if (req.getAttribute("accommodations") == null) req.setAttribute("accommodations", accommodationDA.findAll());
            if (req.getAttribute("utilities") == null) req.setAttribute("utilities", utilityDA.findAll());
        } else if ("/admin/ManageRecordForm.jsp".equals(path)) {
            if (req.getAttribute("reservations") == null) req.setAttribute("reservations", reservationDA.findAll());
        } else if ("/admin/AnnouncementForm.jsp".equals(path)) {
            if (req.getAttribute("announcements") == null) req.setAttribute("announcements", announcementDA.findLatest());
        } else if ("/admin/ManageAnnouncementForm.jsp".equals(path)) {
            if (req.getAttribute("announcements") == null) {
                req.setAttribute("announcements", announcementDA.search(
                        req.getParameter("q"), req.getParameter("type"), req.getParameter("status")));
            }
            if (req.getAttribute("types") == null) req.setAttribute("types", announcementDA.findDistinctTypes());
            if (req.getAttribute("statuses") == null) req.setAttribute("statuses", announcementDA.findDistinctStatuses());
        } else if ("/admin/MaintenanceForm.jsp".equals(path)) {
            if (req.getAttribute("tasks") == null) req.setAttribute("tasks", maintenanceDA.findAll());
        } else if ("/admin/ManageInquiryForm.jsp".equals(path)) {
            if (req.getAttribute("tickets") == null) req.setAttribute("tickets", inquiryDA.findAll());
        } else if ("/admin/ActionTakenForm.jsp".equals(path)) {
            if (req.getAttribute("reviews") == null) req.setAttribute("reviews", reviewHandler.filterReviews(null, null, true));
        } else if ("/admin/ViewComplaintForm.jsp".equals(path)) {
            if (req.getAttribute("complaints") == null) {
                req.setAttribute("complaints", complaintHandler.filterComplaints(req.getParameter("cq"), req.getParameter("status")));
            }
            if (req.getAttribute("maintenanceMap") == null) {
                req.setAttribute("maintenanceMap", maintenanceDA.findComplaintTaskMap());
            }
        } else if ("/admin/RespondForm.jsp".equals(path)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (req.getAttribute("complaint") == null && id > 0) {
                req.setAttribute("complaint", complaintDA.findByID(id));
            }
            if (req.getAttribute("linkedTask") == null && id > 0) {
                req.setAttribute("linkedTask", maintenanceDA.findByComplaintID(id));
            }
        } else if ("/staff/ReceiveMaintenanceForm.jsp".equals(path)) {
            if (req.getAttribute("reminders") == null) {
                req.setAttribute("reminders", new MaintenanceHandler().filterTasks(
                        req.getParameter("q"), req.getParameter("priority"),
                        req.getParameter("category"), req.getParameter("status")));
            }
        } else if ("/staff/UpdateMaintenanceForm.jsp".equals(path)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (req.getAttribute("task") == null && id > 0) req.setAttribute("task", maintenanceDA.findByID(id));
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}