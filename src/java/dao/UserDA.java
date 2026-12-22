package dao;

import model.*;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for User accounts (backed by Java DB "User" table).
 */
public class UserDA {
    private static final Logger LOG = Logger.getLogger(UserDA.class.getName());

    private static final String BASE_SELECT =
            "SELECT u.UserID, u.email, u.password, u.fullName, u.phoneNumber, u.identityNumber, " +
            "a.adminLevel, s.position, c.address " +
            "FROM \"User\" u " +
            "LEFT JOIN Admin a ON u.UserID = a.UserID " +
            "LEFT JOIN Staff s ON u.UserID = s.UserID " +
            "LEFT JOIN Customer c ON u.UserID = c.UserID ";

    public boolean save(User user) {
        if (user == null || user.getEmail() == null) return false;
        String sql = "INSERT INTO \"User\" (email, password, fullName, phoneNumber, identityNumber) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getPhoneNumber());
            ps.setString(5, user.getIdentityNumber());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserID(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            if (!"23505".equals(e.getSQLState())) {
                LOG.log(Level.SEVERE, "Failed to save user in JavaDB", e);
            }
            return false;
        }
    }

    public boolean update(User user) {
        if (user == null) return false;
        String sql = "UPDATE \"User\" SET email=?, password=?, fullName=?, phoneNumber=?, identityNumber=? WHERE UserID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getPhoneNumber());
            ps.setString(5, user.getIdentityNumber());
            ps.setInt(6, user.getUserID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update user in JavaDB", e);
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM \"User\" WHERE UserID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete user in JavaDB", e);
            return false;
        }
    }

    public User findByID(int id) {
        String sql = BASE_SELECT + "WHERE u.UserID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find user by ID in JavaDB", e);
            return null;
        }
    }

    public User findByEmail(String email) {
        if (email == null) return null;
        String sql = BASE_SELECT + "WHERE LOWER(u.email)=LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find user by email in JavaDB", e);
            return null;
        }
    }

    public User authenticate(String email, String password) {
        User u = findByEmail(email);
        if (u != null && password != null && password.equals(u.getPassword())) {
            return u;
        }
        return null;
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<User>();
        String sql = BASE_SELECT + "ORDER BY u.UserID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list users from JavaDB", e);
        }
        return list;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("UserID");
        String email = rs.getString("email");
        String pw = rs.getString("password");
        String name = rs.getString("fullName");
        String phone = rs.getString("phoneNumber");
        String ic = rs.getString("identityNumber");
        Object adminLvl = rs.getObject("adminLevel");
        String staffPos = rs.getString("position");
        String custAddr = rs.getString("address");

        if (adminLvl != null) {
            return new Admin(id, email, pw, name, phone, ic, ((Number) adminLvl).intValue());
        }
        if (staffPos != null) {
            return new Staff(id, email, pw, name, phone, ic, staffPos);
        }
        return new Customer(id, email, pw, name, phone, ic, custAddr != null ? custAddr : "");
    }
}
