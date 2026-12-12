module com.empresaduoc.smartphonestore {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.empresaduoc.smartphonestore to javafx.fxml;
    exports com.empresaduoc.smartphonestore;
}