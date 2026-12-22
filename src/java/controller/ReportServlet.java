package controller;

import dao.ComplaintDA;
import dao.ReservationDA;
import model.Complaint;
import model.Reservation;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Controller generating administrative analytics and reservation/payment/dispute reports.
 */
@WebServlet(name = "ReportServlet", urlPatterns = {"/ReportServlet"})
public class ReportServlet extends HttpServlet {
    private final ReservationDA reservationDA = new ReservationDA();
    private final ComplaintDA complaintDA = new ComplaintDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/admin/GenerateReportForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String reportType = req.getParameter("reportType");
        String startDate = req.getParameter("startDate");
        String endDate = req.getParameter("endDate");
        if (startDate == null || startDate.trim().isEmpty() || endDate == null || endDate.trim().isEmpty()) {
            req.setAttribute("error", "Please select a start and end date.");
            req.getRequestDispatcher("/admin/GenerateReportForm.jsp").forward(req, resp);
            return;
        }
        if (startDate.compareTo(endDate) > 0) {
            req.setAttribute("error", "Start date cannot be after end date.");
            req.getRequestDispatcher("/admin/GenerateReportForm.jsp").forward(req, resp);
            return;
        }

        if ("dispute".equalsIgnoreCase(reportType)) {
            List<Complaint> disputeRows = new ArrayList<Complaint>();
            int resolved = 0, pending = 0;
            int highUrgency = 0, mediumUrgency = 0, lowUrgency = 0;
            Map<String, Integer> categoryBreakdown = new TreeMap<String, Integer>();
            Map<String, Integer> zoneBreakdown = new TreeMap<String, Integer>();
            for (Complaint c : complaintDA.findAll()) {
                String d = c.getIncidentDate();
                if (d != null && !d.isEmpty() && d.compareTo(startDate) < 0) continue;
                if (d != null && !d.isEmpty() && d.compareTo(endDate) > 0) continue;
                disputeRows.add(c);
                if ("Resolved".equalsIgnoreCase(c.getStatus())) {
                    resolved++;
                } else {
                    pending++;
                }
                if ("High".equalsIgnoreCase(c.getUrgency())) {
                    highUrgency++;
                } else if ("Medium".equalsIgnoreCase(c.getUrgency())) {
                    mediumUrgency++;
                } else {
                    lowUrgency++;
                }
                String cat = (c.getCategory() != null && !c.getCategory().trim().isEmpty()) ? c.getCategory().trim() : "Uncategorized";
                categoryBreakdown.put(cat, categoryBreakdown.containsKey(cat) ? categoryBreakdown.get(cat) + 1 : 1);
                String zn = (c.getZone() != null && !c.getZone().trim().isEmpty()) ? c.getZone().trim() : "Unspecified";
                zoneBreakdown.put(zn, zoneBreakdown.containsKey(zn) ? zoneBreakdown.get(zn) + 1 : 1);
            }
            int totalDisputes = disputeRows.size();
            double resolutionRate = totalDisputes > 0 ? (resolved * 100.0) / totalDisputes : 0.0;

            req.setAttribute("reportType", reportType);
            req.setAttribute("startDate", startDate);
            req.setAttribute("endDate", endDate);
            req.setAttribute("total", totalDisputes);
            req.setAttribute("confirmed", resolved);
            req.setAttribute("pending", pending);
            req.setAttribute("rejected", 0);
            req.setAttribute("highUrgency", highUrgency);
            req.setAttribute("mediumUrgency", mediumUrgency);
            req.setAttribute("lowUrgency", lowUrgency);
            req.setAttribute("resolutionRate", String.format("%.1f", resolutionRate));
            req.setAttribute("categoryBreakdown", categoryBreakdown);
            req.setAttribute("zoneBreakdown", zoneBreakdown);
            req.setAttribute("revenue", "0.00");
            req.setAttribute("disputeRows", disputeRows);
            req.getRequestDispatcher("/admin/ReportResult.jsp").forward(req, resp);
            return;
        }

        List<Reservation> rows = new ArrayList<Reservation>();
        int confirmed = 0, pending = 0, rejected = 0;
        int confirmedPaidCount = 0;
        int totalGuests = 0, totalNights = 0;
        int fullPaymentCount = 0, depositPaymentCount = 0;
        double revenue = 0.0;
        double amountCollected = 0.0;
        double outstandingBalance = 0.0;
        double pendingValue = 0.0;
        Map<String, double[]> plotStats = new LinkedHashMap<String, double[]>(); // [count, confirmedRevenue]

