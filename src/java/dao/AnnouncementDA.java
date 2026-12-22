package dao;

import model.Announcement;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Announcements (backed by Java DB Announcement table).
 */
public class AnnouncementDA {
    private static final Logger LOG = Logger.getLogger(AnnouncementDA.class.getName());

    public boolean saveAnnouncement(Announcement ann) {
        if (ann == null) return false;
        String sql = "INSERT INTO Announcement (adminID, titleHeader, content, announcementType, imageAttachment, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, 1);
            ps.setString(2, ann.getTitleHeader());
            ps.setString(3, ann.getContent());
            ps.setString(4, ann.getAnnouncementType());
            ps.setString(5, ann.getImageAttachment());
            ps.setString(6, ann.getStatus() != null ? ann.getStatus() : "Active");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) ann.setAnnouncementID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save announcement in JavaDB", e);
            return false;
        }
    }

    public boolean updateAnnouncement(Announcement ann) {
        if (ann == null) return false;
        String sql = "UPDATE Announcement SET titleHeader=?, content=?, announcementType=?, imageAttachment=?, status=? WHERE announcementID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ann.getTitleHeader());
            ps.setString(2, ann.getContent());
            ps.setString(3, ann.getAnnouncementType());
            ps.setString(4, ann.getImageAttachment());
            ps.setString(5, ann.getStatus());
            ps.setInt(6, ann.getAnnouncementID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update announcement in JavaDB", e);
            return false;
        }
    }

    public boolean deleteAnnouncement(int id) {
        String sql = "DELETE FROM Announcement WHERE announcementID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete announcement in JavaDB", e);
            return false;
        }
    }

    public Announcement findByID(int id) {
        String sql = "SELECT * FROM Announcement WHERE announcementID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find announcement in JavaDB", e);
            return null;
        }
    }

    public List<Announcement> findLatest() {
        List<Announcement> list = new ArrayList<Announcement>();
        String sql = "SELECT * FROM Announcement ORDER BY announcementID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list announcements from JavaDB", e);
        }
        return list;
    }

    public List<Announcement> findByType(String type) {
        if (type == null || type.trim().isEmpty()) return findLatest();
        List<Announcement> out = new ArrayList<Announcement>();
        for (Announcement a : findLatest()) {
            if (type.equalsIgnoreCase(a.getAnnouncementType())) out.add(a);
        }
        return out;
    }

    /**
     * Admin search: any of the three arguments may be null/empty (= no filter).
     * keyword matches ID, title or content (case-insensitive).
     */
    public List<Announcement> search(String keyword, String type, String status) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        boolean hasType = type != null && !type.trim().isEmpty();
        boolean hasStatus = status != null && !status.trim().isEmpty();

        List<Announcement> out = new ArrayList<Announcement>();
        for (Announcement a : findLatest()) {
            if (hasType && !type.equalsIgnoreCase(a.getAnnouncementType())) continue;
            if (hasStatus && !status.equalsIgnoreCase(a.getStatus())) continue;
            if (!kw.isEmpty()) {
                String haystack = (nz(a.getTitleHeader()) + " " + nz(a.getContent()) + " "
                        + a.getAnnouncementID()).toLowerCase();
                if (!haystack.contains(kw)) continue;
            }
            out.add(a);
        }
        return out;
    }

    public List<String> findDistinctTypes() {
        Set<String> set = new TreeSet<String>();
        set.add("WEATHER FORECAST ALERT");
        set.add("MAINTENANCE NOTICE");
        set.add("GENERAL INFO");
        for (Announcement a : findLatest()) {
            if (a.getAnnouncementType() != null && !a.getAnnouncementType().trim().isEmpty())
                set.add(a.getAnnouncementType());
        }
        return new ArrayList<String>(set);
    }

    public List<String> findDistinctStatuses() {
        Set<String> set = new TreeSet<String>();
        set.add("Active");
        set.add("Inactive");
        for (Announcement a : findLatest()) {
            if (a.getStatus() != null && !a.getStatus().trim().isEmpty())
                set.add(a.getStatus());
        }
        return new ArrayList<String>(set);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private Announcement mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("publicationDate");
        return new Announcement(
                rs.getInt("announcementID"),
                rs.getString("titleHeader"),
                rs.getString("content"),
                rs.getString("announcementType"),
                ts != null ? ts.toLocalDateTime().toLocalDate().toString() : "",
                rs.getString("imageAttachment"),
                rs.getString("status"));
    }
}