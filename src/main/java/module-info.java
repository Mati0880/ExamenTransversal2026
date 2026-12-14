module com.empresaduoc.smartphonestore {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.empresaduoc.smartphonestore.controller to javafx.fxml;
    opens com.empresaduoc.smartphonestore.model to javafx.base;
    exports com.empresaduoc.smartphonestore.app;
}
