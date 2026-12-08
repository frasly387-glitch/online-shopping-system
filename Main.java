import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Starting Online Shopping System ===");

        // 1. Initialize database
        DatabaseHelper.initializeDatabase();

        // 2. Test core OOP objects and exception handling
        try {
            Customer customer = new Customer(1, "Demo Customer", "demo@example.com", "123456", "Al Bayda");
            Product laptop = new Product("P001", "Laptop", 850.0, 10);

            Order validOrder = new Order("ORD-101", customer, laptop, 2);
            System.out.println("Created valid order: " + validOrder.getOrderId());

            // Test invalid quantity exception
            Order invalidOrder = new Order("ORD-102", customer, laptop, 999);
            System.out.println(invalidOrder.getOrderId());

        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }

        // 3. Launch GUI
        SwingUtilities.invokeLater(() -> {
            StoreGUI gui = new StoreGUI();
            gui.setVisible(true);
        });
    }
}