package dao;

import model.Payment;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Payments (backed by Java DB Payment table).
 */
public class PaymentDA {
    private static final Logger LOG = Logger.getLogger(PaymentDA.class.getName());

    public boolean save(Payment payment) {
        if (payment == null) return false;
        String sql = "INSERT INTO Payment (reservationID, paymentTier, amount, receiptFile) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getReservationID());
            ps.setString(2, payment.getPaymentTier() != null ? payment.getPaymentTier() : "full");
            ps.setDouble(3, payment.getAmount());
            ps.setString(4, payment.getReceiptFile());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) payment.setPaymentID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save payment in JavaDB", e);
            return false;
        }
    }

    public Payment findByID(int id) {
        String sql = "SELECT * FROM Payment WHERE paymentID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find payment in JavaDB", e);
            return null;
        }
    }

    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<Payment>();
        String sql = "SELECT * FROM Payment ORDER BY paymentID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list payments from JavaDB", e);
        }
        return list;
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("paymentDate");
        return new Payment(
                rs.getInt("paymentID"),
                rs.getInt("reservationID"),
                ts != null ? ts.toString() : "",
                rs.getString("paymentTier"),
                rs.getDouble("amount"),
                rs.getString("receiptFile"));
    }
}
