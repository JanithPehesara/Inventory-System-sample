import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class DashboardPage extends ScrollPane {

    public DashboardPage() {
        getStyleClass().add("page-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox content = new VBox(28);
        content.getStyleClass().add("page-content");
        content.setPadding(new Insets(32));

        // Header
        VBox header = new VBox(4);
        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Real-time inventory overview");
        subtitle.getStyleClass().add("page-subtitle");
        header.getChildren().addAll(title, subtitle);

        // KPI Cards
        HBox kpiRow = new HBox(16);
        kpiRow.getChildren().addAll(
            kpiCard("Total Items",       String.valueOf(DataStore.getItems().size()),       "SKUs tracked",          "#00D9FF"),
            kpiCard("Inventory Value",   String.format("$%,.0f", DataStore.getTotalInventoryValue()), "Current valuation", "#A78BFA"),
            kpiCard("Low / Out Stock",   String.valueOf(DataStore.getLowStockCount()),      "Need attention",         "#F97316"),
            kpiCard("Total Orders",      String.valueOf(DataStore.getTotalOrders()),         "All time orders",       "#34D399")
        );
        for (javafx.scene.Node n : kpiRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Alerts
        VBox alertsBox = buildAlerts();

        // Recent Orders
        VBox recentOrders = buildRecentOrders();

        // Quick stock overview
        VBox stockOverview = buildStockOverview();

        HBox bottomRow = new HBox(16, recentOrders, stockOverview);
        HBox.setHgrow(recentOrders, Priority.ALWAYS);
        HBox.setHgrow(stockOverview, Priority.ALWAYS);

        content.getChildren().addAll(header, kpiRow, alertsBox, bottomRow);
        setContent(content);
    }

    private VBox kpiCard(String title, String value, String sub, String accent) {
        VBox card = new VBox(8);
        card.getStyleClass().add("kpi-card");
        card.setPadding(new Insets(20));

        Rectangle bar = new Rectangle(36, 4);
        bar.setFill(Color.web(accent));
        bar.setArcWidth(4); bar.setArcHeight(4);

        Label valLabel = new Label(value);
        valLabel.getStyleClass().add("kpi-value");
        valLabel.setStyle("-fx-text-fill: " + accent + ";");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("kpi-title");

        Label subLabel = new Label(sub);
        subLabel.getStyleClass().add("kpi-sub");

        card.getChildren().addAll(bar, valLabel, titleLabel, subLabel);
        return card;
    }

    private VBox buildAlerts() {
        VBox box = new VBox(10);
        box.getStyleClass().add("section-box");
        box.setPadding(new Insets(20));

        Label header = new Label("⚠  Alerts & Reorder Suggestions");
        header.getStyleClass().add("section-title");

        VBox alerts = new VBox(8);
        for (Item item : DataStore.getItems()) {
            if (item.getStatus().equals("OUT OF STOCK") || item.getStatus().equals("LOW STOCK")) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add("alert-row");
                row.setPadding(new Insets(10, 14, 10, 14));

                Label dot = new Label(item.getStatus().equals("OUT OF STOCK") ? "●" : "●");
                dot.setStyle("-fx-text-fill: " + (item.getStatus().equals("OUT OF STOCK") ? "#EF4444" : "#F97316") + "; -fx-font-size: 10px;");

                Label nameL = new Label(item.getName());
                nameL.getStyleClass().add("alert-name");

                Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

                Label statusL = new Label(item.getStatus());
                statusL.getStyleClass().add(item.getStatus().equals("OUT OF STOCK") ? "badge-danger" : "badge-warning");

                Label qtyL = new Label("Qty: " + item.getQuantity() + " / Reorder at: " + item.getReorderPoint());
                qtyL.getStyleClass().add("alert-qty");

                row.getChildren().addAll(dot, nameL, sp, qtyL, statusL);
                alerts.getChildren().add(row);
            }
        }

        box.getChildren().addAll(header, alerts);
        return box;
    }

    private VBox buildRecentOrders() {
        VBox box = new VBox(12);
        box.getStyleClass().add("section-box");
        box.setPadding(new Insets(20));

        Label header = new Label("🛒  Recent Orders");
        header.getStyleClass().add("section-title");

        VBox list = new VBox(8);
        int count = 0;
        for (Order order : DataStore.getOrders()) {
            if (count++ >= 5) break;
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 10, 8, 10));
            row.getStyleClass().add("list-row");

            Label idL = new Label(order.getOrderId());
            idL.getStyleClass().add("mono-label");
            idL.setMinWidth(80);

            Label nameL = new Label(order.getItemName());
            nameL.getStyleClass().add("body-label");

            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

            Label typeL = new Label(order.getType());
            typeL.getStyleClass().add(order.getType().equals("PURCHASE") ? "badge-info" : "badge-success");

            Label statusL = new Label(order.getStatus());
            statusL.getStyleClass().add(statusBadge(order.getStatus()));

            row.getChildren().addAll(idL, nameL, sp, typeL, statusL);
            list.getChildren().add(row);
        }

        box.getChildren().addAll(header, list);
        return box;
    }

    private VBox buildStockOverview() {
        VBox box = new VBox(12);
        box.getStyleClass().add("section-box");
        box.setPadding(new Insets(20));

        Label header = new Label("📦  Stock by Location");
        header.getStyleClass().add("section-title");

        String[] warehouses = {"Warehouse A", "Warehouse B", "Warehouse C"};
        String[] colors = {"#00D9FF", "#A78BFA", "#34D399"};

        for (int i = 0; i < warehouses.length; i++) {
            final String wh = warehouses[i];
            long count = DataStore.getItems().stream().filter(it -> it.getLocation().equals(wh)).count();
            int totalQty = DataStore.getItems().stream().filter(it -> it.getLocation().equals(wh)).mapToInt(Item::getQuantity).sum();

            VBox whBox = new VBox(4);
            HBox labelRow = new HBox();
            Label whName = new Label(wh);
            whName.getStyleClass().add("body-label");
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            Label qtyL = new Label(count + " SKUs · " + totalQty + " units");
            qtyL.getStyleClass().add("kpi-sub");
            labelRow.getChildren().addAll(whName, sp, qtyL);

            StackPane barBg = new StackPane();
            barBg.setStyle("-fx-background-color: #1E2A3A; -fx-background-radius: 4;");
            barBg.setPrefHeight(8);

            double pct = Math.min(1.0, totalQty / 300.0);
            HBox barFg = new HBox();
            barFg.setStyle("-fx-background-color: " + colors[i] + "; -fx-background-radius: 4;");
            barFg.setPrefHeight(8);
            barFg.setPrefWidth(pct * 240);

            StackPane.setAlignment(barFg, Pos.CENTER_LEFT);
            barBg.getChildren().add(barFg);

            whBox.getChildren().addAll(labelRow, barBg);
            box.getChildren().add(whBox);
        }

        box.getChildren().add(0, header);
        return box;
    }

    private String statusBadge(String status) {
        return switch (status) {
            case "COMPLETED" -> "badge-success";
            case "SHIPPED"   -> "badge-info";
            default          -> "badge-warning";
        };
    }
}
