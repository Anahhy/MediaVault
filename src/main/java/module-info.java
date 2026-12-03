/**
 * Module descriptor for the MediaVault application.
 * Requires JavaFX (controls and FXML), java.sql (for SQLException) and
 * jbcrypt (password hashing). The main and controllers packages are opened to
 * javafx.fxml so FXML files can reach their controllers, and the models
 * package is opened to javafx.base so tables can read the model properties.
 */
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