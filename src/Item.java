import javafx.beans.property.*;

public class Item {
    private final StringProperty id;
    private final StringProperty name;
    private final StringProperty category;
    private final IntegerProperty quantity;
    private final StringProperty location;
    private final DoubleProperty unitPrice;
    private final IntegerProperty reorderPoint;
    private final StringProperty status;
    private final StringProperty valuationMethod;

    public Item(String id, String name, String category, int quantity,
                String location, double unitPrice, int reorderPoint, String valuationMethod) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.category = new SimpleStringProperty(category);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.location = new SimpleStringProperty(location);
        this.unitPrice = new SimpleDoubleProperty(unitPrice);
        this.reorderPoint = new SimpleIntegerProperty(reorderPoint);
        this.valuationMethod = new SimpleStringProperty(valuationMethod);
        this.status = new SimpleStringProperty(computeStatus(quantity, reorderPoint));
    }

    private String computeStatus(int qty, int reorder) {
        if (qty == 0) return "OUT OF STOCK";
        if (qty <= reorder) return "LOW STOCK";
        return "IN STOCK";
    }

    public void setQuantity(int qty) {
        quantity.set(qty);
        status.set(computeStatus(qty, reorderPoint.get()));
    }

    // Getters
    public String getId() { return id.get(); }
    public StringProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getCategory() { return category.get(); }
    public StringProperty categoryProperty() { return category; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    public String getLocation() { return location.get(); }
    public StringProperty locationProperty() { return location; }

    public double getUnitPrice() { return unitPrice.get(); }
    public DoubleProperty unitPriceProperty() { return unitPrice; }

    public int getReorderPoint() { return reorderPoint.get(); }
    public IntegerProperty reorderPointProperty() { return reorderPoint; }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }

    public String getValuationMethod() { return valuationMethod.get(); }
    public StringProperty valuationMethodProperty() { return valuationMethod; }

    public double getTotalValue() { return quantity.get() * unitPrice.get(); }
}
