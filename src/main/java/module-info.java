module mediavault.mediavault {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;

    opens mediavault.mediavault to javafx.fxml;
    opens mediavault.mediavault.controllers to javafx.fxml;
    opens mediavault.mediavault.models to javafx.base;

    exports mediavault.mediavault;
    exports mediavault.mediavault.controllers;
    exports mediavault.mediavault.models;
    exports mediavault.mediavault.dao;
}
