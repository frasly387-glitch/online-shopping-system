/**
 * Interface defining common management operations for store items.
 */
public interface Manageable {

    void addItem(String itemName);

    void removeItem(String itemId);

    void viewItems();
}