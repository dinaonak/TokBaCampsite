package dao;

import model.Admin;
import model.User;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Admin accounts (backed by Java DB Admin & "User" tables).
 */
public class AdminDA {
    private static final Logger LOG = Logger.getLogger(AdminDA.class.getName());
    private final UserDA userDA = new UserDA();

    public boolean save(Admin admin) {
        admin.setRole("Admin");
        if (!userDA.save(admin)) return false;
        String sql = "INSERT INTO Admin (UserID, adminLevel) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, admin.getUserID());
            ps.setInt(2, admin.getAdminLevel());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to insert Admin row in JavaDB", e);
            userDA.delete(admin.getUserID());
            return false;
        }
    }

    public Admin findByID(int id) {
        User u = userDA.findByID(id);
        return (u instanceof Admin) ? (Admin) u : null;
    }

    public List<Admin> findAll() {
        List<Admin> list = new ArrayList<Admin>();
        for (User u : userDA.findAll()) {
            if (u instanceof Admin) list.add((Admin) u);
        }
        return list;
    }
}
