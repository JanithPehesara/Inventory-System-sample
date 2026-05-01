import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class MainLayout extends BorderPane {

    private StackPane contentArea;
    private Button activeBtn;

    // Pages (lazy init)
    private DashboardPage dashboardPage;
    private StockPage stockPage;
    private OrderPage orderPage;
    private ValuationPage valuationPage;
    private AnalyticsPage analyticsPage;

    public MainLayout() {
        getStyleClass().add("main-layout");
        VBox sidebar = buildSidebar();
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");

        setLeft(sidebar);
        setCenter(contentArea);

        showDashboard();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        // Logo
        VBox logoBox = new VBox(4);
        logoBox.getStyleClass().add("logo-box");
        Label logoLabel = new Label("INVEX");
        logoLabel.getStyleClass().add("logo-text");
        Label logoSub = new Label("Inventory System");
        logoSub.getStyleClass().add("logo-sub");
        logoBox.getChildren().addAll(logoLabel, logoSub);

        // Nav buttons
        Button btnDash     = navButton("⬛  Dashboard",   "dashboard");
        Button btnStock    = navButton("📦  Stock",        "stock");
        Button btnOrders   = navButton("🛒  Orders",       "orders");
        Button btnValuation= navButton("💰  Valuation",    "valuation");
        Button btnAnalytics= navButton("📊  Analytics",    "analytics");

        btnDash.setOnAction(e -> { showDashboard(); setActive(btnDash); });
        btnStock.setOnAction(e -> { showStock(); setActive(btnStock); });
        btnOrders.setOnAction(e -> { showOrders(); setActive(btnOrders); });
        btnValuation.setOnAction(e -> { showValuation(); setActive(btnValuation); });
        btnAnalytics.setOnAction(e -> { showAnalytics(); setActive(btnAnalytics); });

        setActive(btnDash);

        VBox navBox = new VBox(4, btnDash, btnStock, btnOrders, btnValuation, btnAnalytics);
        navBox.setPadding(new Insets(16, 0, 0, 0));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label version = new Label("v1.0.0 — INVEX");
        version.getStyleClass().add("version-label");
        version.setPadding(new Insets(0, 0, 16, 20));

        sidebar.getChildren().addAll(logoBox, navBox, spacer, version);
        return sidebar;
    }

    private Button navButton(String text, String id) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setId("nav-" + id);
        return btn;
    }

    private void setActive(Button btn) {
        if (activeBtn != null) activeBtn.getStyleClass().remove("nav-btn-active");
        activeBtn = btn;
        btn.getStyleClass().add("nav-btn-active");
    }

    private void showDashboard() {
        if (dashboardPage == null) dashboardPage = new DashboardPage();
        contentArea.getChildren().setAll(dashboardPage);
    }

    private void showStock() {
        if (stockPage == null) stockPage = new StockPage();
        contentArea.getChildren().setAll(stockPage);
    }

    private void showOrders() {
        if (orderPage == null) orderPage = new OrderPage();
        contentArea.getChildren().setAll(orderPage);
    }

    private void showValuation() {
        if (valuationPage == null) valuationPage = new ValuationPage();
        contentArea.getChildren().setAll(valuationPage);
    }

    private void showAnalytics() {
        if (analyticsPage == null) analyticsPage = new AnalyticsPage();
        contentArea.getChildren().setAll(analyticsPage);
    }
}
