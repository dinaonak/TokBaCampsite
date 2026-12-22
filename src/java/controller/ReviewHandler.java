package controller;

import dao.ReservationDA;
import dao.ReviewDA;
import model.Reservation;
import model.Review;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling customer reviews and admin review moderation (ActionTaken).
 */
@WebServlet(name = "ReviewHandler", urlPatterns = {"/ReviewHandler", "/ReviewServlet", "/ActionTakenServlet"})
public class ReviewHandler extends HttpServlet {
    private final ReviewDA reviewDA = new ReviewDA();
    private final ReservationDA reservationDA = new ReservationDA();

    public Review submitReview(int resID, int rating, String desc, String customerName) {
        Review r = new Review();
        r.setReservationID(resID);
        r.setStarRating(Math.max(1, Math.min(5, rating)));
        r.setDescription(desc);
        r.setCustomerName(customerName);
        r.setDate(LocalDate.now().toString());
        r.setVerified(true);
        return reviewDA.saveReview(r) ? r : null;
    }

    public boolean verifyReview(int reviewID, int adminID) {
        Review r = reviewDA.findByID(reviewID);
        if (r == null) return false;
        r.setVerified(true);
        return reviewDA.updateReview(r);
    }

    public void populateReviewForm(HttpServletRequest req, int custId) {
        req.setAttribute("myBookings", reservationDA.findByCustomerID(custId));
        List<Review> myReviews = reviewDA.findByCustomerID(custId);
        req.setAttribute("myReviews", myReviews);
        java.util.Map<Integer, Boolean> reviewedMap = new java.util.HashMap<Integer, Boolean>();
        for (Review rv : myReviews) {
            reviewedMap.put(rv.getReservationID(), Boolean.TRUE);
        }
        req.setAttribute("reviewedBookingIds", reviewedMap);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/ActionTakenServlet".equals(path) || "admin".equals(req.getParameter("view"))) {
            req.setAttribute("reviews", filterReviews(req.getParameter("q"), req.getParameter("rating"), true));
            req.getRequestDispatcher("/admin/ActionTakenForm.jsp").forward(req, resp);
            return;
        }
        if ("form".equals(req.getParameter("view"))) {
            User user = (User) req.getSession().getAttribute("user");
            if (user != null) {
                populateReviewForm(req, user.getUserID());
            } else {
                req.setAttribute("myBookings", java.util.Collections.emptyList());
                req.setAttribute("myReviews", java.util.Collections.emptyList());
                req.setAttribute("reviewedBookingIds", java.util.Collections.emptyMap());
            }
            req.getRequestDispatcher("/ReviewForm.jsp").forward(req, resp);
            return;
        }
        populateReviewStats(req);
        req.getRequestDispatcher("/ViewReviewForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("hideReview".equals(action) || "deleteReview".equals(action) || "verifyReview".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            if ("deleteReview".equals(action)) {
                if (reviewDA.deleteReview(id)) {
                    req.setAttribute("success", "Review deleted.");
                } else {
                    req.setAttribute("error", "Unable to delete review.");
                }
            } else if ("hideReview".equals(action)) {
                Review r = reviewDA.findByID(id);
                if (r != null) {
                    r.setHidden(!r.isHidden());
                    if (reviewDA.updateReview(r)) {
                        req.setAttribute("success", r.isHidden() ? "Review hidden from public view." : "Review restored.");
                    } else {
                        req.setAttribute("error", "Unable to update review visibility.");
                    }
                }
            } else {
                if (verifyReview(id, 1)) {
                    req.setAttribute("success", "Review verified.");
                } else {
                    req.setAttribute("error", "Unable to verify review.");
                }
            }
            req.setAttribute("reviews", filterReviews(null, null, true));
            req.getRequestDispatcher("/admin/ActionTakenForm.jsp").forward(req, resp);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            req.getSession().setAttribute("flashError", "Please sign in before submitting a review.");
            req.getSession().setAttribute("redirectAfterLogin", "/ReviewForm.jsp");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        int bookingId = parseInt(req.getParameter("bookingId"), 0);
        int rating = parseInt(req.getParameter("rating"), 5);
        String comment = req.getParameter("comment");
        int custId = user.getUserID();
        Reservation res = reservationDA.findByID(bookingId);
        String name = !isEmpty(user.getFullName()) ? user.getFullName() : (res != null ? res.getCustomerName() : "Verified Camper");

