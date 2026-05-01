import javafx.collections.ObservableList;

public class DataStore {

    private static ObservableList<Item>  items;
    private static ObservableList<Order> orders;

    public static ObservableList<Item> getItems() {
        if (items == null) items = ItemDAO.getAllItems();
        return items;
    }

    public static ObservableList<Order> getOrders() {
        if (orders == null) orders = OrderDAO.getAllOrders();
        return orders;
    }

    public static void reload() {
        items  = ItemDAO.getAllItems();
        orders = OrderDAO.getAllOrders();
    }

    public static double getTotalInventoryValue() {
        return getItems().stream().mapToDouble(Item::getTotalValue).sum();
    }

    public static long getLowStockCount() {
        return getItems().stream()
            .filter(i -> i.getStatus().equals("LOW STOCK") || i.getStatus().equals("OUT OF STOCK"))
            .count();
    }

    public static long getTotalOrders() { return getOrders().size(); }
}