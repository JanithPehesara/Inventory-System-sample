import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class OrderPage extends VBox {

    public OrderPage() {
        getStyleClass().add("page-content");
        setPadding(new Insets(32));
        setSpacing(20);

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("Order Management");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Coordinate purchases and sales orders");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Button addBtn = new Button("+ New Order");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showNewOrderDialog());

        header.getChildren().addAll(titleBox, sp, addBtn);

        // Summary cards
        long purchases = DataStore.getOrders().stream().filter(o -> o.getType().equals("PURCHASE")).count();
        long sales     = DataStore.getOrders().stream().filter(o -> o.getType().equals("SALE")).count();
        long pending   = DataStore.getOrders().stream().filter(o -> o.getStatus().equals("PENDING")).count();
        double totalVal= DataStore.getOrders().stream().mapToDouble(Order::getTotalValue).sum();

        HBox summaryRow = new HBox(14);
        summaryRow.getChildren().addAll(
            summaryCard("Purchase Orders", String.valueOf(purchases), "#00D9FF"),
            summaryCard("Sales Orders",    String.valueOf(sales),     "#34D399"),
            summaryCard("Pending",         String.valueOf(pending),   "#F97316"),
            summaryCard("Total Value",     String.format("$%,.0f", totalVal), "#A78BFA")
        );
        for (javafx.scene.Node n : summaryRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Filter toolbar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Search orders...");
        search.getStyleClass().add("search-field");
        search.setPrefWidth(260);

        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("All Types", "PURCHASE", "SALE");
        typeFilter.setValue("All Types");
        typeFilter.getStyleClass().add("combo-styled");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Status", "PENDING", "SHIPPED", "COMPLETED");
        statusFilter.setValue("All Status");
        statusFilter.getStyleClass().add("combo-styled");

        toolbar.getChildren().addAll(search, typeFilter, statusFilter);

        // Table
        FilteredList<Order> filteredOrders = new FilteredList<>(DataStore.getOrders(), p -> true);
        search.textProperty().addListener((obs, o, n) -> applyFilter(filteredOrders, search, typeFilter, statusFilter));
        typeFilter.valueProperty().addListener((obs, o, n) -> applyFilter(filteredOrders, search, typeFilter, statusFilter));
        statusFilter.valueProperty().addListener((obs, o, n) -> applyFilter(filteredOrders, search, typeFilter, statusFilter));

        TableView<Order> table = new TableView<>(filteredOrders);
        table.getStyleClass().add("modern-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Order, String> colId   = col("Order ID",   "orderId",    100);
        TableColumn<Order, String> colName = col("Item",       "itemName",   160);
        TableColumn<Order, String> colDate = col("Date",       "date",       110);
        TableColumn<Order, Integer> colQty = col("Qty",        "quantity",   70);

        TableColumn<Order, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setMinWidth(90);
        colType.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s);
                badge.getStyleClass().add(s.equals("PURCHASE") ? "badge-info" : "badge-success");
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<Order, Double> colVal = new TableColumn<>("Value");
        colVal.setCellValueFactory(new PropertyValueFactory<>("totalValue"));
        colVal.setMinWidth(100);
        colVal.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%,.2f", v));
            }
        });

        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setMinWidth(110);
        colStatus.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s);
                badge.getStyleClass().add(switch (s) {
                    case "COMPLETED" -> "badge-success";
                    case "SHIPPED"   -> "badge-info";
                    default          -> "badge-warning";
                });
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<Order, Void> colActions = new TableColumn<>("Actions");
        colActions.setMinWidth(120);
        colActions.setCellFactory(c -> new TableCell<>() {
            final Button updateBtn = new Button("Update Status");
            { updateBtn.getStyleClass().add("btn-small");
              updateBtn.setOnAction(e -> {
                  Order o = getTableView().getItems().get(getIndex());
                  showStatusDialog(o, table);
              });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : updateBtn);
            }
        });

        table.getColumns().addAll(colId, colName, colDate, colQty, colType, colVal, colStatus, colActions);

        getChildren().addAll(header, summaryRow, toolbar, table);
    }

    private <T> TableColumn<Order, T> col(String title, String prop, double minW) {
        TableColumn<Order, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setMinWidth(minW);
        return c;
    }

    private HBox summaryCard(String label, String value, String color) {
        HBox card = new HBox(12);
        card.getStyleClass().add("kpi-card");
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);

        VBox texts = new VBox(2);
        Label valL = new Label(value);
        valL.getStyleClass().add("kpi-value");
        valL.setStyle("-fx-text-fill: " + color + ";");
        Label lblL = new Label(label);
        lblL.getStyleClass().add("kpi-sub");
        texts.getChildren().addAll(valL, lblL);

        card.getChildren().add(texts);
        return card;
    }

    private void applyFilter(FilteredList<Order> list, TextField search,
                              ComboBox<String> type, ComboBox<String> status) {
        list.setPredicate(o -> {
            boolean ms = search.getText().isEmpty() ||
                o.getOrderId().toLowerCase().contains(search.getText().toLowerCase()) ||
                o.getItemName().toLowerCase().contains(search.getText().toLowerCase());
            boolean mt = type.getValue().equals("All Types") || o.getType().equals(type.getValue());
            boolean mst = status.getValue().equals("All Status") || o.getStatus().equals(status.getValue());
            return ms && mt && mst;
        });
    }

    private void showStatusDialog(Order order, TableView<Order> table) {
        ChoiceDialog<String> dlg = new ChoiceDialog<>(order.getStatus(), "PENDING", "SHIPPED", "COMPLETED");
        dlg.setTitle("Update Order Status");
        dlg.setHeaderText("Order: " + order.getOrderId());
        dlg.setContentText("Select new status:");
        dlg.showAndWait().ifPresent(s -> {
            order.statusProperty().set(s);
            table.refresh();
        });
    }

    private void showNewOrderDialog() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("New Order");
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dlg.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14);
        grid.setPadding(new Insets(20));

        TextField idF    = tf("ORD-XXXX");
        ComboBox<String> itemC = new ComboBox<>();
        DataStore.getItems().forEach(i -> itemC.getItems().add(i.getName()));
        itemC.getStyleClass().add("combo-styled");
        if (!itemC.getItems().isEmpty()) itemC.setValue(itemC.getItems().get(0));

        ComboBox<String> typeC = new ComboBox<>();
        typeC.getItems().addAll("PURCHASE", "SALE");
        typeC.setValue("PURCHASE");
        typeC.getStyleClass().add("combo-styled");

        TextField qtyF = tf("0");
        TextField valF = tf("0.00");
        TextField dateF = tf("2024-01-25");

        int r = 0;
        grid.add(new Label("Order ID:"), 0, r); grid.add(idF, 1, r++);
        grid.add(new Label("Item:"), 0, r); grid.add(itemC, 1, r++);
        grid.add(new Label("Type:"), 0, r); grid.add(typeC, 1, r++);
        grid.add(new Label("Quantity:"), 0, r); grid.add(qtyF, 1, r++);
        grid.add(new Label("Total Value:"), 0, r); grid.add(valF, 1, r++);
        grid.add(new Label("Date:"), 0, r); grid.add(dateF, 1, r++);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    DataStore.getOrders().add(new Order(
                        idF.getText(), itemC.getValue(), typeC.getValue(),
                        Integer.parseInt(qtyF.getText()),
                        Double.parseDouble(valF.getText()),
                        "PENDING", dateF.getText()
                    ));
                } catch (Exception ex) { /* ignore */ }
            }
        });
    }

    private TextField tf(String prompt) {
        TextField t = new TextField(prompt);
        t.getStyleClass().add("search-field");
        return t;
    }
}
