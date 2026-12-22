package dao;

import model.Staff;
import model.User;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Staff accounts (backed by Java DB Staff & "User" tables).
 */
public class StaffDA {
    private static final Logger LOG = Logger.getLogger(StaffDA.class.getName());
    private final UserDA userDA = new UserDA();

    public boolean save(Staff staff) {
        staff.setRole("Staff");
        if (!userDA.save(staff)) return false;
        String sql = "INSERT INTO Staff (UserID, position) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staff.getUserID());
            ps.setString(2, staff.getPosition() != null ? staff.getPosition() : "Technician");
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to insert Staff row in JavaDB", e);
            userDA.delete(staff.getUserID());
            return false;
        }
    }

    public Staff findByID(int id) {
        User u = userDA.findByID(id);
        return (u instanceof Staff) ? (Staff) u : null;
    }

    public List<Staff> findAll() {
        List<Staff> list = new ArrayList<Staff>();
        for (User u : userDA.findAll()) {
            if (u instanceof Staff) list.add((Staff) u);
        }
        return list;
    }
}
