package com.store;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * MAIN CLASS: Handles the JavaFX GUI Application logic.
 * Demonstrates POLYMORPHISM by handling different Product types in the TableView.
 */
public class Main extends Application {

    private Store store = new Store();
    private Order currentOrder = new Order(new Customer("Guest User", "guest@example.com"));
    private BorderPane mainLayout;
    private StackPane contentArea;
    private TableView<Product> productTable;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Store Management System - JavaFX");

        // Main Layout
        mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        // Navigation Sidebar
        VBox sidebar = createSidebar();
        mainLayout.setLeft(sidebar);

        // Content Area
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));
        mainLayout.setCenter(contentArea);

        // Default Screen
        showDashboard();

        Scene scene = new Scene(mainLayout, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        Label title = new Label("STORE MENU");
        title.getStyleClass().add("sidebar-title");

        Button btnDashboard = new Button("Dashboard");
        Button btnInventory = new Button("Inventory");
        Button btnCart = new Button("Shopping Cart");
        Button btnBill = new Button("Generate Bill");

        btnDashboard.setMaxWidth(Double.MAX_VALUE);
        btnInventory.setMaxWidth(Double.MAX_VALUE);
        btnCart.setMaxWidth(Double.MAX_VALUE);
        btnBill.setMaxWidth(Double.MAX_VALUE);

        btnDashboard.setOnAction(e -> showDashboard());
        btnInventory.setOnAction(e -> showInventory());
        btnCart.setOnAction(e -> showCart());
        btnBill.setOnAction(e -> showBill());

        sidebar.getChildren().addAll(title, btnDashboard, btnInventory, btnCart, btnBill);
        return sidebar;
    }

    private void showDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setAlignment(Pos.CENTER);

        Label welcomeLabel = new Label("Welcome to Store Management System");
        welcomeLabel.getStyleClass().add("header-label");

        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);

        VBox pCount = createStatCard("Total Products", String.valueOf(store.getInventory().size()));
        VBox cCount = createStatCard("Cart Items", String.valueOf(currentOrder.getCartItems().size()));

        stats.getChildren().addAll(pCount, cCount);
        dashboard.getChildren().addAll(welcomeLabel, stats);

        contentArea.getChildren().setAll(dashboard);
    }

    private VBox createStatCard(String title, String value) {
        VBox card = new VBox(10);
        card.getStyleClass().add("stat-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-title");
        Label lblValue = new Label(value);
        lblValue.getStyleClass().add("stat-value");

        card.getChildren().addAll(lblTitle, lblValue);
        return card;
    }

    private void showInventory() {
        VBox inventoryView = new VBox(20);
        Label header = new Label("Product Inventory");
        header.getStyleClass().add("header-label");

        productTable = createProductTable(FXCollections.observableArrayList(store.getInventory()));

        HBox actions = new HBox(10);
        Button btnAdd = new Button("Add Product");
        Button btnUpdate = new Button("Update Stock");
        Button btnDelete = new Button("Delete Product");
        Button btnAddToCart = new Button("Add to Cart");

        btnAdd.setOnAction(e -> showAddProductDialog());
        btnDelete.setOnAction(e -> {
            Product selected = productTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                store.deleteProduct(selected);
                refreshTable();
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select a product to delete.");
            }
        });
        
        btnUpdate.setOnAction(e -> {
            Product selected = productTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showUpdateStockDialog(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select a product to update.");
            }
        });

        btnAddToCart.setOnAction(e -> {
            Product selected = productTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (selected.getStock() > 0) {
                    currentOrder.addProduct(selected);
                    refreshTable();
                    showAlert(Alert.AlertType.INFORMATION, "Success", selected.getName() + " added to cart.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Stock Error", "Product out of stock!");
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select a product to add.");
            }
        });

        actions.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnAddToCart);

        inventoryView.getChildren().addAll(header, productTable, actions);
        contentArea.getChildren().setAll(inventoryView);
    }

    private TableView<Product> createProductTable(ObservableList<Product> data) {
        TableView<Product> table = new TableView<>(data);

        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> cellData.getValue().idProperty());

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> cellData.getValue().nameProperty());

        TableColumn<Product, Number> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cellData -> cellData.getValue().priceProperty());

        TableColumn<Product, Number> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(cellData -> cellData.getValue().stockProperty());

        TableColumn<Product, String> catCol = new TableColumn<>("Category");
        // POLYMORPHISM in action: calling polymorphic getCategory()
        catCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategory()));

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol, catCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        return table;
    }

    private void showAddProductDialog() {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Add New Product");
        dialog.setHeaderText("Enter Product Details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField id = new TextField(); id.setPromptText("ID");
        TextField name = new TextField(); name.setPromptText("Name");
        TextField price = new TextField(); price.setPromptText("Price");
        TextField stock = new TextField(); stock.setPromptText("Stock");
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Electronics", "Clothing"));
        type.setValue("Electronics");
        TextField extra = new TextField(); extra.setPromptText("Brand / Size");

        grid.add(new Label("ID:"), 0, 0); grid.add(id, 1, 0);
        grid.add(new Label("Name:"), 0, 1); grid.add(name, 1, 1);
        grid.add(new Label("Price:"), 0, 2); grid.add(price, 1, 2);
        grid.add(new Label("Stock:"), 0, 3); grid.add(stock, 1, 3);
        grid.add(new Label("Type:"), 0, 4); grid.add(type, 1, 4);
        grid.add(new Label("Brand/Size:"), 0, 5); grid.add(extra, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String pId = id.getText();
                    String pName = name.getText();
                    double pPrice = Double.parseDouble(price.getText());
                    int pStock = Integer.parseInt(stock.getText());
                    String pExtra = extra.getText();

                    if (pId.isEmpty() || pName.isEmpty() || pExtra.isEmpty()) {
                        throw new Exception("All fields are required");
                    }
                    if (pPrice < 0 || pStock < 0) {
                        throw new Exception("Negative values not allowed");
                    }

                    if (type.getValue().equals("Electronics")) {
                        return new Electronics(pId, pName, pPrice, pStock, pExtra);
                    } else {
                        return new Clothing(pId, pName, pPrice, pStock, pExtra);
                    }
                } catch (Exception ex) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", ex.getMessage());
                }
            }
            return null;
        });

        Optional<Product> result = dialog.showAndWait();
        result.ifPresent(product -> {
            store.addProduct(product);
            refreshTable();
        });
    }

    private void showUpdateStockDialog(Product product) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(product.getStock()));
        dialog.setTitle("Update Stock");
        dialog.setHeaderText("Update stock for " + product.getName());
        dialog.setContentText("Enter new stock level:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(stockStr -> {
            try {
                int newStock = Integer.parseInt(stockStr);
                product.setStock(newStock);
                refreshTable();
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Invalid stock value.");
            }
        });
    }

    private void showCart() {
        VBox cartView = new VBox(20);
        Label header = new Label("Shopping Cart");
        header.getStyleClass().add("header-label");

        TableView<Product> cartTable = createProductTable(FXCollections.observableArrayList(currentOrder.getCartItems()));
        
        Label totalLabel = new Label("Total: $" + String.format("%.2f", currentOrder.getTotalAmount()));
        totalLabel.getStyleClass().add("total-label");

        Button btnClear = new Button("Clear Cart");
        btnClear.setOnAction(e -> {
            currentOrder.clear();
            showCart();
        });

        cartView.getChildren().addAll(header, cartTable, totalLabel, btnClear);
        contentArea.getChildren().setAll(cartView);
    }

    private void showBill() {
        VBox billView = new VBox(20);
        billView.setAlignment(Pos.TOP_CENTER);
        Label header = new Label("Final Invoice");
        header.getStyleClass().add("header-label");

        TextArea invoiceArea = new TextArea();
        invoiceArea.setEditable(false);
        invoiceArea.setPrefHeight(400);
        invoiceArea.getStyleClass().add("invoice-text");

        StringBuilder sb = new StringBuilder();
        sb.append("------------------------------------------\n");
        sb.append("          STORE MANAGEMENT SYSTEM          \n");
        sb.append("------------------------------------------\n");
        sb.append("Customer: ").append(currentOrder.getCustomer().getName()).append("\n");
        sb.append("Email: ").append(currentOrder.getCustomer().getEmail()).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-20s %-10s %-10s\n", "Item", "Price", "Category"));
        sb.append("------------------------------------------\n");

        for (Product p : currentOrder.getCartItems()) {
            sb.append(String.format("%-20s %-10.2f %-10s\n", p.getName(), p.getPrice(), p.getCategory()));
        }

        sb.append("------------------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT: $%.2f\n", currentOrder.getTotalAmount()));
        sb.append("------------------------------------------\n");
        sb.append("          Thank you for shopping!         \n");

        invoiceArea.setText(sb.toString());

        Button btnPrint = new Button("Finish & New Order");
        btnPrint.setOnAction(e -> {
            currentOrder = new Order(new Customer("Guest User", "guest@example.com"));
            showDashboard();
        });

        billView.getChildren().addAll(header, invoiceArea, btnPrint);
        contentArea.getChildren().setAll(billView);
    }

    private void refreshTable() {
        if (productTable != null) {
            productTable.setItems(FXCollections.observableArrayList(store.getInventory()));
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
