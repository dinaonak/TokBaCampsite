package dao;

import model.Inquiry;
import model.Response;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for customer Inquiries and chat responses (backed by Java DB Inquiry/Response tables).
 */
public class InquiryDA {
    private static final Logger LOG = Logger.getLogger(InquiryDA.class.getName());

    private static final String BASE_SELECT =
            "SELECT i.*, u.fullName AS custName FROM Inquiry i " +
            "LEFT JOIN \"User\" u ON i.customerID = u.UserID ";

    public boolean saveInquiry(Inquiry inquiry) {
        if (inquiry == null) return false;
        String sql = "INSERT INTO Inquiry (customerID, inquiryType, inquiryMessage, priorityCategory, inquiryStatus) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            int custId = ensureCustomerRow(conn, inquiry.getCustomerID() > 0 ? inquiry.getCustomerID() : 3);
            inquiry.setCustomerID(custId);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, custId);
                ps.setString(2, inquiry.getInquiryType() != null ? inquiry.getInquiryType() : "General");
                ps.setString(3, inquiry.getInquiryMessage());
                ps.setString(4, inquiry.getPriorityCategory() != null ? inquiry.getPriorityCategory() : "Normal");
                ps.setString(5, inquiry.getInquiryStatus() != null ? inquiry.getInquiryStatus() : "Open");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) inquiry.setInquiryID(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save inquiry in JavaDB", e);
            return false;
        }
    }

    public boolean saveResponse(Response response) {
        if (response == null) return false;
        String sql = "INSERT INTO Response (inquiryID, adminID, responseMessage) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, response.getInquiryID());
            if ("Admin".equalsIgnoreCase(response.getSender())) {
                ps.setInt(2, 1);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, response.getResponseMessage());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) response.setResponseID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save response in JavaDB", e);
            return false;
        }
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE Inquiry SET inquiryStatus=? WHERE inquiryID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update inquiry status in JavaDB", e);
            return false;
        }
    }

    public boolean deleteInquiry(int id) {
        if (id <= 0) return false;
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psResp = conn.prepareStatement("DELETE FROM Response WHERE inquiryID=?")) {
                psResp.setInt(1, id);
                psResp.executeUpdate();
            }
            try (PreparedStatement psInq = conn.prepareStatement("DELETE FROM Inquiry WHERE inquiryID=?")) {
                psInq.setInt(1, id);
                return psInq.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete inquiry in JavaDB", e);
            return false;
        }
    }

    public Inquiry findInquiryByID(int id) {
        String sql = BASE_SELECT + "WHERE i.inquiryID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Inquiry inq = mapRow(rs);
                loadMessages(conn, inq);
                return inq;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find inquiry in JavaDB", e);
            return null;
        }
    }

    public List<Inquiry> findAll() {
        List<Inquiry> list = new ArrayList<Inquiry>();
        String sql = BASE_SELECT + "ORDER BY i.inquiryID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Inquiry inq = mapRow(rs);
                loadMessages(conn, inq);
                list.add(inq);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list inquiries from JavaDB", e);
        }
        return list;
    }

    public List<Inquiry> findByCustomerID(int custId) {
        List<Inquiry> list = new ArrayList<Inquiry>();
        String sql = BASE_SELECT + "WHERE i.customerID=? ORDER BY i.inquiryID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, custId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Inquiry inq = mapRow(rs);
                    loadMessages(conn, inq);
                    list.add(inq);
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find customer inquiries in JavaDB", e);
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

    private Inquiry mapRow(ResultSet rs) throws SQLException {
        Inquiry inq = new Inquiry();
        inq.setInquiryID(rs.getInt("inquiryID"));
        inq.setCustomerID(rs.getInt("customerID"));
        inq.setCustomerName(rs.getString("custName"));
        Timestamp ts = rs.getTimestamp("inquiryDate");
        inq.setInquiryDate(ts != null ? ts.toString() : "");
        inq.setInquiryType(rs.getString("inquiryType"));
        inq.setInquiryMessage(rs.getString("inquiryMessage"));
        inq.setPriorityCategory(rs.getString("priorityCategory"));
        inq.setInquiryStatus(rs.getString("inquiryStatus"));
        return inq;
    }

    private void loadMessages(Connection conn, Inquiry inq) throws SQLException {
        String sql = "SELECT * FROM Response WHERE inquiryID=? ORDER BY responseID ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inq.getInquiryID());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("responseDate");
                    String sender = rs.getObject("adminID") != null ? "Admin" : "Customer";
                    inq.getMessages().add(new Response(
                            rs.getInt("responseID"),
                            inq.getInquiryID(),
                            sender,
                            rs.getString("responseMessage"),
                            ts != null ? ts.toString() : ""));
                }
            }
        }
    }
}
