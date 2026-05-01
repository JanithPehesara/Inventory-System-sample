import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ItemDAO {

    // Load all items from database
    public static ObservableList<Item> getAllItems() {
        ObservableList<Item> items = FXCollections.observableArrayList();
        String sql = "SELECT * FROM vw_item_stock";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                items.add(new Item(
                    rs.getString("item_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("total_quantity"),
                    rs.getString("primary_location") != null ? rs.getString("primary_location") : "Warehouse A",
                    rs.getDouble("unit_price"),
                    rs.getInt("reorder_point"),
                    rs.getString("valuation_method")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error loading items: " + e.getMessage());
        }
        return items;
    }

    // Add a new item to the database
    public static void addItem(Item item) {
        String sql = "INSERT INTO items (item_id, name, category_id, unit_price, reorder_point, valuation_method) " +
                     "VALUES (?, (SELECT category_id FROM categories WHERE name = ?), ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO items (item_id, name, unit_price, reorder_point, valuation_method) VALUES (?, ?, ?, ?, ?)")) {

            ps.setString(1, item.getId());
            ps.setString(2, item.getName());
            ps.setDouble(3, item.getUnitPrice());
            ps.setInt(4, item.getReorderPoint());
            ps.setString(5, item.getValuationMethod());
            ps.executeUpdate();
            System.out.println("✅ Item added: " + item.getName());

        } catch (SQLException e) {
            System.out.println("Error adding item: " + e.getMessage());
        }
    }

    // Update item quantity in stock table
    public static void updateStock(String itemId, int newQty, String warehouseName) {
        String sql = "UPDATE stock s " +
                     "JOIN warehouses w ON s.warehouse_id = w.warehouse_id " +
                     "SET s.quantity = ? " +
                     "WHERE s.item_id = ? AND w.name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newQty);
            ps.setString(2, itemId);
            ps.setString(3, warehouseName);
            ps.executeUpdate();
            System.out.println("✅ Stock updated for: " + itemId);

        } catch (SQLException e) {
            System.out.println("Error updating stock: " + e.getMessage());
        }
    }

    // Delete an item
    public static void deleteItem(String itemId) {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, itemId);
            ps.executeUpdate();
            System.out.println("✅ Item deleted: " + itemId);

        } catch (SQLException e) {
            System.out.println("Error deleting item: " + e.getMessage());
        }
    }
}