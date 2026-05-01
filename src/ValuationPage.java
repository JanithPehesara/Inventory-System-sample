import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class ValuationPage extends ScrollPane {

    public ValuationPage() {
        getStyleClass().add("page-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox content = new VBox(24);
        content.getStyleClass().add("page-content");
        content.setPadding(new Insets(32));

        // Header
        VBox titleBox = new VBox(4);
        Label title = new Label("Inventory Valuation");
        title.getStyleClass().add("page-title");
        Label sub = new Label("FIFO & LIFO financial valuation of stock");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        // Summary cards
        double fifoTotal = DataStore.getItems().stream()
            .filter(i -> i.getValuationMethod().equals("FIFO"))
            .mapToDouble(Item::getTotalValue).sum();
        double lifoTotal = DataStore.getItems().stream()
            .filter(i -> i.getValuationMethod().equals("LIFO"))
            .mapToDouble(Item::getTotalValue).sum();
        double grandTotal = fifoTotal + lifoTotal;

        HBox summaryRow = new HBox(14);
        summaryRow.getChildren().addAll(
            valCard("FIFO Value",  String.format("$%,.2f", fifoTotal),  "First-In First-Out", "#00D9FF"),
            valCard("LIFO Value",  String.format("$%,.2f", lifoTotal),  "Last-In First-Out",  "#A78BFA"),
            valCard("Grand Total", String.format("$%,.2f", grandTotal), "All inventory",      "#34D399")
        );
        for (javafx.scene.Node n : summaryRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Explanation cards
        HBox explainRow = new HBox(14);
        VBox fifoBox = explainBox("FIFO — First-In, First-Out",
            "Assumes the oldest stock (first in) is sold first. Results in lower COGS and higher net income in inflationary periods. Reflects the actual flow of most physical goods. Preferred for tax and accounting transparency.",
            "#00D9FF");
        VBox lifoBox = explainBox("LIFO — Last-In, First-Out",
            "Assumes the newest stock (last in) is sold first. Results in higher COGS and lower taxable income in inflationary markets. Mainly used in the US under GAAP. Reduces inventory holding taxes.",
            "#A78BFA");
        explainRow.getChildren().addAll(fifoBox, lifoBox);
        HBox.setHgrow(fifoBox, Priority.ALWAYS);
        HBox.setHgrow(lifoBox, Priority.ALWAYS);

        // Detailed table
        VBox tableBox = new VBox(12);
        tableBox.getStyleClass().add("section-box");
        tableBox.setPadding(new Insets(20));
        Label tableTitle = new Label("Item-Level Valuation Breakdown");
        tableTitle.getStyleClass().add("section-title");

        TableView<Item> table = new TableView<>(DataStore.getItems());
        table.getStyleClass().add("modern-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(360);

        TableColumn<Item, String> colName = col("Item Name",   "name",            150);
        TableColumn<Item, String> colCat  = col("Category",    "category",        110);
        TableColumn<Item, Integer> colQty = col("Quantity",    "quantity",         80);
        TableColumn<Item, String> colMethod = col("Method",   "valuationMethod",   80);

        TableColumn<Item, Double> colUnit = new TableColumn<>("Unit Price");
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colUnit.setMinWidth(100);
        colUnit.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        TableColumn<Item, Void> colTotal = new TableColumn<>("Total Value");
        colTotal.setMinWidth(120);
        colTotal.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setText(null); return; }
                Item item = getTableView().getItems().get(getIndex());
                setText(String.format("$%,.2f", item.getTotalValue()));
            }
        });

        TableColumn<Item, String> colMethodBadge = new TableColumn<>("Method");
        colMethodBadge.setMinWidth(80);
        colMethodBadge.setCellValueFactory(new PropertyValueFactory<>("valuationMethod"));
        colMethodBadge.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s);
                badge.getStyleClass().add(s.equals("FIFO") ? "badge-info" : "badge-success");
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<Item, Void> colAdjust = new TableColumn<>("Change Method");
        colAdjust.setMinWidth(130);
        colAdjust.setCellFactory(c -> new TableCell<>() {
            final Button btn = new Button("Toggle");
            { btn.getStyleClass().add("btn-small-outline");
              btn.setOnAction(e -> {
                  Item item = getTableView().getItems().get(getIndex());
                  String cur = item.getValuationMethod();
                  item.valuationMethodProperty().set(cur.equals("FIFO") ? "LIFO" : "FIFO");
                  table.refresh();
              });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(colName, colCat, colQty, colUnit, colTotal, colMethodBadge, colAdjust);
        tableBox.getChildren().addAll(tableTitle, table);

        content.getChildren().addAll(titleBox, summaryRow, explainRow, tableBox);
        setContent(content);
    }

    private <T> TableColumn<Item, T> col(String title, String prop, double minW) {
        TableColumn<Item, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setMinWidth(minW);
        return c;
    }

    private VBox valCard(String title, String value, String sub, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("kpi-card");
        card.setPadding(new Insets(20));

        Label valL = new Label(value);
        valL.getStyleClass().add("kpi-value");
        valL.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 22px;");

        Label titleL = new Label(title);
        titleL.getStyleClass().add("kpi-title");

        Label subL = new Label(sub);
        subL.getStyleClass().add("kpi-sub");

        card.getChildren().addAll(valL, titleL, subL);
        return card;
    }

    private VBox explainBox(String title, String body, String accent) {
        VBox box = new VBox(10);
        box.getStyleClass().add("section-box");
        box.setPadding(new Insets(20));
        box.setStyle("-fx-border-color: " + accent + "; -fx-border-width: 0 0 0 3; -fx-border-radius: 0;");

        Label titleL = new Label(title);
        titleL.getStyleClass().add("section-title");
        titleL.setStyle("-fx-text-fill: " + accent + ";");

        Label bodyL = new Label(body);
        bodyL.getStyleClass().add("body-label");
        bodyL.setWrapText(true);

        box.getChildren().addAll(titleL, bodyL);
        return box;
    }
}
