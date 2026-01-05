package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.JakCard;
import data.DataStore;

/**
 * Tampilan untuk membeli JakCard baru (Rp 30.000)
 * User tidak memiliki JakCard dan harus membeli terlebih dahulu
 */
public class JakCardPurchaseView {
    private Stage stage;
    private JakCard newCard;
    private Runnable onPurchaseComplete;
    private Runnable onBack;
    
    public JakCardPurchaseView(Stage stage) {
        this.stage = stage;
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
        stage.setTitle("Beli JakCard - Monas Ticket");
        stage.show();
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #1a472a; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        
        Label title = new Label("Beli JakCard Baru");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        
        header.getChildren().add(title);
        return header;
    }
    
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #f5f5f5;");
        
        // Info section
        VBox infoBox = new VBox(15);
        infoBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        infoBox.setPrefWidth(500);
        
        Label infoTitle = new Label("Anda belum memiliki JakCard");
        infoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        infoTitle.setTextFill(Color.web("#d32f2f"));
        
        Label desc1 = new Label("JakCard adalah kartu pembayaran elektronik untuk transaksi di Monas.");
        desc1.setWrapText(true);
        desc1.setFont(Font.font("Arial", 12));
        
        Label desc2 = new Label("Silahkan membeli JakCard baru dengan harga Rp 30.000");
        desc2.setWrapText(true);
        desc2.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        desc2.setTextFill(Color.web("#1a472a"));
        
        infoBox.getChildren().addAll(infoTitle, desc1, desc2);
        
        // Price breakdown section
        VBox priceBox = new VBox(12);
        priceBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: #f9f9f9;");
        priceBox.setPrefWidth(500);
        
        Label priceTitle = new Label("Detail Pembelian:");
        priceTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        // Price items
        VBox priceItems = new VBox(8);
        priceItems.setPadding(new Insets(10, 0, 0, 0));
        
        priceItems.getChildren().addAll(
            createPriceRow("Harga JakCard", "Rp 30.000"),
            createPriceRow("Saldo Awal Otomatis", "Rp 20.000"),
            createDivider(),
            createPriceTotalRow("Total Pembayaran", "Rp 50.000")
        );
        
        priceBox.getChildren().addAll(priceTitle, priceItems);
        
        // Note section
        Label noteTitle = new Label("Catatan:");
        noteTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        noteTitle.setTextFill(Color.web("#f57c00"));
        
        Label note = new Label("Saldo JakCard Anda akan otomatis terisi Rp 20.000 setelah membeli kartu. " +
                               "Anda bisa langsung menggunakan kartu ini untuk membeli tiket.");
        note.setWrapText(true);
        note.setFont(Font.font("Arial", 11));
        
        content.getChildren().addAll(infoBox, priceBox, noteTitle, note);
        return content;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setPadding(new Insets(20));
        footer.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1 0 0 0;");
        footer.setAlignment(Pos.CENTER);
        
        // Buttons
        Button buyButton = new Button("✓ Beli JakCard Sekarang");
        buyButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-radius: 3;");
        buyButton.setOnMouseEntered(e -> buyButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        buyButton.setOnMouseExited(e -> buyButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        buyButton.setOnAction(e -> handlePurchase());
        
        Button cancelButton = new Button("✗ Batal");
        cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #999; -fx-text-fill: white; -fx-border-radius: 3;");
        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #666; -fx-text-fill: white;"));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #999; -fx-text-fill: white;"));
        cancelButton.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });
        
        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(buyButton, cancelButton);
        
        footer.getChildren().add(buttonBox);
        return footer;
    }
    
    private VBox createPriceRow(String label, String value) {
        VBox row = new VBox();
        row.setStyle("-fx-padding: 0;");
        
        // Create a horizontal box for alignment
        javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox();
        hbox.setSpacing(20);
        
        Label labelField = new Label(label);
        labelField.setFont(Font.font("Arial", 11));
        labelField.setMinWidth(200);
        
        Label valueField = new Label(value);
        valueField.setFont(Font.font("Arial", 11));
        valueField.setTextFill(Color.web("#333"));
        valueField.setMinWidth(150);
        valueField.setAlignment(Pos.CENTER_RIGHT);
        
        hbox.getChildren().addAll(labelField, valueField);
        row.getChildren().add(hbox);
        return row;
    }
    
    private VBox createPriceTotalRow(String label, String value) {
        VBox row = new VBox();
        row.setStyle("-fx-padding: 8 0 0 0; -fx-border-color: #ccc; -fx-border-width: 1 0 0 0;");
        
        javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox();
        hbox.setSpacing(20);
        hbox.setPadding(new Insets(8, 0, 0, 0));
        
        Label labelField = new Label(label);
        labelField.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        labelField.setMinWidth(200);
        
        Label valueField = new Label(value);
        valueField.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        valueField.setTextFill(Color.web("#1a472a"));
        valueField.setMinWidth(150);
        valueField.setAlignment(Pos.CENTER_RIGHT);
        
        hbox.getChildren().addAll(labelField, valueField);
        row.getChildren().add(hbox);
        return row;
    }
    
    private javafx.scene.layout.HBox createDivider() {
        javafx.scene.layout.HBox divider = new javafx.scene.layout.HBox();
        divider.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        divider.setPrefHeight(1);
        divider.setPadding(new Insets(5, 0, 5, 0));
        return divider;
    }
    
    private void handlePurchase() {
        // Create new JakCard with Rp 20.000 initial balance
        String cardNumber = "JC-" + String.format("%04d", (int)(Math.random() * 10000));
        newCard = new JakCard(cardNumber, 20000);
        
        // Add to DataStore
        DataStore.getInstance().addCard(newCard);
        DataStore.getInstance().saveAllData();
        
        // Notify completion
        if (onPurchaseComplete != null) {
            onPurchaseComplete.run();
        }
    }
    
    public void setOnPurchaseComplete(Runnable callback) {
        this.onPurchaseComplete = callback;
    }

    public void setOnBack(Runnable callback) {
        this.onBack = callback;
    }
    
    public JakCard getNewCard() {
        return newCard;
    }
}
