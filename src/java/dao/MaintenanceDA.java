package dao;

import model.MaintenanceTask;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for MaintenanceTasks (backed by Java DB MaintenanceTask table).
 */
public class MaintenanceDA {
    private static final Logger LOG = Logger.getLogger(MaintenanceDA.class.getName());

    public boolean saveTask(MaintenanceTask task) {
        if (task == null) return false;
        String sql = "INSERT INTO MaintenanceTask (staffID, adminID, complaintID, targetType, category, priorityLevel, targetScheduledDate, taskDescription, executionStatus, historyLog) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, 2);
            ps.setInt(2, 1);
            if (task.getComplaintID() > 0) {
                ps.setInt(3, task.getComplaintID());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, task.getTargetType());
            ps.setString(5, task.getCategory());
            ps.setString(6, task.getPriorityLevel());
            ps.setDate(7, toSqlDate(task.getTargetScheduledDate()));
            ps.setString(8, task.getTaskDescription());
            ps.setString(9, task.getExecutionStatus() != null ? task.getExecutionStatus() : "Pending");
            ps.setString(10, encodeHistory(task.getHistory()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) task.setMaintenanceID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save maintenance task in JavaDB", e);
            return false;
        }
    }

    public boolean updateTask(MaintenanceTask task) {
        if (task == null) return false;
        String sql = "UPDATE MaintenanceTask SET targetType=?, category=?, priorityLevel=?, targetScheduledDate=?, taskDescription=?, executionStatus=?, historyLog=? WHERE maintenanceID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, task.getTargetType());
            ps.setString(2, task.getCategory());
            ps.setString(3, task.getPriorityLevel());
            ps.setDate(4, toSqlDate(task.getTargetScheduledDate()));
            ps.setString(5, task.getTaskDescription());
            ps.setString(6, task.getExecutionStatus());
            ps.setString(7, encodeHistory(task.getHistory()));
            ps.setInt(8, task.getMaintenanceID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update maintenance task in JavaDB", e);
            return false;
        }
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE MaintenanceTask SET executionStatus=? WHERE maintenanceID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update maintenance status in JavaDB", e);
            return false;
        }
    }

    public boolean deleteTask(int id) {
        String sql = "DELETE FROM MaintenanceTask WHERE maintenanceID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete maintenance task in JavaDB", e);
            return false;
        }
    }

    public MaintenanceTask findByID(int id) {
        String sql = "SELECT * FROM MaintenanceTask WHERE maintenanceID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find maintenance task in JavaDB", e);
            return null;
        }
    }

    public MaintenanceTask findByComplaintID(int complaintId) {
        if (complaintId <= 0) return null;
        String sql = "SELECT * FROM MaintenanceTask WHERE complaintID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find maintenance task by complaintID in JavaDB", e);
            return null;
        }
    }

    public Map<Integer, Integer> findComplaintTaskMap() {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        String sql = "SELECT complaintID, maintenanceID FROM MaintenanceTask WHERE complaintID IS NOT NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("complaintID"), rs.getInt("maintenanceID"));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to load complaint-maintenance map from JavaDB", e);
        }
        return map;
    }

    public List<MaintenanceTask> findAll() {
        List<MaintenanceTask> list = new ArrayList<MaintenanceTask>();
        String sql = "SELECT * FROM MaintenanceTask ORDER BY maintenanceID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list maintenance tasks from JavaDB", e);
        }
        return list;
    }

    private MaintenanceTask mapRow(ResultSet rs) throws SQLException {
        MaintenanceTask t = new MaintenanceTask();
        t.setMaintenanceID(rs.getInt("maintenanceID"));
        t.setComplaintID(rs.getInt("complaintID"));
        t.setTargetType(rs.getString("targetType"));
        t.setCategory(rs.getString("category"));
        t.setPriorityLevel(rs.getString("priorityLevel"));
        java.sql.Date d = rs.getDate("targetScheduledDate");
        t.setTargetScheduledDate(d != null ? d.toString() : "");
        t.setTaskDescription(rs.getString("taskDescription"));
        t.setExecutionStatus(rs.getString("executionStatus"));
        decodeHistory(rs.getString("historyLog"), t);
        return t;
    }

    private static String encodeHistory(List<MaintenanceTask.StatusLog> history) {
        if (history == null || history.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (MaintenanceTask.StatusLog log : history) {
            String line = cleanField(log.getDate()) + "\t"
                    + cleanField(log.getStatus()) + "\t"
                    + cleanField(log.getStaffName()) + "\t"
                    + cleanField(log.getRemarks());
            if (sb.length() + line.length() + 1 > 1950) {
                break;
            }
            if (sb.length() > 0) sb.append("\n");
            sb.append(line);
        }
        return sb.toString();
    }

    private static void decodeHistory(String raw, MaintenanceTask task) {
        if (raw == null || raw.trim().isEmpty()) return;
        for (String line : raw.split("\n")) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\t", 4);
            String date = parts.length > 0 ? parts[0] : "";
            String status = parts.length > 1 ? parts[1] : "";
            String staff = parts.length > 2 ? parts[2] : "";
            String remarks = parts.length > 3 ? parts[3] : "";
            task.addHistory(date, status, staff, remarks);
        }
    }

    private static String cleanField(String s) {
        return s == null ? "" : s.replace("\t", " ").replace("\r", " ").replace("\n", " ").trim();
    }

    private static java.sql.Date toSqlDate(String s) {
        try { return java.sql.Date.valueOf(LocalDate.parse(s.trim())); }
        catch (Exception e) { return java.sql.Date.valueOf(LocalDate.now()); }
    }
}
