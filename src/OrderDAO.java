import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class OrderDAO {

    public static ObservableList<Order> getAllOrders() {
        ObservableList<Order> orders = FXCollections.observableArrayList();
        String sql = "SELECT * FROM vw_orders_detail";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(new Order(
                    rs.getString("order_id"),
                    rs.getString("party_name") != null ? rs.getString("party_name") : "N/A",
                    rs.getString("order_type"),
                    rs.getInt("total_qty"),
                    rs.getDouble("total_value"),
                    rs.getString("status"),
                    rs.getString("order_date")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }
        return orders;
    }

    public static void updateOrderStatus(String orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, orderId);
            ps.executeUpdate();
            System.out.println("✅ Order status updated: " + orderId);

        } catch (SQLException e) {
            System.out.println("Error updating order: " + e.getMessage());
        }
    }

    public static void addOrder(Order order) {
        String sql = "INSERT INTO orders (order_id, order_type, status, order_date, total_value) VALUES (?, ?, 'PENDING', ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, order.getOrderId());
            ps.setString(2, order.getType());
            ps.setString(3, order.getDate());
            ps.setDouble(4, order.getTotalValue());
            ps.executeUpdate();
            System.out.println("✅ Order added: " + order.getOrderId());

        } catch (SQLException e) {
            System.out.println("Error adding order: " + e.getMessage());
        }
    }
}