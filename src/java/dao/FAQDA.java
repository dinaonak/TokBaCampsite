package dao;

import model.FAQ;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DataAccess object for FAQ keyword matching (backed by Java DB FAQ table).
 */
public class FAQDA {
    private static final Logger LOG = Logger.getLogger(FAQDA.class.getName());

    public List<FAQ> searchFAQ(String keyword) {
        List<FAQ> all = findAll();
        if (keyword == null || keyword.trim().isEmpty()) return all;
        List<FAQ> matches = new ArrayList<FAQ>();
        String low = keyword.toLowerCase();
        for (FAQ faq : all) {
            if (faq.getQuestionKeyword() != null) {
                for (String k : faq.getQuestionKeyword().split("\\s+")) {
                    if (!k.isEmpty() && low.contains(k.toLowerCase())) {
                        matches.add(faq);
                        break;
                    }
                }
            }
        }
        return matches;
    }

    public List<FAQ> findAll() {
        List<FAQ> list = new ArrayList<FAQ>();
        String sql = "SELECT * FROM FAQ ORDER BY faqID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new FAQ(
                        rs.getInt("faqID"),
                        rs.getString("category"),
                        rs.getString("questionKeyword"),
                        rs.getString("simulatedAnswerText")));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to list FAQs from JavaDB", e);
        }
        return list;
    }

    public boolean saveFAQ(FAQ faq) {
        if (faq == null) return false;
        String sql = "INSERT INTO FAQ (category, questionKeyword, simulatedAnswerText) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, faq.getCategory());
            ps.setString(2, faq.getQuestionKeyword());
            ps.setString(3, faq.getSimulatedAnswerText());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) faq.setFaqID(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save FAQ in JavaDB", e);
            return false;
        }
    }
}
