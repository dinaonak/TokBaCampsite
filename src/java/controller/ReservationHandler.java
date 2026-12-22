package controller;

import dao.AccommodationDA;
import dao.ReservationDA;
import dao.UtilityDA;
import model.Accommodation;
import model.Reservation;
import model.User;
import model.Utility;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling campsite reservations, booking history, admin verification, and summaries.
 */
@WebServlet(name = "ReservationHandler", urlPatterns = {
        "/ReservationHandler", "/ReservationServlet", "/AdminReservationServlet", "/DownloadSummaryServlet"
})
public class ReservationHandler extends HttpServlet {
    private final ReservationDA reservationDA = new ReservationDA();
    private final AccommodationDA accommodationDA = new AccommodationDA();
    private final UtilityDA utilityDA = new UtilityDA();

    public Reservation createBooking(User user, String fullName, String email, String phone, String idNo,
                                     String checkIn, String checkOut, int adults, int kids,
                                     String[] plotIds, String addOnsSummary, int addOnQty,
                                     String addOnStart, String addOnEnd,
                                     String paymentTier, double total, double due,
                                     String fb, String carReg) {
        Reservation r = new Reservation();
        r.setReservationDate(LocalDate.now().toString());
        r.setCheckInDate(checkIn);
        r.setCheckOutDate(checkOut);
        long days = 1;
        try {
            days = Math.max(1, ChronoUnit.DAYS.between(LocalDate.parse(checkIn), LocalDate.parse(checkOut)));
        } catch (Exception ignored) {
        }
        r.setDays(days);
        r.setAdults(adults);
        r.setKids(kids);
        r.setTotalPax(adults + kids);

        List<String> plotNames = new ArrayList<String>();
        if (plotIds != null) {
            for (String pid : plotIds) {
                Accommodation a = accommodationDA.findByID(parseInt(pid, 0));
                if (a != null) plotNames.add(a.getName());
            }
        }
        r.setSiteNo(String.join(", ", plotNames));
        r.setAddOn(addOnsSummary);
        r.setAddOnQty(addOnQty);
        r.setAddOnStartDate(addOnStart);
        r.setAddOnEndDate(addOnEnd);
        r.setPaymentTier(paymentTier);
        r.setPricingTotal(total);
        r.setAmountDue(due);
        r.setAmountPaid(0);
        r.setReservationStatus("Pending");
        r.setPaymentStatus("Pending");
        r.setFbAddress(fb);
        //r.setTentType(tentType);
        //r.setTentNo(numTents);
        r.setCarRegNo(carReg);

        if (user == null || user.getUserID() <= 0) {
            return null;
        }
        r.setCustomerID(user.getUserID());
        r.setCustomerName(!isEmpty(user.getFullName()) ? user.getFullName() : fullName);
        r.setEmail(!isEmpty(user.getEmail()) ? user.getEmail() : email);
        r.setPhone(!isEmpty(user.getPhoneNumber()) ? user.getPhoneNumber() : phone);
        r.setIdNo(!isEmpty(user.getIdentityNumber()) ? user.getIdentityNumber() : idNo);

        return reservationDA.save(r) ? r : null;
    }

    public Reservation viewBooking(int reservationID) {
        return reservationDA.findByID(reservationID);
    }

    public boolean updateBooking(int reservationID, String checkIn, String checkOut, String addOn) {
        Reservation r = reservationDA.findByID(reservationID);
        if (r == null) return false;
        r.setCheckInDate(checkIn);
        r.setCheckOutDate(checkOut);
        r.setAddOn(addOn);
        return reservationDA.update(r);
    }

