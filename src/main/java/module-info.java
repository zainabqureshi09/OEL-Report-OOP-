module com.store {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.store to javafx.fxml, javafx.base;
    exports com.store;
}
