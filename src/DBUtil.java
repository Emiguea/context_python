import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBUtil {
    private static final Logger LOGGER = Logger.getLogger(DBUtil.class.getName());
    private static final String DB_FILE_NAME = "employee_system.db";
    private static String dbFilePath;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "SQLite JDBC 驱动加载失败", e);
            throw new RuntimeException("SQLite JDBC 驱动未找到，请检查 lib 目录");
        }
    }

    public static String getDbFilePath() {
        if (dbFilePath == null) {
            dbFilePath = System.getProperty("user.dir") + File.separator + DB_FILE_NAME;
        }
        return dbFilePath;
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + getDbFilePath();
        Connection conn = DriverManager.getConnection(url);
        conn.setAutoCommit(true);
        return conn;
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
            LOGGER.info("数据库初始化完成，表结构已就绪");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "数据库初始化失败", e);
            throw new RuntimeException("数据库初始化失败: " + e.getMessage(), e);
        }
    }

    public static void closeConnection(Connection conn) {
        close(conn);
    }

    public static void close(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "资源关闭时发生异常", e);
                }
            }
        }
    }

    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                    LOGGER.warning("事务已回滚");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "事务回滚失败", e);
            }
        }
    }
}