    public boolean cancelBooking(int reservationID) {
        Reservation r = reservationDA.findByID(reservationID);
        if (r == null) return false;
        r.setReservationStatus("Rejected");
        return reservationDA.update(r);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/DownloadSummaryServlet".equals(path)) {
            int id = parseInt(req.getParameter("bookingId"), 0);
            Reservation r = viewBooking(id);
            User sessionUser = (User) req.getSession().getAttribute("user");
            if (r == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (sessionUser == null || (!"Admin".equalsIgnoreCase(sessionUser.getRole()) && r.getCustomerID() != sessionUser.getUserID())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            byte[] pdfBytes = buildSummaryPdf(r);
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=\"booking_" + r.getReservationID() + "_summary.pdf\"");
            resp.setContentLength(pdfBytes.length);
            resp.getOutputStream().write(pdfBytes);
            return;
        }

        if ("/AdminReservationServlet".equals(path)) {
            if ("view".equals(req.getParameter("action"))) {
                int id = parseInt(req.getParameter("bookingId"), 0);
                if (id > 0) {
                    req.setAttribute("viewReservation", viewBooking(id));
                }
            }
            req.setAttribute("reservations", filterReservations(req.getParameter("q"), req.getParameter("date"), req.getParameter("status")));
            req.getRequestDispatcher("/admin/ManageRecordForm.jsp").forward(req, resp);
            return;
        }

        if ("1".equals(req.getParameter("requireLogin")) && req.getSession().getAttribute("user") == null) {
            req.getSession().setAttribute("flashError", "Please sign in before making a reservation.");
            req.getSession().setAttribute("redirectAfterLogin", "/ReservationForm.jsp");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }

        String checkIn = req.getParameter("checkIn");
        String checkOut = req.getParameter("checkOut");
        req.setAttribute("plots", accommodationDA.findAllAvailable(checkIn, checkOut));
        req.setAttribute("utilities", utilityDA.findAllAvailable());
        req.getRequestDispatcher("/ReservationForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/AdminReservationServlet".equals(path)) {
            String action = req.getParameter("action");
            int id = parseInt(req.getParameter("bookingId"), 0);
            Reservation r = viewBooking(id);
            if ("delete".equals(action)) {
                if (reservationDA.delete(id)) {
                    req.setAttribute("success", "Reservation #" + id + " deleted.");
                } else {
                    req.setAttribute("error", "Unable to delete reservation #" + id + ".");
                }
            } else if (r != null) {
                if ("authorize".equals(action)) {
                    r.setReservationStatus("Confirmed");
                    r.setPaymentStatus("Paid");
                    if (r.getAmountPaidNumeric() <= 0) {
                        r.setAmountPaid(r.getAmountDueNumeric());
                    }
                    if (reservationDA.update(r)) {
                        req.setAttribute("success", "Payment verification module processing complete! Booking fully secured.");
                    } else {
                        req.setAttribute("error", "Failed to update reservation in database.");
                    }
                } else if ("reject".equals(action)) {
                    String reason = req.getParameter("reason");
                    r.setReservationStatus("Rejected");
                    r.setRejectReason(reason);
                    if (reservationDA.update(r)) {
                        req.setAttribute("success", "Reservation " + id + " Rejected. Reason: " + reason);
                    } else {
                        req.setAttribute("error", "Failed to update reservation in database.");
                    }
                }
            } else {
                req.setAttribute("error", "Reservation not found.");
            }
            req.setAttribute("reservations", filterReservations(null, null, null));
            req.getRequestDispatcher("/admin/ManageRecordForm.jsp").forward(req, resp);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            req.getSession().setAttribute("flashError", "Please sign in before making a reservation.");
            req.getSession().setAttribute("redirectAfterLogin", "/ReservationForm.jsp");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        String checkIn = req.getParameter("checkIn");
        String checkOut = req.getParameter("checkOut");
        int adults = parseInt(req.getParameter("adults"), 1);
        int kids = parseInt(req.getParameter("kids"), 0);
        String[] plotIds = req.getParameterValues("plotIds");
        String paymentTier = req.getParameter("paymentTier");

        String fullName = !isEmpty(user.getFullName()) ? user.getFullName() : req.getParameter("fullName");
        String email = !isEmpty(user.getEmail()) ? user.getEmail() : req.getParameter("email");
        String phone = !isEmpty(user.getPhoneNumber()) ? user.getPhoneNumber() : req.getParameter("phone");
        String idNo = !isEmpty(user.getIdentityNumber()) ? user.getIdentityNumber() : req.getParameter("idNo");

        String problem = checkBooking(req, checkIn, checkOut, adults + kids, plotIds, fullName, email, phone, idNo);
        if (problem != null) {
            req.setAttribute("error", problem);
            req.setAttribute("plots", accommodationDA.findAllAvailable(checkIn, checkOut));
            req.setAttribute("utilities", utilityDA.findAllAvailable());
            req.getRequestDispatcher("/ReservationForm.jsp").forward(req, resp);
            return;
        }

        double basePerNight = 0;
        if (plotIds != null) {
            for (String pid : plotIds) {
                Accommodation a = accommodationDA.findByID(parseInt(pid, 0));
                if (a != null) basePerNight += a.getPricePerNight();
            }
        }
        long nights = 1;
        try {
            nights = Math.max(1, ChronoUnit.DAYS.between(LocalDate.parse(checkIn), LocalDate.parse(checkOut)));
        } catch (Exception ignored) {
        }

        StringBuilder addOns = new StringBuilder();
        double utilTotal = 0;
        int totalQty = 0;
        String firstStart = "";
        String firstEnd = "";
        for (Utility u : utilityDA.findAllAvailable()) {
            boolean checked = req.getParameter("utilCheck_" + u.getUtilityID()) != null;
            int qty = parseInt(req.getParameter("utilQty_" + u.getUtilityID()), 0);
            if (!checked || qty <= 0) continue;
            String uStart = req.getParameter("utilStart_" + u.getUtilityID());
            String uEnd = req.getParameter("utilEnd_" + u.getUtilityID());
            long useDays = 1;
            try {
                if (!isEmpty(uStart) && !isEmpty(uEnd)) {
                    useDays = Math.max(1, ChronoUnit.DAYS.between(LocalDate.parse(uStart), LocalDate.parse(uEnd)));
                }
            } catch (Exception ignored) {
            }
            if (isEmpty(firstStart) && !isEmpty(uStart)) firstStart = uStart;
            if (isEmpty(firstEnd) && !isEmpty(uEnd)) firstEnd = uEnd;

            utilTotal += qty * u.getFee() * useDays;
            totalQty += qty;
            if (addOns.length() > 0) addOns.append(", ");
            addOns.append(u.getName()).append(" x").append(qty);
            if (!isEmpty(uStart) && !isEmpty(uEnd)) {
                addOns.append(" (").append(uStart).append(" to ").append(uEnd).append(")");
            }
        }
        double total = basePerNight * nights + utilTotal;
        double due = "deposit".equalsIgnoreCase(paymentTier) ? total / 2.0 : total;

        Reservation booking = createBooking(
                user,
                fullName, email,
                phone, idNo,
                checkIn, checkOut, adults, kids, plotIds,
                addOns.length() > 0 ? addOns.toString() : "None", totalQty,
                firstStart, firstEnd,
                paymentTier != null ? paymentTier : "full", total, due,
                req.getParameter("fbAddress"), req.getParameter("carReg"));

        if (booking == null) {
            req.setAttribute("error", "Could not save reservation to Java DB. Please check the database connection.");
            req.setAttribute("plots", accommodationDA.findAllAvailable(checkIn, checkOut));
            req.setAttribute("utilities", utilityDA.findAllAvailable());
            req.getRequestDispatcher("/ReservationForm.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/PaymentForm.jsp?bookingId=" + booking.getReservationID());
    }
    
    private String checkBooking(HttpServletRequest req, String checkIn, String checkOut,
                            int guests, String[] plotIds, String fullName, String email, String phone, String idNo) {
    try {
        LocalDate in = LocalDate.parse(checkIn);
        if (in.isBefore(LocalDate.now())) return "Check-in date cannot be in the past.";
        if (!LocalDate.parse(checkOut).isAfter(in)) return "Check-out must be after check-in.";
    } catch (Exception e) {
        return "Please select check-in and check-out dates.";
    }
    if (isEmpty(fullName) || isEmpty(email) || isEmpty(phone) || isEmpty(idNo)
            || isEmpty(req.getParameter("fbAddress")) || isEmpty(req.getParameter("carReg"))) {
        return "Please fill in all required details.";
    }
    if (plotIds == null || plotIds.length == 0) return "Please select at least one plot.";
    int capacity = 0;
    List<Accommodation> plots = accommodationDA.findAllAvailable(checkIn, checkOut);
    for (String pid : plotIds) {
        Accommodation match = null;
        for (Accommodation a : plots) {
            if (a.getAccommodationID() == parseInt(pid, 0)) match = a;
        }
        if (match == null || match.isBooked()) return "A selected plot is no longer available.";
        capacity += match.getMaxCapacity();
    }
    if (guests > capacity) return "Too many guests. Your selection fits " + capacity + " pax.";
    return null;
}

    public List<Reservation> filterReservations(String q, String date, String status) {
        List<Reservation> out = new ArrayList<Reservation>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        for (Reservation r : reservationDA.findAll()) {
            if (status != null && !status.isEmpty() && !status.equalsIgnoreCase(r.getReservationStatus())) continue;
            if (date != null && !date.isEmpty() && !date.equals(r.getCheckInDate())) continue;
            if (!lowQ.isEmpty()) {
                boolean match = String.valueOf(r.getReservationID()).contains(lowQ)
                        || (r.getCustomerName() != null && r.getCustomerName().toLowerCase().contains(lowQ))
                        || (r.getSiteNo() != null && r.getSiteNo().toLowerCase().contains(lowQ));
                if (!match) continue;
            }
            out.add(r);
        }
        return out;
    }

    private byte[] buildSummaryPdf(Reservation r) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("Booking ID      : #" + r.getReservationID());
        lines.add("Booking Date    : " + safePdfText(util.DateUtil.format(r.getReservationDate())));
        lines.add("Customer Name   : " + safePdfText(r.getCustomerName()));
        lines.add("Email / Phone   : " + safePdfText(r.getEmail()) + " / " + safePdfText(r.getPhone()));
        lines.add("ID / Passport   : " + safePdfText(r.getIdNo()));
        lines.add("FB Address      : " + safePdfText(r.getFbAddress()));
        lines.add("Car Reg No      : " + safePdfText(r.getCarRegNo()));
        lines.add("Check-In Date   : " + safePdfText(util.DateUtil.format(r.getCheckInDate())));
        lines.add("Check-Out Date  : " + safePdfText(util.DateUtil.format(r.getCheckOutDate())) + " (" + r.getDays() + " Night(s))");
        lines.add("Guests          : " + r.getAdults() + " Adult(s), " + r.getKids() + " Kid(s)");
        lines.add("Plots Selected  : " + safePdfText(r.getSiteNo()));
        lines.add("Add-ons         : " + safePdfText(r.getAddons()));
        if (!isEmpty(r.getAddOnStartDate())) {
            lines.add("Add-on Usage    : " + safePdfText(util.DateUtil.format(r.getAddOnStartDate())) + " to " + safePdfText(util.DateUtil.format(r.getAddOnEndDate())));
        }
        String tierLabel = "deposit".equalsIgnoreCase(r.getPaymentTier()) ? "DEPOSIT (50%)" : "FULL PAYMENT";
        lines.add("Total Price     : RM " + r.getTotalAmount());
        lines.add("Payment Type    : " + tierLabel + " (RM " + r.getAmountDue() + ")");
        lines.add("Amount Paid     : RM " + r.getAmountPaid() + " (" + safePdfText(r.getPaymentStatus()) + ")");
        lines.add("Booking Status  : " + safePdfText(r.getReservationStatus()));
        if ("Rejected".equalsIgnoreCase(r.getReservationStatus()) && !isEmpty(r.getRejectReason())) {
            lines.add("Reject Reason   : " + safePdfText(r.getRejectReason()));
        }
        lines.add("----------------------------------------------------------------------");
        lines.add("Bank Transfer   : MAYBANK | FNI GLOBAL EMPIRE | Acc: 562076518418");

        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F2 16 Tf\n50 770 Td\n(TOK'BA CAMPSITE - PAYMENT & BOOKING SUMMARY) Tj\n");
        stream.append("/F1 10 Tf\n0 -20 Td\n(Ulu Tamu, Batang Kali, Selangor) Tj\n");
        stream.append("0 -12 Td\n(======================================================================) Tj\n");
        stream.append("/F1 11 Tf\n");
        int yStep = -20;
        for (String line : lines) {
            stream.append("0 ").append(yStep).append(" Td\n(").append(escapePdf(line)).append(") Tj\n");
            yStep = -18;
        }
        stream.append("ET\n");
        byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<Integer>();
        writeAscii(pdf, "%PDF-1.4\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "4 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        pdf.write(streamBytes);
        writeAscii(pdf, "\nendstream\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "6 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n");

        int xrefPos = pdf.size();
        writeAscii(pdf, "xref\n0 " + (offsets.size() + 1) + "\n");
        writeAscii(pdf, "0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(pdf, String.format("%010d 00000 n \n", off));
        }
        writeAscii(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private static void writeAscii(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String safePdfText(String s) {
        return s == null ? "-" : s.replaceAll("[\\r\\n]+", " ");
    }

    private static String escapePdf(String s) {
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}