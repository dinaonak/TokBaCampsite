package dao;

import model.Accommodation;
import model.Reservation;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for campsite Accommodations (backed by Java DB Accommodation table).
 */
public class AccommodationDA {
    private static final Logger LOG = Logger.getLogger(AccommodationDA.class.getName());

    public boolean save(Accommodation acc) {
        if (acc == null || acc.getName() == null) return false;
        String sql = "INSERT INTO Accommodation (name, type, mapXPosition, mapYPosition, maxCapacity, pricePerNight, plotSize, imageAttachment, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, acc.getName());
            ps.setString(2, acc.getType());
            ps.setDouble(3, acc.getMapXPosition());
            ps.setDouble(4, acc.getMapYPosition());
            ps.setInt(5, acc.getMaxCapacity());
            ps.setDouble(6, acc.getPricePerNight());
            ps.setString(7, Accommodation.defaultSizeForType(acc.getType()));
            ps.setString(8, acc.getImageAttachment());
            ps.setString(9, acc.getStatus() != null ? acc.getStatus() : "Active");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) acc.setAccommodationID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save accommodation in JavaDB", e);
            return false;
        }
    }

    public boolean update(Accommodation acc) {
        if (acc == null) return false;
        String sql = "UPDATE Accommodation SET name=?, type=?, mapXPosition=?, mapYPosition=?, maxCapacity=?, pricePerNight=?, plotSize=?, imageAttachment=?, status=? WHERE accommodationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getName());
            ps.setString(2, acc.getType());
            ps.setDouble(3, acc.getMapXPosition());
            ps.setDouble(4, acc.getMapYPosition());
            ps.setInt(5, acc.getMaxCapacity());
            ps.setDouble(6, acc.getPricePerNight());
            ps.setString(7, Accommodation.defaultSizeForType(acc.getType()));
            ps.setString(8, acc.getImageAttachment());
            ps.setString(9, acc.getStatus());
            ps.setInt(10, acc.getAccommodationID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update accommodation in JavaDB", e);
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM Accommodation WHERE accommodationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete accommodation in JavaDB", e);
            return false;
        }
    }

    public Accommodation findByID(int id) {
        String sql = "SELECT * FROM Accommodation WHERE accommodationID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to find accommodation in JavaDB", e);
            return null;
        }
    }

    public List<Accommodation> findAll() {
        List<Accommodation> list = new ArrayList<Accommodation>();
        String sql = "SELECT * FROM Accommodation ORDER BY accommodationID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list accommodations from JavaDB", e);
        }
        return list;
    }

    public List<Accommodation> findAllAvailable() {
        return findAllAvailable(null, null);
    }

    public List<Accommodation> findAllAvailable(String checkIn, String checkOut) {
        List<Accommodation> active = new ArrayList<Accommodation>();
        List<Reservation> confirmed = new ReservationDA().findBlocking();
        for (Accommodation a : findAll()) {
            if ("Active".equalsIgnoreCase(a.getStatus())) {
                Accommodation copy = new Accommodation(
                        a.getAccommodationID(), a.getName(), a.getType(),
                        a.getMapXPosition(), a.getMapYPosition(),
                        a.getMaxCapacity(), a.getPricePerNight(), a.getStatus());
                copy.setPlotSize(a.getPlotSize());
                copy.setImageAttachment(a.getImageAttachment());
                copy.setBooked(isBookedForDates(a.getName(), checkIn, checkOut, confirmed));
                active.add(copy);
            }
        }
        return active;
    }

    private boolean isBookedForDates(String plotName, String checkIn, String checkOut, List<Reservation> confirmed) {
        for (Reservation r : confirmed) {
            if (r.getSiteNo() == null) continue;
            boolean matchesPlot = false;
            for (String token : r.getSiteNo().split(",")) {
                if (plotName.equalsIgnoreCase(token.trim())) {
                    matchesPlot = true;
                    break;
                }
            }
            if (!matchesPlot) continue;
            if (checkIn == null || checkIn.isEmpty() || checkOut == null || checkOut.isEmpty()) {
                return false;
            }
            String rIn = r.getCheckInDate();
            String rOut = r.getCheckOutDate();
            if (rIn != null && rOut != null && checkIn.compareTo(rOut) < 0 && checkOut.compareTo(rIn) > 0) {
                return true;
            }
        }
        return false;
    }

    private Accommodation mapRow(ResultSet rs) throws SQLException {
        Accommodation acc = new Accommodation(
                rs.getInt("accommodationID"),
                rs.getString("name"),
                rs.getString("type"),
                rs.getDouble("mapXPosition"),
                rs.getDouble("mapYPosition"),
                rs.getInt("maxCapacity"),
                rs.getDouble("pricePerNight"),
                rs.getString("status"));
        acc.setPlotSize(Accommodation.defaultSizeForType(acc.getType()));
        try {
            acc.setImageAttachment(rs.getString("imageAttachment"));
        } catch (SQLException ignored) {
        }
        return acc;
    }
}
