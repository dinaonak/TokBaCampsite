package dao;

import model.Utility;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for campsite add-on Utilities (backed by Java DB Utility table).
 */
public class UtilityDA {
    private static final Logger LOG = Logger.getLogger(UtilityDA.class.getName());

    public boolean save(Utility util) {
        if (util == null || util.getName() == null) return false;
        String sql = "INSERT INTO Utility (name, fee, notes, status, maxQuantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, util.getName());
            ps.setDouble(2, util.getFee());
            ps.setString(3, util.getNotes());
            ps.setString(4, util.getStatus() != null ? util.getStatus() : "Active");
            ps.setInt(5, util.getMaxQuantity() > 0 ? util.getMaxQuantity() : 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) util.setUtilityID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save utility in JavaDB", e);
            return false;
        }
    }

    public boolean update(Utility util) {
        if (util == null) return false;
        String sql = "UPDATE Utility SET name=?, fee=?, notes=?, status=?, maxQuantity=? WHERE utilityID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, util.getName());
            ps.setDouble(2, util.getFee());
            ps.setString(3, util.getNotes());
            ps.setString(4, util.getStatus());
            ps.setInt(5, util.getMaxQuantity() > 0 ? util.getMaxQuantity() : 2);
            ps.setInt(6, util.getUtilityID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update utility in JavaDB", e);
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM Utility WHERE utilityID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete utility in JavaDB", e);
            return false;
        }
    }

    public Utility findByID(int id) {
        String sql = "SELECT * FROM Utility WHERE utilityID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find utility in JavaDB", e);
            return null;
        }
    }

    public List<Utility> findAll() {
        List<Utility> list = new ArrayList<Utility>();
        String sql = "SELECT * FROM Utility ORDER BY utilityID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list utilities from JavaDB", e);
        }
        return list;
    }

    public List<Utility> findAllAvailable() {
        List<Utility> list = new ArrayList<Utility>();
        for (Utility u : findAll()) {
            if (u.isActive()) list.add(u);
        }
        return list;
    }

    private Utility mapRow(ResultSet rs) throws SQLException {
        Utility u = new Utility(
                rs.getInt("utilityID"),
                rs.getString("name"),
                rs.getDouble("fee"),
                rs.getString("notes"),
                rs.getString("status"));
        int maxQty = rs.getInt("maxQuantity");
        if (!rs.wasNull() && maxQty > 0) {
            u.setMaxQuantity(maxQty);
        }
        return u;
    }
}
