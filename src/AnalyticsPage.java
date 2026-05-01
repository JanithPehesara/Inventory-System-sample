import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsPage extends ScrollPane {

    public AnalyticsPage() {
        getStyleClass().add("page-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox content = new VBox(28);
        content.getStyleClass().add("page-content");
        content.setPadding(new Insets(32));

        // Header
        VBox titleBox = new VBox(4);
        Label title = new Label("Analytics");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Store performance, item insights & demand forecasting");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);

        // Row 1: Category stock bar chart + Location distribution pie
        HBox row1 = new HBox(18);
        VBox categoryChartBox = buildCategoryBarChart();
        VBox locationPieBox   = buildLocationPieChart();
        HBox.setHgrow(categoryChartBox, Priority.ALWAYS);
        HBox.setHgrow(locationPieBox, Priority.ALWAYS);
        row1.getChildren().addAll(categoryChartBox, locationPieBox);

        // Row 2: Value by category bar chart
        VBox valueChart = buildValueBarChart();

        // Row 3: Stock status distribution + Reorder forecast
        HBox row3 = new HBox(18);
        VBox statusChart    = buildStatusPieChart();
        VBox reorderBox     = buildReorderForecast();
        HBox.setHgrow(statusChart, Priority.ALWAYS);
        HBox.setHgrow(reorderBox, Priority.ALWAYS);
        row3.getChildren().addAll(statusChart, reorderBox);

        // Row 4: Simulated order trend line chart
        VBox lineChart = buildOrderTrendChart();

        content.getChildren().addAll(titleBox, row1, valueChart, row3, lineChart);
        setContent(content);
    }

    // ── Bar chart: Quantity per category ──────────────────────────────────────
    private VBox buildCategoryBarChart() {
        VBox box = sectionBox("📦  Stock Quantity by Category");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Category");
        yAxis.setLabel("Total Quantity");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(260);
        chart.getStyleClass().add("invex-chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Integer> catQty = new LinkedHashMap<>();
        for (Item item : DataStore.getItems()) {
            catQty.merge(item.getCategory(), item.getQuantity(), Integer::sum);
        }
        catQty.forEach((cat, qty) -> series.getData().add(new XYChart.Data<>(cat, qty)));
        chart.getData().add(series);

        box.getChildren().add(chart);
        return box;
    }

    // ── Pie chart: Items per warehouse ────────────────────────────────────────
    private VBox buildLocationPieChart() {
        VBox box = sectionBox("🏭  Items by Warehouse");

        PieChart pie = new PieChart();
        pie.setAnimated(false);
        pie.setPrefHeight(260);
        pie.getStyleClass().add("invex-chart");

        Map<String, Long> locCount = DataStore.getItems().stream()
            .collect(Collectors.groupingBy(Item::getLocation, Collectors.counting()));
        locCount.forEach((loc, cnt) -> pie.getData().add(new PieChart.Data(loc + " (" + cnt + ")", cnt)));

        box.getChildren().add(pie);
        return box;
    }

    // ── Bar chart: Total value per category ───────────────────────────────────
    private VBox buildValueBarChart() {
        VBox box = sectionBox("💰  Inventory Value by Category ($)");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Category");
        yAxis.setLabel("Value ($)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(240);
        chart.getStyleClass().add("invex-chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Double> catVal = new LinkedHashMap<>();
        for (Item item : DataStore.getItems()) {
            catVal.merge(item.getCategory(), item.getTotalValue(), Double::sum);
        }
        catVal.forEach((cat, val) -> series.getData().add(new XYChart.Data<>(cat, val)));
        chart.getData().add(series);

        box.getChildren().add(chart);
        return box;
    }

    // ── Pie chart: Stock status distribution ──────────────────────────────────
    private VBox buildStatusPieChart() {
        VBox box = sectionBox("📊  Stock Status Distribution");

        PieChart pie = new PieChart();
        pie.setAnimated(false);
        pie.setPrefHeight(280);
        pie.getStyleClass().add("invex-chart");

        long inStock  = DataStore.getItems().stream().filter(i -> i.getStatus().equals("IN STOCK")).count();
        long lowStock = DataStore.getItems().stream().filter(i -> i.getStatus().equals("LOW STOCK")).count();
        long outStock = DataStore.getItems().stream().filter(i -> i.getStatus().equals("OUT OF STOCK")).count();

        pie.getData().add(new PieChart.Data("In Stock (" + inStock + ")",   inStock));
        pie.getData().add(new PieChart.Data("Low Stock (" + lowStock + ")", lowStock));
        pie.getData().add(new PieChart.Data("Out of Stock (" + outStock + ")", outStock));

        box.getChildren().add(pie);
        return box;
    }

    // ── Reorder forecast list ─────────────────────────────────────────────────
    private VBox buildReorderForecast() {
        VBox box = sectionBox("🔮  Demand Forecast & Reorder Alerts");

        VBox list = new VBox(8);
        List<Item> needReorder = DataStore.getItems().stream()
            .filter(i -> i.getQuantity() <= i.getReorderPoint() * 2)
            .sorted(Comparator.comparingInt(i -> (i.getQuantity() - i.getReorderPoint())))
            .collect(Collectors.toList());

        if (needReorder.isEmpty()) {
            Label ok = new Label("✅  All items above reorder thresholds");
            ok.getStyleClass().add("body-label");
            list.getChildren().add(ok);
        }

        for (Item item : needReorder) {
            VBox row = new VBox(4);
            row.getStyleClass().add("alert-row");
            row.setPadding(new Insets(10, 14, 10, 14));

            HBox top = new HBox(8);
            top.setAlignment(Pos.CENTER_LEFT);
            Label nameL = new Label(item.getName());
            nameL.getStyleClass().add("alert-name");
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            Label urgL = new Label(item.getStatus());
            urgL.getStyleClass().add(item.getStatus().equals("OUT OF STOCK") ? "badge-danger" : "badge-warning");
            top.getChildren().addAll(nameL, sp, urgL);

            int suggestedOrder = Math.max(item.getReorderPoint() * 3 - item.getQuantity(), item.getReorderPoint());
            Label detL = new Label("Current: " + item.getQuantity() + " units  |  Suggested order: " + suggestedOrder + " units");
            detL.getStyleClass().add("kpi-sub");

            // Progress bar
            double pct = item.getReorderPoint() == 0 ? 0 : Math.min(1.0, (double) item.getQuantity() / (item.getReorderPoint() * 2));
            StackPane barBg = new StackPane();
            barBg.setStyle("-fx-background-color: #1E2A3A; -fx-background-radius: 4;");
            barBg.setPrefHeight(6);
            HBox barFg = new HBox();
            String barColor = pct < 0.2 ? "#EF4444" : pct < 0.5 ? "#F97316" : "#34D399";
            barFg.setStyle("-fx-background-color: " + barColor + "; -fx-background-radius: 4;");
            barFg.setPrefHeight(6);
            barFg.setPrefWidth(pct * 280);
            StackPane.setAlignment(barFg, Pos.CENTER_LEFT);
            barBg.getChildren().add(barFg);

            row.getChildren().addAll(top, detL, barBg);
            list.getChildren().add(row);
        }

        box.getChildren().add(list);
        return box;
    }

    // ── Line chart: Simulated monthly order trend ─────────────────────────────
    private VBox buildOrderTrendChart() {
        VBox box = sectionBox("📈  Monthly Order Trend (Simulated)");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Month");
        yAxis.setLabel("Orders");

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setPrefHeight(280);
        chart.getStyleClass().add("invex-chart");

        XYChart.Series<String, Number> purchases = new XYChart.Series<>();
        purchases.setName("Purchases");
        XYChart.Series<String, Number> sales = new XYChart.Series<>();
        sales.setName("Sales");

        String[] months = {"Aug", "Sep", "Oct", "Nov", "Dec", "Jan"};
        int[] pData     = {12, 18, 15, 22, 19, 25};
        int[] sData     = {8,  14, 17, 13, 21, 18};

        for (int i = 0; i < months.length; i++) {
            purchases.getData().add(new XYChart.Data<>(months[i], pData[i]));
            sales.getData().add(new XYChart.Data<>(months[i], sData[i]));
        }

        chart.getData().addAll(purchases, sales);

        box.getChildren().add(chart);
        return box;
    }

    private VBox sectionBox(String title) {
        VBox box = new VBox(14);
        box.getStyleClass().add("section-box");
        box.setPadding(new Insets(20));

        Label titleL = new Label(title);
        titleL.getStyleClass().add("section-title");
        box.getChildren().add(titleL);
        return box;
    }
}
