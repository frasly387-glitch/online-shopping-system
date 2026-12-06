public class Customer extends User {
    private String address;

    public Customer(int userId, String name, String email, String password, String address) {
        super(userId, name, email, password);
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer address cannot be empty.");
        }
        this.address = address.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer address cannot be empty.");
        }
        this.address = address.trim();
    }

    @Override
    public void displayRole() {
        System.out.println("Customer: " + getName() + " | Email: " + getEmail() + " | Address: " + address);
    }
}