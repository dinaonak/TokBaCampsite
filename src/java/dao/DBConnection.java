package dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC connection utility for TokBaCampsiteDB on Apache Derby / Java DB.
 */
public class DBConnection {
    private static final Logger LOG = Logger.getLogger(DBConnection.class.getName());
    private static final String DEFAULT_URL = "jdbc:derby://localhost:1527/TokBaCampsiteDB";
    private static final String DEFAULT_USER = "app";
    private static final String DEFAULT_PASSWORD = "app";
    private static volatile boolean schemaChecked = false;

    public static Connection getConnection() throws SQLException {
        String url = System.getProperty("tokba.jdbc.url", DEFAULT_URL);
        String user = System.getProperty("tokba.jdbc.user", DEFAULT_USER);
        String pass = System.getProperty("tokba.jdbc.password", DEFAULT_PASSWORD);
        String driver = url.startsWith("jdbc:derby://")
                ? "org.apache.derby.jdbc.ClientDriver"
                : "org.apache.derby.jdbc.EmbeddedDriver";
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Java DB driver not found on classpath: " + driver, e);
        }
        Connection conn = DriverManager.getConnection(url, user, pass);
        if (!schemaChecked) {
            synchronized (DBConnection.class) {
                if (!schemaChecked) {
                    ensureSchema(conn);
                    schemaChecked = true;
                }
            }
        }
        return conn;
    }

    private static void ensureSchema(Connection conn) {
        try {
            DatabaseMetaData meta = conn.getMetaData();
            ensureColumn(conn, meta, "RESERVATION", "PAYMENTTIER", "VARCHAR(30) DEFAULT 'full'");
            ensureColumn(conn, meta, "RESERVATION", "ADULTS", "INT DEFAULT 1");
            ensureColumn(conn, meta, "RESERVATION", "KIDS", "INT DEFAULT 0");
            ensureColumn(conn, meta, "RESERVATION", "AMOUNTPAID", "DOUBLE DEFAULT 0");
            ensureColumn(conn, meta, "RESERVATION", "REJECTREASON", "VARCHAR(500)");

            ensureColumn(conn, meta, "PAYMENT", "AMOUNT", "DOUBLE DEFAULT 0");

            ensureColumn(conn, meta, "REVIEW", "REVIEWDATE", "DATE");
            ensureColumn(conn, meta, "REVIEW", "VERIFIED", "SMALLINT DEFAULT 1");
            ensureColumn(conn, meta, "REVIEW", "HIDDEN", "SMALLINT DEFAULT 0");

            ensureColumn(conn, meta, "COMPLAINT", "CUSTOMERID", "INT");
            ensureColumn(conn, meta, "COMPLAINT", "CUSTOMERNAME", "VARCHAR(120)");

            ensureColumn(conn, meta, "MAINTENANCETASK", "COMPLAINTID", "INT");
            ensureColumn(conn, meta, "MAINTENANCETASK", "TARGETTYPE", "VARCHAR(80)");
            ensureColumn(conn, meta, "MAINTENANCETASK", "HISTORYLOG", "VARCHAR(2000)");

            ensureColumn(conn, meta, "ACCOMMODATION", "PLOTSIZE", "VARCHAR(60)");
            ensureColumn(conn, meta, "ACCOMMODATION", "IMAGEATTACHMENT", "VARCHAR(255)");

            ensureColumn(conn, meta, "UTILITY", "MAXQUANTITY", "INT DEFAULT 2");
            ensureColumn(conn, meta, "PHOTOEVIDENCE", "FILENAME", "VARCHAR(255)");
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Schema verification check failed", e);
        }
    }

    private static void ensureColumn(Connection conn, DatabaseMetaData meta, String table, String column, String definition) {
        try {
            Set<String> cols = new HashSet<String>();
            try (ResultSet rs = meta.getColumns(null, null, table, null)) {
                while (rs.next()) {
                    cols.add(rs.getString("COLUMN_NAME").toUpperCase());
                }
            }
            if (!cols.contains(column.toUpperCase())) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Unable to alter table " + table + " for column " + column, e);
        }
    }
}
