module com.example.autocrm {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.mysql.cj;

    opens com.example.autocrm to javafx.fxml;
    exports com.example.autocrm;
    exports com.example.autocrm.ui;
}
