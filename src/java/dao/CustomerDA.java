package dao;

import model.Customer;
import model.User;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for Customer accounts (backed by Java DB Customer & "User" tables).
 */
public class CustomerDA {
    private static final Logger LOG = Logger.getLogger(CustomerDA.class.getName());
    private final UserDA userDA = new UserDA();

    public boolean save(Customer customer) {
        customer.setRole("Customer");
        if (!userDA.save(customer)) return false;
        String sql = "INSERT INTO Customer (UserID, address) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customer.getUserID());
            ps.setString(2, customer.getAddress() != null ? customer.getAddress() : "");
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to insert Customer row in JavaDB", e);
            userDA.delete(customer.getUserID());
            return false;
        }
    }

    public boolean update(Customer customer) {
        customer.setRole("Customer");
        if (!userDA.update(customer)) return false;
        String sql = "UPDATE Customer SET address=? WHERE UserID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getAddress() != null ? customer.getAddress() : "");
            ps.setInt(2, customer.getUserID());
            if (ps.executeUpdate() == 0) {
                try (PreparedStatement ins = conn.prepareStatement("INSERT INTO Customer (UserID, address) VALUES (?, ?)")) {
                    ins.setInt(1, customer.getUserID());
                    ins.setString(2, customer.getAddress() != null ? customer.getAddress() : "");
                    ins.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update Customer row in JavaDB", e);
            return false;
        }
    }

    public boolean delete(int id) {
        if (hasActiveReservation(id) || hasLinkedRecords(id)) return false;
        return userDA.delete(id);
    }

    public Customer findByID(int id) {
        User u = userDA.findByID(id);
        return (u instanceof Customer) ? (Customer) u : null;
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<Customer>();
        for (User u : userDA.findAll()) {
            if (u instanceof Customer) list.add((Customer) u);
        }
        return list;
    }

    public boolean hasActiveReservation(int userId) {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE customerID=? AND UPPER(reservationStatus) <> 'REJECTED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to check active reservations in JavaDB", e);
            return true;
        }
    }

    public boolean hasLinkedRecords(int userId) {
        String sqlRes = "SELECT COUNT(*) FROM Reservation WHERE customerID=?";
        String sqlInq = "SELECT COUNT(*) FROM Inquiry WHERE customerID=?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlRes)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return true;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlInq)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return true;
                }
            }
            return false;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to check linked customer records in JavaDB", e);
            return true;
        }
    }
}
