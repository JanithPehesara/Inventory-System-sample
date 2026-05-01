import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class StockPage extends VBox {

    private TableView<Item> table;
    private FilteredList<Item> filteredItems;

    public StockPage() {
        getStyleClass().add("page-content");
        setPadding(new Insets(32));
        setSpacing(20);

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("Stock Tracking");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Real-time monitoring of quantity, location & movement");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Item");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showAddDialog());

        header.getChildren().addAll(titleBox, sp, addBtn);

        // Search & filter bar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Search items...");
        search.getStyleClass().add("search-field");
        search.setPrefWidth(280);

        ComboBox<String> locationFilter = new ComboBox<>();
        locationFilter.getItems().addAll("All Locations", "Warehouse A", "Warehouse B", "Warehouse C");
        locationFilter.setValue("All Locations");
        locationFilter.getStyleClass().add("combo-styled");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Status", "IN STOCK", "LOW STOCK", "OUT OF STOCK");
        statusFilter.setValue("All Status");
        statusFilter.getStyleClass().add("combo-styled");

        toolbar.getChildren().addAll(search, locationFilter, statusFilter);

        // Table
        filteredItems = new FilteredList<>(DataStore.getItems(), p -> true);

        search.textProperty().addListener((obs, o, n) -> applyFilter(search, locationFilter, statusFilter));
        locationFilter.valueProperty().addListener((obs, o, n) -> applyFilter(search, locationFilter, statusFilter));
        statusFilter.valueProperty().addListener((obs, o, n) -> applyFilter(search, locationFilter, statusFilter));

        table = new TableView<>(filteredItems);
        table.getStyleClass().add("modern-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Item, String> colId = col("ID", "id", 90);
        TableColumn<Item, String> colName = col("Item Name", "name", 160);
        TableColumn<Item, String> colCat = col("Category", "category", 110);
        TableColumn<Item, Integer> colQty = col("Quantity", "quantity", 80);
        TableColumn<Item, String> colLoc = col("Location", "location", 110);
        TableColumn<Item, Double> colPrice = col("Unit Price", "unitPrice", 100);
        TableColumn<Item, Integer> colReorder = col("Reorder Pt.", "reorderPoint", 90);

        TableColumn<Item, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setMinWidth(110);
        colStatus.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(s);
                badge.getStyleClass().add(switch (s) {
                    case "IN STOCK"    -> "badge-success";
                    case "LOW STOCK"   -> "badge-warning";
                    case "OUT OF STOCK"-> "badge-danger";
                    default            -> "badge-info";
                });
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<Item, Void> colActions = new TableColumn<>("Actions");
        colActions.setMinWidth(160);
        colActions.setCellFactory(c -> new TableCell<>() {
            final Button moveBtn = new Button("Move Stock");
            final Button editBtn = new Button("Edit");
            final HBox box = new HBox(6, moveBtn, editBtn);
            {
                moveBtn.getStyleClass().add("btn-small");
                editBtn.getStyleClass().add("btn-small-outline");
                box.setAlignment(Pos.CENTER_LEFT);
                moveBtn.setOnAction(e -> showMoveDialog(getTableView().getItems().get(getIndex())));
                editBtn.setOnAction(e -> showEditDialog(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        colPrice.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        table.getColumns().addAll(colId, colName, colCat, colQty, colLoc, colPrice, colReorder, colStatus, colActions);

        getChildren().addAll(header, toolbar, table);
    }

    private <T> TableColumn<Item, T> col(String title, String prop, double minW) {
        TableColumn<Item, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setMinWidth(minW);
        return c;
    }

    private void applyFilter(TextField search, ComboBox<String> loc, ComboBox<String> status) {
        filteredItems.setPredicate(item -> {
            boolean matchSearch = search.getText().isEmpty() ||
                item.getName().toLowerCase().contains(search.getText().toLowerCase()) ||
                item.getId().toLowerCase().contains(search.getText().toLowerCase());
            boolean matchLoc = loc.getValue().equals("All Locations") || item.getLocation().equals(loc.getValue());
            boolean matchStatus = status.getValue().equals("All Status") || item.getStatus().equals(status.getValue());
            return matchSearch && matchLoc && matchStatus;
        });
    }

    private void showMoveDialog(Item item) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Move Stock — " + item.getName());
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dlg.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14);
        grid.setPadding(new Insets(20));

        Label curQty = new Label("Current Qty: " + item.getQuantity());
        curQty.getStyleClass().add("body-label");

        TextField deltaField = new TextField();
        deltaField.setPromptText("Enter quantity change (e.g. -10 or +20)");
        deltaField.getStyleClass().add("search-field");

        ComboBox<String> newLoc = new ComboBox<>();
        newLoc.getItems().addAll("Warehouse A", "Warehouse B", "Warehouse C");
        newLoc.setValue(item.getLocation());
        newLoc.getStyleClass().add("combo-styled");

        grid.add(new Label("Current Quantity:"), 0, 0); grid.add(curQty, 1, 0);
        grid.add(new Label("Quantity Change:"), 0, 1);  grid.add(deltaField, 1, 1);
        grid.add(new Label("Move to Location:"), 0, 2); grid.add(newLoc, 1, 2);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int delta = Integer.parseInt(deltaField.getText().replace("+", "").trim());
                    item.setQuantity(Math.max(0, item.getQuantity() + delta));
                    item.locationProperty().set(newLoc.getValue());
                    table.refresh();
                } catch (NumberFormatException ex) {
                    showAlert("Invalid input", "Please enter a valid number.");
                }
            }
        });
    }

    private void showAddDialog() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Add New Item");
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dlg.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14);
        grid.setPadding(new Insets(20));

        TextField idF    = styledField("ITM-0XX");
        TextField nameF  = styledField("Item name");
        TextField catF   = styledField("Category");
        TextField qtyF   = styledField("0");
        TextField priceF = styledField("0.00");
        TextField roF    = styledField("10");
        ComboBox<String> locC = new ComboBox<>();
        locC.getItems().addAll("Warehouse A", "Warehouse B", "Warehouse C");
        locC.setValue("Warehouse A");
        locC.getStyleClass().add("combo-styled");
        ComboBox<String> valC = new ComboBox<>();
        valC.getItems().addAll("FIFO", "LIFO");
        valC.setValue("FIFO");
        valC.getStyleClass().add("combo-styled");

        int r = 0;
        grid.add(new Label("ID:"), 0, r); grid.add(idF, 1, r++);
        grid.add(new Label("Name:"), 0, r); grid.add(nameF, 1, r++);
        grid.add(new Label("Category:"), 0, r); grid.add(catF, 1, r++);
        grid.add(new Label("Quantity:"), 0, r); grid.add(qtyF, 1, r++);
        grid.add(new Label("Unit Price ($):"), 0, r); grid.add(priceF, 1, r++);
        grid.add(new Label("Reorder Point:"), 0, r); grid.add(roF, 1, r++);
        grid.add(new Label("Location:"), 0, r); grid.add(locC, 1, r++);
        grid.add(new Label("Valuation:"), 0, r); grid.add(valC, 1, r++);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    DataStore.getItems().add(new Item(
                        idF.getText(), nameF.getText(), catF.getText(),
                        Integer.parseInt(qtyF.getText()), locC.getValue(),
                        Double.parseDouble(priceF.getText()),
                        Integer.parseInt(roF.getText()), valC.getValue()
                    ));
                } catch (Exception ex) {
                    showAlert("Invalid input", "Please check all fields.");
                }
            }
        });
    }

    private void showEditDialog(Item item) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Edit — " + item.getName());
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        dlg.getDialogPane().getStyleClass().add("dialog-pane");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14);
        grid.setPadding(new Insets(20));

        TextField nameF  = styledField(item.getName());
        TextField qtyF   = styledField(String.valueOf(item.getQuantity()));
        TextField priceF = styledField(String.valueOf(item.getUnitPrice()));
        TextField roF    = styledField(String.valueOf(item.getReorderPoint()));

        grid.add(new Label("Name:"), 0, 0); grid.add(nameF, 1, 0);
        grid.add(new Label("Quantity:"), 0, 1); grid.add(qtyF, 1, 1);
        grid.add(new Label("Unit Price:"), 0, 2); grid.add(priceF, 1, 2);
        grid.add(new Label("Reorder Point:"), 0, 3); grid.add(roF, 1, 3);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    item.nameProperty().set(nameF.getText());
                    item.setQuantity(Integer.parseInt(qtyF.getText()));
                    item.unitPriceProperty().set(Double.parseDouble(priceF.getText()));
                    item.reorderPointProperty().set(Integer.parseInt(roF.getText()));
                    table.refresh();
                } catch (Exception ex) {
                    showAlert("Invalid input", "Please check all fields.");
                }
            }
        });
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField(prompt);
        tf.getStyleClass().add("search-field");
        return tf;
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.showAndWait       ();
    }
}
