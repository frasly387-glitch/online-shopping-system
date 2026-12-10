import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class StoreGUI extends JFrame {

    private final JTextField orderIdField;
    private final JComboBox<String> productBox;
    private final JTextField quantityField;
    private final JTextArea outputArea;
    private int orderCounter = 200;

    public StoreGUI() {
        setTitle("General Online Shopping System");
        setSize(680, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        formPanel.add(new JLabel("Order ID:"));
        orderIdField = new JTextField("ORD-" + (orderCounter++));
        formPanel.add(orderIdField);

        formPanel.add(new JLabel("Product:"));
        productBox = new JComboBox<>(new String[]{
            "P001 - Laptop ($850.0)",
            "P002 - Smartphone ($450.0)",
            "P003 - Headphones ($75.0)"
        });
        formPanel.add(productBox);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField("1");
        formPanel.add(quantityField);

        JButton submitBtn = new JButton("Place Order");
        JButton clearBtn = new JButton("Clear Log");
        JButton addProductBtn = new JButton("Add Product");
        JButton addUserBtn = new JButton("Add User");
        JButton viewTablesBtn = new JButton("View Tables");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        buttonPanel.add(submitBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(addProductBtn);
        buttonPanel.add(addUserBtn);
        buttonPanel.add(viewTablesBtn);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        submitBtn.addActionListener(e -> handlePlaceOrder());
        clearBtn.addActionListener(e -> outputArea.setText(""));
        addProductBtn.addActionListener(e -> handleAddProductDialog());
        addUserBtn.addActionListener(e -> handleAddUserDialog());
        viewTablesBtn.addActionListener(e -> handleShowAllTables());
    }

    private void handlePlaceOrder() {
        try {
            String orderId = orderIdField.getText().trim();
            if (orderId.isEmpty()) {
                throw new IllegalArgumentException("Order ID cannot be empty.");
            }

            int qty = Integer.parseInt(quantityField.getText().trim());
            Product selectedProduct = createSelectedProduct();
            Customer customer = new Customer(1, "Demo Customer", "demo@example.com", "123456", "Al Bayda");

            Order order = new Order(orderId, customer, selectedProduct, qty);
            DatabaseHelper.insertOrder(order);

            outputArea.append("Order Placed: " + order.getOrderId()
                    + " | Product: " + selectedProduct.getName()
                    + " | Qty: " + qty
                    + " | Total: $" + order.getTotalAmount() + "\n");

            JOptionPane.showMessageDialog(this, "Order placed successfully!");
            orderIdField.setText("ORD-" + (orderCounter++));

        } catch (NumberFormatException ex) {
         JOptionPane.showMessageDialog(this, "Please enter a valid integer quantity.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleAddProductDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Product ID (e.g. P004):");
        if (id == null || id.trim().isEmpty()) {
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter Product Name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        String priceStr = JOptionPane.showInputDialog(this, "Enter Price:");
        String stockStr = JOptionPane.showInputDialog(this, "Enter Stock Quantity:");

        try {
            double price = Double.parseDouble(priceStr.trim());
            int stock = Integer.parseInt(stockStr.trim());
            boolean ok = DatabaseHelper.insertProduct(id.trim(), name.trim(), price, stock);
            if (ok) {
                String label = id.trim() + " - " + name.trim() + " ($" + price + ")";
                productBox.addItem(label);
                productBox.setSelectedItem(label);
                outputArea.append("Product added to DB: " + label + " | Stock: " + stock + "\n");
                JOptionPane.showMessageDialog(this, "Product added successfully!");
            } else {
                outputArea.append("Failed to add product (check duplicate ID).\n");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and stock.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddUserDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter User ID (e.g. U2):");
        if (id == null || id.trim().isEmpty()) {
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter User Name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        String email = JOptionPane.showInputDialog(this, "Enter Email:");
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        String role = JOptionPane.showInputDialog(this, "Enter Role (CUSTOMER / ADMIN):");
        if (role == null || role.trim().isEmpty()) {
            role = "CUSTOMER";
        }

        boolean ok = DatabaseHelper.insertUser(id.trim(), name.trim(), email.trim(), role.trim().toUpperCase());
        if (ok) {
            outputArea.append("User added to DB: " + id.trim() + " | " + name.trim() + " | " + email.trim() + "\n");
            JOptionPane.showMessageDialog(this, "User added successfully!");
        } else {
            outputArea.append("Failed to add user (check duplicate ID or email).\n");
        }
    }

    private void handleShowAllTables() {
        String report = DatabaseHelper.getAllUsersFormatted()
                + "\n" + DatabaseHelper.getAllProductsFormatted()
                + "\n" + DatabaseHelper.getAllOrdersFormatted();
        outputArea.setText(report);
    }

    private Product createSelectedProduct() {
        int idx = productBox.getSelectedIndex();
        if (idx == 1) {
            return new Product("P002", "Smartphone", 450.0, 15);
        } else if (idx == 2) {
            return new Product("P003", "Headphones", 75.0, 25);
        }
        return new Product("P001", "Laptop", 850.0, 10);
    }
}   
        