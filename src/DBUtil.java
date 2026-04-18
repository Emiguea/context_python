import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
    private static final String DB_FILE_NAME = "employee_system.db";
    private static String dbFilePath;

    public static String getDbFilePath() {
        if (dbFilePath == null) {
            dbFilePath = System.getProperty("user.dir") + File.separator + DB_FILE_NAME;
        }
        return dbFilePath;
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + getDbFilePath();
        return DriverManager.getConnection(url);
    }

    public static void initializeDatabase() {
        String sql = """
            CREATE TABLE IF NOT EXISTS employees (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                gender TEXT,
                birth_date TEXT,
                education TEXT,
                position TEXT,
                address TEXT,
                phone TEXT
            )
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}