        if (bookingId <= 0 || res == null || res.getCustomerID() != custId || comment == null || comment.trim().isEmpty()) {
            req.setAttribute("error", "Please ensure a valid booking and comment are provided.");
            populateReviewForm(req, custId);
            req.getRequestDispatcher("/ReviewForm.jsp").forward(req, resp);
            return;
        }
        if (reviewDA.findByReservationID(bookingId) != null) {
            req.setAttribute("error", "You have already submitted a review for booking #" + bookingId + ".");
            populateReviewForm(req, custId);
            req.getRequestDispatcher("/ReviewForm.jsp").forward(req, resp);
            return;
        }
        if (submitReview(bookingId, rating, comment.trim(), name) == null) {
            req.setAttribute("error", "Could not save review to Java DB. Please check the database connection.");
            populateReviewForm(req, custId);
            req.getRequestDispatcher("/ReviewForm.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/ReviewForm.jsp?status=submitted");
    }

    public void populateReviewStats(HttpServletRequest req) {
        List<Review> visible = reviewDA.findVisible();
        int ratingFilter = parseInt(req.getParameter("rating"), 0);
        if (ratingFilter >= 1 && ratingFilter <= 5) {
            List<Review> filtered = new ArrayList<Review>();
            for (Review r : visible) {
                if (r.getStarRating() == ratingFilter) {
                    filtered.add(r);
                }
            }
            req.setAttribute("reviews", filtered);
            req.setAttribute("selectedRating", ratingFilter);
        } else {
            req.setAttribute("reviews", visible);
            req.setAttribute("selectedRating", 0);
        }
        req.setAttribute("totalReviews", visible.size());
        if (visible.isEmpty()) {
            req.setAttribute("avgRating", "0.0");
            req.setAttribute("satisfaction", "0.0");
            req.setAttribute("satisfactionLabel", "No Reviews Yet");
        } else {
            double sum = 0;
            int satisfied = 0;
            for (Review r : visible) {
                sum += r.getStarRating();
                if (r.getStarRating() >= 4) satisfied++;
            }
            double pct = (satisfied * 100.0) / visible.size();
            String satisfactionLabel;
            if (pct <= 25.0) {
                satisfactionLabel = "Poor Satisfaction";
            } else if (pct <= 50.0) {
                satisfactionLabel = "Fair Satisfaction";
            } else if (pct <= 75.0) {
                satisfactionLabel = "Good Satisfaction";
            } else {
                satisfactionLabel = "Exceptional Satisfaction";
            }
            req.setAttribute("avgRating", String.format("%.1f", sum / visible.size()));
            req.setAttribute("satisfaction", String.format("%.1f", pct));
            req.setAttribute("satisfactionLabel", satisfactionLabel);
        }
    }

    public List<Review> filterReviews(String q, String ratingStr, boolean includeHidden) {
        List<Review> base = includeHidden ? reviewDA.findAll() : reviewDA.findVisible();
        List<Review> out = new ArrayList<Review>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        int ratingFilter = parseInt(ratingStr, 0);
        for (Review r : base) {
            if (ratingFilter > 0 && r.getStarRating() != ratingFilter) continue;
            if (!lowQ.isEmpty()) {
                boolean match = (r.getDescription() != null && r.getDescription().toLowerCase().contains(lowQ))
                        || (r.getCustomerName() != null && r.getCustomerName().toLowerCase().contains(lowQ));
                if (!match) continue;
            }
            out.add(r);
        }
        return out;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
