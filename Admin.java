/**
 * Admin class representing system administrators who manage store items.
 */
public class Admin extends User implements Manageable {

    private String roleLevel;

    public Admin(int userId, String name, String email, String password, String roleLevel) {
        super(userId, name, email, password);
        this.roleLevel = roleLevel;
    }

    public String getRoleLevel() {
        return roleLevel;
    }

    public void setRoleLevel(String roleLevel) {
        this.roleLevel = roleLevel;
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Admin (" + roleLevel + ")");
    }

    @Override
    public void addItem(String itemName) {
        System.out.println("Admin " + getName() + " added item: " + itemName);
    }

    @Override
    public void removeItem(String itemId) {
        System.out.println("Admin " + getName() + " removed item ID: " + itemId);
    }

    @Override
    public void viewItems() {
        System.out.println("Admin " + getName() + " is viewing all store items.");
    }
}