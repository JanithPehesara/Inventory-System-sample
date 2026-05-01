import javafx.beans.property.*;

public class Order {
    private final StringProperty orderId;
    private final StringProperty itemName;
    private final StringProperty type; // PURCHASE or SALE
    private final IntegerProperty quantity;
    private final DoubleProperty totalValue;
    private final StringProperty status;
    private final StringProperty date;

    public Order(String orderId, String itemName, String type, int quantity,
                 double totalValue, String status, String date) {
        this.orderId = new SimpleStringProperty(orderId);
        this.itemName = new SimpleStringProperty(itemName);
        this.type = new SimpleStringProperty(type);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.totalValue = new SimpleDoubleProperty(totalValue);
        this.status = new SimpleStringProperty(status);
        this.date = new SimpleStringProperty(date);
    }

    public String getOrderId() { return orderId.get(); }
    public StringProperty orderIdProperty() { return orderId; }

    public String getItemName() { return itemName.get(); }
    public StringProperty itemNameProperty() { return itemName; }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    public double getTotalValue() { return totalValue.get(); }
    public DoubleProperty totalValueProperty() { return totalValue; }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }
}
