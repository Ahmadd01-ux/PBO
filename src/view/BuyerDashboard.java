package view;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * BuyerDashboard removed. Minimal stub placeholder kept.
 */
public class BuyerDashboard {
    private Stage stage;

    public BuyerDashboard(Stage stage, Object user) { this.stage = stage; }

    public void show() {
        StackPane root = new StackPane(new Label("Buyer Dashboard removed (stub)."));
        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("Buyer - Stub");
        stage.show();
    }
}