        for (Reservation r : reservationDA.findAll()) {
            String d = r.getCheckInDate();
            if (d != null && !d.isEmpty() && d.compareTo(startDate) < 0) continue;
            if (d != null && !d.isEmpty() && d.compareTo(endDate) > 0) continue;
            if ("payment".equalsIgnoreCase(reportType)) {
                boolean hasPayment = "Paid".equalsIgnoreCase(r.getPaymentStatus())
                        || "Confirmed".equalsIgnoreCase(r.getPaymentStatus())
                        || "Submitted".equalsIgnoreCase(r.getPaymentStatus());
                if (!hasPayment) continue;
            }
            rows.add(r);

            boolean isResConfirmed = "Confirmed".equalsIgnoreCase(r.getReservationStatus());
            boolean isPayConfirmed = "Confirmed".equalsIgnoreCase(r.getPaymentStatus())
                    || "Paid".equalsIgnoreCase(r.getPaymentStatus());

            if (isResConfirmed) {
                confirmed++;
                totalGuests += Math.max(0, r.getTotalPax());
                totalNights += Math.max(1, (int) r.getDays());
            } else if ("Rejected".equalsIgnoreCase(r.getReservationStatus())) {
                rejected++;
            } else {
                pending++;
                pendingValue += r.getPricingTotal();
            }

            // Revenue ONLY accumulates when BOTH reservation status and payment status are Confirmed/Paid
            if (isResConfirmed && isPayConfirmed) {
                confirmedPaidCount++;
                revenue += r.getPricingTotal();
                double paidAmt = r.getAmountPaidNumeric();
                amountCollected += paidAmt;
                if (r.getPricingTotal() > paidAmt) {
                    outstandingBalance += (r.getPricingTotal() - paidAmt);
                }
                if ("deposit".equalsIgnoreCase(r.getPaymentTier())) {
                    depositPaymentCount++;
                } else {
                    fullPaymentCount++;
                }
            }

            String plotList = r.getSiteNo();
            if (plotList != null && !plotList.trim().isEmpty()) {
                String[] parts = plotList.split(",");
                double share = (isResConfirmed && isPayConfirmed && parts.length > 0)
                        ? (r.getPricingTotal() / parts.length) : 0.0;
                for (String rawPlot : parts) {
                    String pName = rawPlot.trim();
                    if (pName.isEmpty()) continue;
                    double[] arr = plotStats.get(pName);
                    if (arr == null) {
                        arr = new double[]{0.0, 0.0};
                        plotStats.put(pName, arr);
                    }
                    arr[0] += 1;
                    arr[1] += share;
                }
            }
        }

        int totalRows = rows.size();
        double avgBookingValue = confirmedPaidCount > 0 ? (revenue / confirmedPaidCount) : 0.0;
        double confirmationRate = totalRows > 0 ? (confirmed * 100.0) / totalRows : 0.0;

        req.setAttribute("reportType", reportType);
        req.setAttribute("startDate", startDate);
        req.setAttribute("endDate", endDate);
        req.setAttribute("total", totalRows);
        req.setAttribute("confirmed", confirmed);
        req.setAttribute("confirmedPaidCount", confirmedPaidCount);
        req.setAttribute("pending", pending);
        req.setAttribute("rejected", rejected);
        req.setAttribute("revenue", String.format("%.2f", revenue));
        req.setAttribute("amountCollected", String.format("%.2f", amountCollected));
        req.setAttribute("outstandingBalance", String.format("%.2f", outstandingBalance));
        req.setAttribute("pendingValue", String.format("%.2f", pendingValue));
        req.setAttribute("avgBookingValue", String.format("%.2f", avgBookingValue));
        req.setAttribute("confirmationRate", String.format("%.1f", confirmationRate));
        req.setAttribute("totalGuests", totalGuests);
        req.setAttribute("totalNights", totalNights);
        req.setAttribute("fullPaymentCount", fullPaymentCount);
        req.setAttribute("depositPaymentCount", depositPaymentCount);
        req.setAttribute("plotStats", plotStats);
        req.setAttribute("rows", rows);
        req.getRequestDispatcher("/admin/ReportResult.jsp").forward(req, resp);
    }
}
