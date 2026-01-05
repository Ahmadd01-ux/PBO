package view;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * AdminDashboard removed. This stub provides a minimal placeholder.
 */
public class AdminDashboard {
    private Stage stage;

    public AdminDashboard(Stage stage, Object user) { 
        this.stage = stage; 
    }

    public void show() {
        StackPane root = new StackPane(new Label("Admin Dashboard removed (stub)."));
        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("Admin - Stub");
        stage.show();
    }
}
