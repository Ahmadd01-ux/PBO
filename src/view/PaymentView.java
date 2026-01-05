package view;

import data.DataStore;
import model.JakCard;
import model.Transaksi;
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

/**
 * Payment View untuk memproses pembayaran tiket
 * Menampilkan ringkasan pesanan dan tombol bayar
 */
public class PaymentView {
    private Stage stage;
    private JakCard card;
    private TicketSelectionView.TicketSelection ticketSelection;
    private Runnable onSuccess;
    private Runnable onBack;

    public PaymentView(Stage stage, JakCard card, TicketSelectionView.TicketSelection ticketSelection) {
        this.stage = stage;
        this.card = card;
        this.ticketSelection = ticketSelection;
    }

    public void setOnSuccess(Runnable callback) {
        this.onSuccess = callback;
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
        
        Scene scene = new Scene(root, 600, 550);
        stage.setScene(scene);
        stage.setTitle("Pembayaran - Monas Ticket");
        stage.show();
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #1a472a; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        
        Label title = new Label("💳 Konfirmasi Pembayaran");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        
        header.getChildren().add(title);
        return header;
    }
    
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #f5f5f5;");
        
        // Order summary section
        VBox summaryBox = new VBox(12);
        summaryBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        summaryBox.setPrefWidth(500);
        
        Label summaryTitle = new Label("Ringkasan Pesanan");
        summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        summaryTitle.setTextFill(Color.web("#1a472a"));
        
        Label ticketType = new Label("Tiket: " + ticketSelection.ticket.getNamaTiket());
        ticketType.setFont(Font.font("Arial", 12));
        
        Label ticketCategory = new Label("Kategori: " + ticketSelection.category);
        ticketCategory.setFont(Font.font("Arial", 12));
        
        Label ticketQuantity = new Label("Jumlah: " + ticketSelection.quantity);
        ticketQuantity.setFont(Font.font("Arial", 12));
        
        Label ticketPrice = new Label("Harga Satuan: Rp " + String.format("%,d", (long)ticketSelection.price));
        ticketPrice.setFont(Font.font("Arial", 12));
        
        Label ticketTotal = new Label("Total: Rp " + String.format("%,d", (long)(ticketSelection.price * ticketSelection.quantity)));
        ticketTotal.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        ticketTotal.setTextFill(Color.web("#d32f2f"));
        
        summaryBox.getChildren().addAll(summaryTitle, ticketType, ticketCategory, ticketQuantity,
                                        createDivider(), ticketPrice, ticketTotal);
        
        // Payment method section
        VBox paymentBox = new VBox(10);
        paymentBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        paymentBox.setPrefWidth(500);
        
        Label paymentTitle = new Label("Metode Pembayaran");
        paymentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        paymentTitle.setTextFill(Color.web("#1a472a"));
        
        Label cardInfo = new Label("Kartu: " + card.getCardNumber());
        cardInfo.setFont(Font.font("Arial", 12));
        
        Label currentBalance = new Label("Saldo Sekarang: Rp " + String.format("%,d", (long)card.getBalance()));
        currentBalance.setFont(Font.font("Arial", 12));
        
        double totalAmount = ticketSelection.price * ticketSelection.quantity;
        Label afterPayment = new Label("Saldo Setelah: Rp " + 
                                       String.format("%,d", (long)(card.getBalance() - totalAmount)));
        afterPayment.setFont(Font.font("Arial", 12));
        afterPayment.setTextFill(Color.web("#1a472a"));
        
        paymentBox.getChildren().addAll(paymentTitle, cardInfo, currentBalance, 
                                       createDivider(), afterPayment);
        
        content.getChildren().addAll(summaryBox, paymentBox);
        return content;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setPadding(new Insets(20));
        footer.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1 0 0 0;");
        footer.setAlignment(Pos.CENTER);
        
        // Buttons
        Button payButton = new Button("✓ Bayar Sekarang");
        payButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;");
        payButton.setOnMouseEntered(e -> payButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        payButton.setOnMouseExited(e -> payButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        payButton.setOnAction(e -> processPayment());
        
        Button cancelButton = new Button("✗ Batal");
        cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #999; -fx-text-fill: white;");
        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #666; -fx-text-fill: white;"));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle("-fx-font-size: 14; -fx-padding: 12 40; -fx-background-color: #999; -fx-text-fill: white;"));
        cancelButton.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });
        
        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(payButton, cancelButton);
        
        footer.getChildren().add(buttonBox);
        return footer;
    }
    
    private VBox createDivider() {
        VBox divider = new VBox();
        divider.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        divider.setPrefHeight(1);
        divider.setPadding(new Insets(5, 0, 5, 0));
        return divider;
    }
    
    private void processPayment() {
        // Create transaction object using Tiket data (which has jumlah and tanggal_beli)
        Transaksi transaksi = new Transaksi(
            card.getCardNumber(),
            ticketSelection.ticket,
            ticketSelection.category,
            (ticketSelection.buyerName != null && !ticketSelection.buyerName.isEmpty()) ? ticketSelection.buyerName : "Umum"
        );

        // Attempt to process payment using Transaksi logic
        if (!transaksi.prosesPembayaran(card)) {
            showAlert("Saldo Tidak Cukup", "Saldo kartu Anda tidak cukup untuk membeli tiket ini.");
            return;
        }

        // Save transaction and persist card
        DataStore.getInstance().addTransaction(transaksi);
        DataStore.getInstance().updateCard(card);
        DataStore.getInstance().saveAllData();

        // Proceed to receipt
        if (onSuccess != null) {
            onSuccess.run();
        }
    }
    
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
