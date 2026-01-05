package view;

import model.JakCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Top-up View untuk menambah saldo JakCard
 * Ditampilkan ketika saldo tidak cukup untuk membeli tiket
 */
public class TopUpView {
    private Stage stage;
    private JakCard card;
    private Runnable onComplete;
    private Runnable onBack;

    public TopUpView(Stage stage, JakCard card) {
        this.stage = stage;
        this.card = card;
    }

    public void setOnComplete(Runnable callback) {
        this.onComplete = callback;
    }

    public void setOnBack(Runnable callback) {
        this.onBack = callback;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Header
        VBox header = createHeader();
        root.setTop(header);
        
        // Content
        VBox content = createContent();
        root.setCenter(content);
        
        // Footer
        VBox footer = createFooter();
        root.setBottom(footer);
        
        Scene scene = new Scene(root, 600, 500);
        stage.setScene(scene);
        stage.setTitle("Top Up Saldo - Monas Ticket");
        stage.show();
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #f57c00; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        
        Label title = new Label("⚠️  Top Up Saldo");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        
        Label subtitle = new Label("Saldo Anda tidak cukup untuk membeli tiket");
        subtitle.setFont(Font.font("Arial", 12));
        subtitle.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(title, subtitle);
        return header;
    }
    
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #f5f5f5;");
        
        // Current balance section
        VBox balanceBox = new VBox(10);
        balanceBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        balanceBox.setPrefWidth(500);
        
        Label balanceTitle = new Label("Saldo Saat Ini");
        balanceTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        balanceTitle.setTextFill(Color.web("#666"));
        
        Label cardNumber = new Label("Kartu: " + card.getCardNumber());
        cardNumber.setFont(Font.font("Arial", 11));
        
        Label balanceAmount = new Label("Rp " + String.format("%,d", (long)card.getBalance()));
        balanceAmount.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        balanceAmount.setTextFill(Color.web("#1a472a"));
        
        balanceBox.getChildren().addAll(balanceTitle, cardNumber, balanceAmount);
        
        // Top-up options section
        Label optionTitle = new Label("Pilih nominal Top Up:");
        optionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        VBox buttonGrid = new VBox(10);
        buttonGrid.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        buttonGrid.setPrefWidth(500);
        
        // Quick amount buttons
        int[][] amounts = {
            {50000, 100000},
            {200000, 500000}
        };
        
        for (int[] row : amounts) {
            HBox rowBox = new HBox(10);
            rowBox.setAlignment(Pos.CENTER);
            
            for (int amount : row) {
                Button btn = createTopUpButton(amount);
                rowBox.getChildren().add(btn);
            }
            
            buttonGrid.getChildren().add(rowBox);
        }
        
        // Custom amount section
        Label customLabel = new Label("Atau masukkan jumlah lain:");
        customLabel.setFont(Font.font("Arial", 11));
        customLabel.setTextFill(Color.web("#666"));
        
        HBox customBox = new HBox(10);
        customBox.setAlignment(Pos.CENTER);
        
        TextField customInput = new TextField();
        customInput.setPromptText("Rp 0");
        customInput.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        customInput.setPrefWidth(250);
        
        Button customBtn = new Button("Top Up");
        customBtn.setStyle("-fx-font-size: 11; -fx-padding: 10 20; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;");
        customBtn.setOnMouseEntered(e -> customBtn.setStyle("-fx-font-size: 11; -fx-padding: 10 20; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        customBtn.setOnMouseExited(e -> customBtn.setStyle("-fx-font-size: 11; -fx-padding: 10 20; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        customBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(customInput.getText());
                if (amount > 0) {
                    card.topUp(amount);
                    proceedToPayment();
                }
            } catch (NumberFormatException ex) {
                // Ignore invalid input
            }
        });
        
        customBox.getChildren().addAll(customInput, customBtn);
        
        buttonGrid.getChildren().addAll(customLabel, customBox);
        
        content.getChildren().addAll(balanceBox, optionTitle, buttonGrid);
        return content;
    }
    
    private Button createTopUpButton(int amount) {
        Button btn = new Button("Rp " + String.format("%,d", amount));
        btn.setStyle("-fx-font-size: 12; -fx-padding: 15 25; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-radius: 3;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-font-size: 12; -fx-padding: 15 25; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-font-size: 12; -fx-padding: 15 25; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        btn.setOnAction(e -> {
            card.topUp(amount);
            proceedToPayment();
        });
        return btn;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setPadding(new Insets(20));
        footer.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1 0 0 0;");
        footer.setAlignment(Pos.CENTER);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button backButton = new Button("← Kembali");
        backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        backButton.setOnMouseEntered(e -> backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold;"));
        backButton.setOnMouseExited(e -> backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;"));
        backButton.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });
        
        Label note = new Label("Catatan: Top up dilakukan melalui loket ATM atau aplikasi perbankan Anda");
        note.setFont(Font.font("Arial", 10));
        note.setTextFill(Color.web("#999"));
        
        buttonBox.getChildren().add(backButton);
        footer.getChildren().addAll(buttonBox, note);
        return footer;
    }
    
    private void proceedToPayment() {
        if (onComplete != null) {
            onComplete.run();
        }
    }
}
