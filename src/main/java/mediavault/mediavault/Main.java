package mediavault.mediavault;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point for the MediaVault JavaFX application.
 * Opens the login screen in the main window when the app starts.
 */
public class Main extends Application {

    /**
     * Called by JavaFX at startup. Loads login.fxml, sets up the main window
     * (title, size and minimum size) and shows it.
     *
     * @param stage the primary window provided by JavaFX
     * @throws Exception if login.fxml cannot be loaded
     */
    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource(
                        "/mediavault/mediavault/login.fxml"
                )
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("MediaVault");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}