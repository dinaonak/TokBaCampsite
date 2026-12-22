package dao;

import model.Complaint;
import model.PhotoEvidence;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Complaints (backed by Java DB Complaint table).
 */
public class ComplaintDA {
    private static final Logger LOG = Logger.getLogger(ComplaintDA.class.getName());
    private final PhotoEvidenceDA photoDA = new PhotoEvidenceDA();

    public boolean saveComplaint(Complaint c) {
        if (c == null) return false;
        String sql = "INSERT INTO Complaint (reservationID, customerID, customerName, campsiteLocation, incidentDate, category, evidencePhoto, description, urgencyLevel, adminResponse, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (c.getReservationID() > 0) {
                ps.setInt(1, c.getReservationID());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            if (c.getCustomerID() > 0) {
                ps.setInt(2, c.getCustomerID());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, c.getCustomerName());
            ps.setString(4, c.getCampsiteLocation());
            ps.setDate(5, toSqlDate(c.getIncidentDate()));
            ps.setString(6, c.getCategoryClassification());
            ps.setString(7, c.getEvidencePhoto());
            ps.setString(8, c.getDescription());
            ps.setString(9, c.getUrgencyLevel());
            ps.setString(10, c.getAdminResponse());
            ps.setString(11, c.getStatus() != null ? c.getStatus() : "Pending");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setComplaintID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save complaint in JavaDB", e);
            return false;
        }
    }

    public boolean saveEvidence(PhotoEvidence p) {
        return photoDA.saveEvidence(p);
    }

    public boolean updateComplaint(Complaint c) {
        if (c == null) return false;
        String sql = "UPDATE Complaint SET adminResponse=?, status=? WHERE complaintID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getAdminResponse());
            ps.setString(2, c.getStatus());
            ps.setInt(3, c.getComplaintID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update complaint in JavaDB", e);
            return false;
        }
    }

    public boolean deleteComplaint(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement unlink = conn.prepareStatement("UPDATE MaintenanceTask SET complaintID=NULL WHERE complaintID=?")) {
                unlink.setInt(1, id);
                unlink.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Complaint WHERE complaintID=?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete complaint in JavaDB", e);
            return false;
        }
    }

    public Complaint findByID(int id) {
        String sql = "SELECT * FROM Complaint WHERE complaintID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find complaint in JavaDB", e);
            return null;
        }
    }

    public Complaint findByReservationID(int reservationId) {
        String sql = "SELECT * FROM Complaint WHERE reservationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find complaint by reservation in JavaDB", e);
            return null;
        }
    }

    public List<Complaint> findByCustomerID(int custId) {
        List<Complaint> list = new ArrayList<Complaint>();
        String sql = "SELECT c.* FROM Complaint c " +
                     "LEFT JOIN Reservation r ON c.reservationID = r.reservationID " +
                     "WHERE c.customerID=? OR r.customerID=? " +
                     "ORDER BY c.complaintID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, custId);
            ps.setInt(2, custId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find customer complaints in JavaDB", e);
        }
        return list;
    }

    public List<Complaint> findAll() {
        List<Complaint> list = new ArrayList<Complaint>();
        String sql = "SELECT * FROM Complaint ORDER BY complaintID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list complaints from JavaDB", e);
        }
        return list;
    }

    private Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintID(rs.getInt("complaintID"));
        c.setReservationID(rs.getInt("reservationID"));
        c.setCustomerID(rs.getInt("customerID"));
        c.setCustomerName(rs.getString("customerName"));
        c.setCampsiteLocation(rs.getString("campsiteLocation"));
        java.sql.Date d = rs.getDate("incidentDate");
        c.setIncidentDate(d != null ? d.toString() : "");
        c.setCategoryClassification(rs.getString("category"));
        c.setEvidencePhoto(rs.getString("evidencePhoto"));
        c.setDescription(rs.getString("description"));
        c.setUrgencyLevel(rs.getString("urgencyLevel"));
        c.setAdminResponse(rs.getString("adminResponse"));
        c.setStatus(rs.getString("status"));
        return c;
    }

    private static java.sql.Date toSqlDate(String s) {
        try { return java.sql.Date.valueOf(LocalDate.parse(s.trim())); }
        catch (Exception e) { return java.sql.Date.valueOf(LocalDate.now()); }
    }
}
