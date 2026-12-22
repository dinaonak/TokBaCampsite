package controller;

import dao.PaymentDA;
import dao.ReservationDA;
import model.Payment;
import model.Reservation;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller handling payment receipt upload and verification.
 */
@WebServlet(name = "PaymentHandler", urlPatterns = {"/PaymentHandler", "/PaymentServlet"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class PaymentHandler extends HttpServlet {
    private final PaymentDA paymentDA = new PaymentDA();
    private final ReservationDA reservationDA = new ReservationDA();

    public Payment processPayment(int resID, double amt, String tier, String receipt) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        Payment p = new Payment(0, resID, now, tier, amt, receipt);
        if (!paymentDA.save(p)) return null;

        Reservation r = reservationDA.findByID(resID);
        if (r != null) {
            r.setReceiptFile(receipt);
            r.setAmountPaid(amt);
            r.setPaymentStatus("Submitted");
            reservationDA.update(r);
        }
        return p;
    }

    public Payment viewPaymentStatus(int paymentID) {
        return paymentDA.findByID(paymentID);
    }

    public boolean verifyReceipt(int paymentID) {
        Payment p = paymentDA.findByID(paymentID);
        if (p == null) return false;
        Reservation reservation = reservationDA.findByID(p.getReservationID());
        if (reservation == null) return false;
        reservation.setPaymentStatus("Paid");
        reservation.setReservationStatus("Confirmed");
        return reservationDA.update(reservation);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int bookingId = parseInt(req.getParameter("bookingId"), 0);
        if (bookingId > 0 && user != null) {
            Reservation b = reservationDA.findByID(bookingId);
            if (b != null && ("Admin".equalsIgnoreCase(user.getRole()) || b.getCustomerID() == user.getUserID())) {
                req.setAttribute("booking", b);
            }
        }
        req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            req.getSession().setAttribute("flashError", "Please sign in to upload a payment receipt.");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        int bookingId = parseInt(req.getParameter("bookingId"), 0);
        Reservation booking = reservationDA.findByID(bookingId);
        if (booking == null || (!"Admin".equalsIgnoreCase(user.getRole()) && booking.getCustomerID() != user.getUserID())) {
            req.setAttribute("error", "Booking record not found.");
            req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
            return;
        }

        String receiptFile = null;
        try {
            Part receiptPart = req.getPart("receipt");
            String name = receiptPart == null ? null : receiptPart.getSubmittedFileName();
                if (name != null && !name.isEmpty() && !name.toLowerCase().matches(".*\\.(jpe?g|png|pdf)")) {
                    req.setAttribute("error", "Only JPEG, PNG or PDF files are allowed.");
                    req.setAttribute("booking", booking);
                    req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
                    return;
                }
            receiptFile = UploadServlet.savePart(receiptPart);
        } catch (Exception e) {
            req.setAttribute("error", "Receipt upload failed: file may exceed 5MB.");
            req.setAttribute("booking", booking);
            req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
            return;
        }

        if (receiptFile == null) {
            req.setAttribute("error", "Please upload your payment receipt before submitting.");
            req.setAttribute("booking", booking);
            req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
            return;
        }

        Payment savedPayment = processPayment(bookingId, booking.getAmountDueNumeric(), booking.getPaymentTier(), receiptFile);
        if (savedPayment == null) {
            req.setAttribute("error", "The payment record could not be saved. Please check the database connection and try again.");
            req.setAttribute("booking", booking);
            req.getRequestDispatcher("/PaymentForm.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/PaymentForm.jsp?bookingId=" + bookingId + "&status=completed");
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}