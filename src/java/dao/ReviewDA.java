package dao;

import model.Review;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for customer Reviews (backed by Java DB Review table).
 */
public class ReviewDA {
    private static final Logger LOG = Logger.getLogger(ReviewDA.class.getName());

    private static final String BASE_SELECT =
            "SELECT rv.*, r.checkOutDate, u.fullName AS custName " +
            "FROM Review rv " +
            "LEFT JOIN Reservation r ON rv.reservationID = r.reservationID " +
            "LEFT JOIN \"User\" u ON r.customerID = u.UserID ";

    public boolean saveReview(Review review) {
        if (review == null) return false;
        String sql = "INSERT INTO Review (reservationID, starRating, description, reviewDate, verified, hidden) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getReservationID());
            ps.setInt(2, review.getStarRating());
            ps.setString(3, review.getDescription());
            ps.setDate(4, toSqlDate(review.getDate()));
            ps.setInt(5, review.isVerified() ? 1 : 0);
            ps.setInt(6, review.isHidden() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) review.setReviewID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save review in JavaDB", e);
            return false;
        }
    }

    public boolean updateReview(Review review) {
        if (review == null) return false;
        String sql = "UPDATE Review SET starRating=?, description=?, verified=?, hidden=? WHERE reviewID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getStarRating());
            ps.setString(2, review.getDescription());
            ps.setInt(3, review.isVerified() ? 1 : 0);
            ps.setInt(4, review.isHidden() ? 1 : 0);
            ps.setInt(5, review.getReviewID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update review in JavaDB", e);
            return false;
        }
    }

    public boolean deleteReview(int id) {
        String sql = "DELETE FROM Review WHERE reviewID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete review in JavaDB", e);
            return false;
        }
    }

    public Review findByID(int id) {
        String sql = BASE_SELECT + "WHERE rv.reviewID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find review in JavaDB", e);
            return null;
        }
    }

    public Review findByReservationID(int reservationId) {
        String sql = BASE_SELECT + "WHERE rv.reservationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find review by reservation in JavaDB", e);
            return null;
        }
    }

    public List<Review> findByCustomerID(int custId) {
        List<Review> list = new ArrayList<Review>();
        String sql = BASE_SELECT + "WHERE r.customerID=? ORDER BY rv.reviewID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, custId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find customer reviews in JavaDB", e);
        }
        return list;
    }

    public List<Review> findAll() {
        List<Review> list = new ArrayList<Review>();
        String sql = BASE_SELECT + "ORDER BY rv.reviewID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list reviews from JavaDB", e);
        }
        return list;
    }

    public List<Review> findVisible() {
        List<Review> list = new ArrayList<Review>();
        for (Review r : findAll()) {
            if (!r.isHidden()) list.add(r);
        }
        return list;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setReviewID(rs.getInt("reviewID"));
        r.setReservationID(rs.getInt("reservationID"));
        r.setStarRating(rs.getInt("starRating"));
        r.setDescription(rs.getString("description"));
        String name = rs.getString("custName");
        r.setCustomerName(name != null ? name : "Verified Camper");
        java.sql.Date rDate = rs.getDate("reviewDate");
        java.sql.Date coDate = rs.getDate("checkOutDate");
        r.setDate(rDate != null ? rDate.toString() : (coDate != null ? coDate.toString() : ""));
        int ver = rs.getInt("verified");
        r.setVerified(rs.wasNull() || ver != 0);
        int hid = rs.getInt("hidden");
        r.setHidden(!rs.wasNull() && hid != 0);
        return r;
    }

    private static java.sql.Date toSqlDate(String s) {
        try { return java.sql.Date.valueOf(LocalDate.parse(s.trim())); }
        catch (Exception e) { return java.sql.Date.valueOf(LocalDate.now()); }
    }
}
