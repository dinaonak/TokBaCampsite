package dao;

import model.Reservation;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Reservations (backed by Java DB Reservation table).
 */
public class ReservationDA {
    private static final Logger LOG = Logger.getLogger(ReservationDA.class.getName());

    private static final String BASE_SELECT =
            "SELECT r.*, u.fullName AS custName, u.email AS custEmail, u.phoneNumber AS custPhone, u.identityNumber AS custIc, " +
            "p.paymentTier AS payTier, p.receiptFile AS payReceipt " +
            "FROM Reservation r " +
            "LEFT JOIN \"User\" u ON r.customerID = u.UserID " +
            "LEFT JOIN Payment p ON p.paymentID = (SELECT MAX(p2.paymentID) FROM Payment p2 WHERE p2.reservationID = r.reservationID) ";

    public boolean save(Reservation res) {
        if (res == null) return false;
        String sql = "INSERT INTO Reservation (customerID, checkInDate, checkOutDate, totalPax, adults, kids, plotNo, addOn, addOnQty, " +
                     "addOnStartDate, addOnEndDate, pricingTotal, amountPaid, reservationStatus, paymentStatus, fbAddress, carRegNo, paymentTier, rejectReason) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            int custId = ensureCustomerRow(conn, res.getCustomerID() > 0 ? res.getCustomerID() : 3);
            res.setCustomerID(custId);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, custId);
                ps.setDate(2, java.sql.Date.valueOf(res.getCheckInDate()));
                ps.setDate(3, java.sql.Date.valueOf(res.getCheckOutDate()));
                ps.setInt(4, Math.max(1, res.getTotalPax()));
                ps.setInt(5, Math.max(1, res.getAdults()));
                ps.setInt(6, Math.max(0, res.getKids()));
                ps.setString(7, res.getSiteNo());
                ps.setString(8, truncate(res.getAddOn(), 255));
                ps.setInt(9, res.getAddOnQty());
                ps.setDate(10, toSqlDate(res.getAddOnStartDate()));
                ps.setDate(11, toSqlDate(res.getAddOnEndDate()));
                ps.setDouble(12, res.getPricingTotal());
                ps.setDouble(13, res.getAmountPaidNumeric());
                ps.setString(14, res.getReservationStatus() != null ? res.getReservationStatus() : "Pending");
                ps.setString(15, res.getPaymentStatus() != null ? res.getPaymentStatus() : "Pending");
                ps.setString(16, res.getFbAddress());
                ps.setString(17, res.getCarRegNo());
                ps.setString(18, res.getPaymentTier() != null ? res.getPaymentTier() : "full");
                ps.setString(19, res.getRejectReason());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) res.setReservationID(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save reservation in JavaDB", e);
            return false;
        }
    }

    public boolean update(Reservation res) {
        if (res == null) return false;
        String sql = "UPDATE Reservation SET checkInDate=?, checkOutDate=?, addOn=?, reservationStatus=?, paymentStatus=?, paymentTier=?, amountPaid=?, rejectReason=? WHERE reservationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(res.getCheckInDate()));
            ps.setDate(2, java.sql.Date.valueOf(res.getCheckOutDate()));
            ps.setString(3, truncate(res.getAddOn(), 255));
            ps.setString(4, res.getReservationStatus());
            ps.setString(5, res.getPaymentStatus());
            ps.setString(6, res.getPaymentTier() != null ? res.getPaymentTier() : "full");
            ps.setDouble(7, res.getAmountPaidNumeric());
            ps.setString(8, res.getRejectReason());
            ps.setInt(9, res.getReservationID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update reservation in JavaDB", e);
            return false;
        }
    }

    public boolean delete(int id) {
        String unlinkComp = "UPDATE Complaint SET reservationID=NULL WHERE reservationID=?";
        String sql = "DELETE FROM Reservation WHERE reservationID=?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(unlinkComp)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(sql)) {
                ps2.setInt(1, id);
                return ps2.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete reservation in JavaDB", e);
            return false;
        }
    }

    public Reservation findByID(int id) {
        String sql = BASE_SELECT + "WHERE r.reservationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find reservation in JavaDB", e);
            return null;
        }
    }

    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<Reservation>();
        String sql = BASE_SELECT + "ORDER BY r.reservationID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list reservations from JavaDB", e);
        }
        return list;
    }

    public List<Reservation> findConfirmed() {
        List<Reservation> list = new ArrayList<Reservation>();
        for (Reservation r : findAll()) {
            if ("Confirmed".equalsIgnoreCase(r.getReservationStatus())) list.add(r);
        }
        return list;
    }

    public List<Reservation> findBlocking() {
        List<Reservation> list = new ArrayList<Reservation>();
        long now = System.currentTimeMillis();
        String sql = BASE_SELECT + "WHERE r.reservationStatus = 'Confirmed' OR (r.reservationStatus = 'Pending' "
                + "AND (r.reservationDate > ? OR (r.paymentStatus = 'Submitted' AND r.reservationDate > ?)))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(now - 10L * 60 * 1000));
            ps.setTimestamp(2, new Timestamp(now - 24L * 60 * 60 * 1000));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to query blocking reservations in JavaDB", e);
            return findConfirmed();
        }
    }

    public List<Reservation> findByCustomerID(int custId) {
        List<Reservation> list = new ArrayList<Reservation>();
        String sql = BASE_SELECT + "WHERE r.customerID=? ORDER BY r.reservationID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, custId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find customer reservations in JavaDB", e);
        }
        return list;
    }

    private int ensureCustomerRow(Connection conn, int userId) throws SQLException {
        try (PreparedStatement chk = conn.prepareStatement("SELECT 1 FROM Customer WHERE UserID=?")) {
            chk.setInt(1, userId);
            try (ResultSet rs = chk.executeQuery()) {
                if (rs.next()) return userId;
            }
        }
        try (PreparedStatement uChk = conn.prepareStatement("SELECT 1 FROM \"User\" WHERE UserID=?")) {
            uChk.setInt(1, userId);
            try (ResultSet rs = uChk.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement ins = conn.prepareStatement("INSERT INTO Customer (UserID, address) VALUES (?, '')")) {
                        ins.setInt(1, userId);
                        ins.executeUpdate();
                    }
                    return userId;
                }
            }
        }
        return 3;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setReservationID(rs.getInt("reservationID"));
        r.setCustomerID(rs.getInt("customerID"));
        r.setCustomerName(rs.getString("custName"));
        r.setEmail(rs.getString("custEmail"));
        r.setPhone(rs.getString("custPhone"));
        r.setIdNo(rs.getString("custIc"));
        Timestamp rDate = rs.getTimestamp("reservationDate");
        if (rDate != null) r.setReservationDate(rDate.toLocalDateTime().toLocalDate().toString());
        java.sql.Date ci = rs.getDate("checkInDate");
        java.sql.Date co = rs.getDate("checkOutDate");
        r.setCheckInDate(ci != null ? ci.toString() : "");
        r.setCheckOutDate(co != null ? co.toString() : "");
        if (ci != null && co != null) {
            r.setDays(Math.max(1, ChronoUnit.DAYS.between(ci.toLocalDate(), co.toLocalDate())));
        }
        int pax = rs.getInt("totalPax");
        r.setTotalPax(pax);
        int adults = rs.getInt("adults");
        if (rs.wasNull() || adults <= 0) {
            r.setAdults(pax);
            r.setKids(0);
        } else {
            r.setAdults(adults);
            r.setKids(Math.max(0, rs.getInt("kids")));
        }
        r.setSiteNo(rs.getString("plotNo"));
        r.setAddOn(rs.getString("addOn"));
        r.setAddOnQty(rs.getInt("addOnQty"));
        java.sql.Date aStart = rs.getDate("addOnStartDate");
        java.sql.Date aEnd = rs.getDate("addOnEndDate");
        if (aStart != null) r.setAddOnStartDate(aStart.toString());
        if (aEnd != null) r.setAddOnEndDate(aEnd.toString());
        double total = rs.getDouble("pricingTotal");
        r.setPricingTotal(total);
        r.setReservationStatus(rs.getString("reservationStatus"));
        r.setPaymentStatus(rs.getString("paymentStatus"));
        r.setFbAddress(rs.getString("fbAddress"));
        r.setCarRegNo(rs.getString("carRegNo"));
        String tier = rs.getString("paymentTier");
        if (tier == null || tier.trim().isEmpty()) {
            tier = rs.getString("payTier");
        }
        r.setPaymentTier(tier != null && !tier.trim().isEmpty() ? tier : "full");
        double due = "deposit".equalsIgnoreCase(r.getPaymentTier()) ? total / 2.0 : total;
        r.setAmountDue(due);
        r.setReceiptFile(rs.getString("payReceipt"));
        double paid = rs.getDouble("amountPaid");
        if (!rs.wasNull() && paid > 0) {
            r.setAmountPaid(paid);
        } else if ("Paid".equalsIgnoreCase(r.getPaymentStatus()) || "Submitted".equalsIgnoreCase(r.getPaymentStatus())) {
            r.setAmountPaid(due);
        }
        r.setRejectReason(rs.getString("rejectReason"));
        return r;
    }

    private static java.sql.Date toSqlDate(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try { return java.sql.Date.valueOf(LocalDate.parse(s.trim())); } catch (Exception e) { return null; }
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max) : s;
    }
}
