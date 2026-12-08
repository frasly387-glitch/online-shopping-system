/**
 * Order class representing a customer order and handling quantity validation exceptions.
 */
public class Order {

    private String orderId;
    private Customer customer;
    private Product product;
    private int quantity;
    private double totalAmount;

    public Order(String orderId, Customer customer, Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }

        this.orderId = orderId;
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.totalAmount = product.getPrice() * quantity;

        product.setStockQuantity(product.getStockQuantity() - quantity);
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void displayOrderSummary() {
        System.out.println("Order [" + orderId + "] | Customer: " + customer.getName()
                + " | Product: " + product.getName()
                + " | Qty: " + quantity
                + " | Total: $" + totalAmount);
    }
}