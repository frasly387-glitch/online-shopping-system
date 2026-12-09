import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseHelper manages the SQLite relational database schema (users, products, orders)
 * and handles JDBC connections and SQL operations for the online shopping system.
 */
public class DatabaseHelper {

    public static final String DB_URL = "jdbc:sqlite:online_shopping.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
        }
        return conn;
    }

    public static void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "user_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "role TEXT NOT NULL);";

        String createProductsTable = "CREATE TABLE IF NOT EXISTS products ("
                + "product_id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "stock INTEGER NOT NULL);";

        String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders ("
                + "order_id TEXT PRIMARY KEY, "
                + "user_id TEXT NOT NULL, "
                + "product_id TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "total REAL NOT NULL, "
                + "FOREIGN KEY (user_id) REFERENCES users(user_id), "
                + "FOREIGN KEY (product_id) REFERENCES products(product_id));";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            if (conn == null) {
                System.out.println("Failed to initialize database: connection is null.");
                return;
            }

            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createUsersTable);
            stmt.execute(createProductsTable);
            stmt.execute(createOrdersTable);

            stmt.execute("INSERT OR IGNORE INTO users (user_id, name, email, role) VALUES ('U1', 'Demo Customer', 'customer@store.com', 'CUSTOMER');");
            stmt.execute("INSERT OR IGNORE INTO products (product_id, name, price, stock) VALUES ('P001', 'Laptop', 850.0, 10);");
            stmt.execute("INSERT OR IGNORE INTO products (product_id, name, price, stock) VALUES ('P002', 'Smartphone', 450.0, 15);");
            stmt.execute("INSERT OR IGNORE INTO products (product_id, name, price, stock) VALUES ('P003', 'Headphones', 75.0, 25);");

            System.out.println("Connected to: " + DB_URL);
            System.out.println("Tables users, products, and orders are ready.");
        } catch (SQLException e) {
            System.out.println("Database initialization error: " + e.getMessage());
        }
    }

    public static boolean insertUser(String userId, String name, String email, String role) {
        String sql = "INSERT INTO users (user_id, name, email, role) VALUES (?, ?, ?, ?);";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) {
                return false;
            }
            pstmt.setString(1, userId);
            pstmt.setString(2, name);
            pstmt.setString(3, email);
            pstmt.setString(4, role);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Insert user error: " + e.getMessage());
            return false;
        }
    }

    public static boolean insertProduct(String productId, String name, double price, int stock) {
        String sql = "INSERT INTO products (product_id, name, price, stock) VALUES (?, ?, ?, ?);";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) {
                return false;
            }
            pstmt.setString(1, productId);
            pstmt.setString(2, name);
            pstmt.setDouble(3, price);
            pstmt.setInt(4, stock);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Insert product error: " + e.getMessage());
            return false;
        }
    }

    public static void insertOrder(Order order) {
        if (order == null) {
            return;
        }
        String sql = "INSERT OR REPLACE INTO orders (order_id, user_id, product_id, quantity, total) VALUES (?, ?, ?, ?, ?);";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) {
                return;
            }
            String userId = (order.getCustomer() != null) ? String.valueOf(order.getCustomer()) : "U1";
            String productId = (order.getProduct() != null) ? order.getProduct().getProductId() : "P001";

            pstmt.setString(1, order.getOrderId());
            pstmt.setString(2, userId);
            pstmt.setString(3, productId);
            pstmt.setInt(4, order.getQuantity());
            pstmt.setDouble(5, order.getTotalAmount());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Insert order error: " + e.getMessage());
        }
    }

    public static String getAllUsersFormatted() {
        StringBuilder sb = new StringBuilder("=== USERS TABLE ===\n");
        String sql = "SELECT user_id, name, email, role FROM users;";
        boolean hasRows = false;
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (conn == null) {
                return "Database connection is not available.";
            }
            while (rs.next()) {
                hasRows = true;
                sb.append(rs.getString("user_id")).append(" | ")
                  .append(rs.getString("name")).append(" | ")
                  .append(rs.getString("email")).append(" | ")
                  .append(rs.getString("role")).append("\n");
            }
        } catch (SQLException e) {
            return "Error reading users: " + e.getMessage();
        }
        return hasRows ? sb.toString() : "No users in database yet.";
    }

    public static String getAllProductsFormatted() {
        StringBuilder sb = new StringBuilder("=== PRODUCTS TABLE ===\n");
        String sql = "SELECT product_id, name, price, stock FROM products;";
        boolean hasRows = false;
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (conn == null) {
                return "Database connection is not available.";
            }
            while (rs.next()) {
                hasRows = true;
                sb.append(rs.getString("product_id")).append(" | ")
                  .append(rs.getString("name")).append(" | $")
                  .append(rs.getDouble("price")).append(" | Stock: ")
                  .append(rs.getInt("stock")).append("\n");
            }
        } catch (SQLException e) {
            return "Error reading products: " + e.getMessage();
        }
        return hasRows ? sb.toString() : "No products in database yet.";
    }

    public static String getAllOrdersFormatted() {
        StringBuilder sb = new StringBuilder("=== ORDERS TABLE ===\n");
        String sql = "SELECT order_id, user_id, product_id, quantity, total FROM orders;";
        boolean hasRows = false;

        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (conn == null) {
                return "Database connection is not available.";
            }
            while (rs.next()) {
                hasRows = true;
                sb.append(rs.getString("order_id")).append(" | ")
                  .append(rs.getString("user_id")).append(" | ")
                  .append(rs.getString("product_id")).append(" | ")
                  .append(rs.getInt("quantity")).append(" | $")
                  .append(rs.getDouble("total")).append("\n");
            }
        } catch (SQLException e) {
            return "Error reading orders: " + e.getMessage();
        }

        return hasRows ? sb.toString() : "No orders saved in database yet.";
    }
}