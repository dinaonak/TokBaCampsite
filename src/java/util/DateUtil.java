package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Utility for formatting ISO dates (yyyy-MM-dd) to display format (dd-MM-yyyy).
 */
public final class DateUtil {
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtil() {
    }

    /**
     * Converts a date string starting with yyyy-MM-dd to dd-MM-yyyy.
     * Preserves any trailing time portion as HH:mm if present (e.g. from SQL Timestamp).
     * Returns empty string for null, or the original string if it cannot be parsed.
     */
    public static String format(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";
        if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
            String datePart = s.substring(0, 10);
            try {
                String formatted = LocalDate.parse(datePart, ISO_DATE).format(DISPLAY_DATE);
                if (s.length() >= 16 && (s.charAt(10) == ' ' || s.charAt(10) == 'T')) {
                    return formatted + " " + s.substring(11, 16);
                }
                return formatted;
            } catch (Exception ignored) {
                return s;
            }
        }
        return s;
    }

    public static String formatDateOnly(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
            try {
                return LocalDate.parse(s.substring(0, 10), ISO_DATE).format(DISPLAY_DATE);
            } catch (Exception ignored) {
                return s;
            }
        }
        return s;
    }
}
