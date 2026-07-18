module com.ucv.bankgest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.ucv.bankgest to javafx.fxml;
    opens com.ucv.bankgest.controller to javafx.fxml;

    exports com.ucv.bankgest;
    exports com.ucv.bankgest.controller;
    exports com.ucv.bankgest.model;
    exports com.ucv.bankgest.service;
}
