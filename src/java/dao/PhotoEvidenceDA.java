package dao;

import model.PhotoEvidence;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for PhotoEvidence attachments (backed by Java DB PhotoEvidence table).
 */
public class PhotoEvidenceDA {
    private static final Logger LOG = Logger.getLogger(PhotoEvidenceDA.class.getName());

    public boolean saveEvidence(PhotoEvidence p) {
        if (p == null) return false;
        String sql = "INSERT INTO PhotoEvidence (complaintID, fileData, fileFormat, fileSize, fileName) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getComplaintID());
            ps.setBytes(2, p.getFileData());
            ps.setString(3, p.getFileFormat());
            ps.setLong(4, p.getFileSize());
            ps.setString(5, p.getFileName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setPhotoID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save photo evidence in JavaDB", e);
            return false;
        }
    }

    public PhotoEvidence findByComplaintID(int complaintID) {
        String sql = "SELECT * FROM PhotoEvidence WHERE complaintID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PhotoEvidence p = new PhotoEvidence();
                    p.setPhotoID(rs.getInt("photoID"));
                    p.setComplaintID(rs.getInt("complaintID"));
                    p.setFileData(rs.getBytes("fileData"));
                    p.setFileFormat(rs.getString("fileFormat"));
                    p.setFileSize(rs.getLong("fileSize"));
                    p.setFileName(rs.getString("fileName"));
                    return p;
                }
                return null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find photo evidence in JavaDB", e);
            return null;
        }
    }
}
