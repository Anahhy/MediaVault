module mediavault.mediavault {
    requires javafx.controls;
    requires javafx.fxml;


    opens mediavault.mediavault to javafx.fxml;
    exports mediavault.mediavault;
}