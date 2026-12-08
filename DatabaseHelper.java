import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseHelper manages the relational database schema (users, products, orders)
 * and handles JDBC connections and SQL operations for the online shopping system.
 */
public class DatabaseHelper {

    private static final String URL = "jdbc:sqlite:online_shopping.db";

    /**
     * Establishes a connection to the SQLite relational database.
     * @return active Connection or null if failed
     */
    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL);
            try (Statement pragmaStmt = conn.createStatement()) {
                pragmaStmt.execute("PRAGMA foreign_keys = ON;");
            }
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
        }
        return conn;
    }

    /**
     * Creates the relational schema (users, products, orders) with primary and foreign keys.
     */
    public static void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "user_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "role TEXT NOT NULL)";

        String createProductsTable = "CREATE TABLE IF NOT EXISTS products ("
                + "product_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "stock INTEGER NOT NULL)";

        String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders ("
                + "order_id TEXT PRIMARY KEY, "
                + "user_id TEXT NOT NULL, "
                + "product_id TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "total_amount REAL NOT NULL, "
                + "FOREIGN KEY (user_id) REFERENCES users(user_id), "
                + "FOREIGN KEY (product_id) REFERENCES products(product_id))";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            if (conn != null) {
                stmt.execute(createUsersTable);
                stmt.execute(createProductsTable);
                stmt.execute(createOrdersTable);
                seedInitialData(conn);
                System.out.println("Relational database schema initialized successfully.");
            }
        } catch (SQLException e) {
            System.out.println("Error initializing database schema: " + e.getMessage());
        }
    }

    /**
     * Inserts sample users and products if they do not already exist.
     */
    private static void seedInitialData(Connection conn) throws SQLException {
        String insertUser = "INSERT OR IGNORE INTO users(user_id, name, email, role) VALUES(?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertUser)) {
            pstmt.setString(1, "C001");
            pstmt.setString(2, "Samira");
            pstmt.setString(3, "samira@example.com");
            pstmt.setString(4, "CUSTOMER");
            pstmt.executeUpdate();
        }

        String insertProduct = "INSERT OR IGNORE INTO products(product_id, name, price, stock) VALUES(?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertProduct)) {
            pstmt.setString(1, "P001");
            pstmt.setString(2, "Laptop");
            pstmt.setDouble(3, 850.0);
            pstmt.setInt(4, 10);
            pstmt.executeUpdate();

            pstmt.setString(1, "P002");
            pstmt.setString(2, "Smartphone");
            pstmt.setDouble(3, 450.0);
            pstmt.setInt(4, 15);
            pstmt.executeUpdate();

            pstmt.setString(1, "P003");
            pstmt.setString(2, "Headphones");
            pstmt.setDouble(3, 75.0);
            pstmt.setInt(4, 25);
            pstmt.executeUpdate();
        }
    }}