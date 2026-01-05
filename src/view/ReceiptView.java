package view;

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
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Receipt View untuk menampilkan bukti pembayaran
 * Final step dalam alur pembelian tiket
 */
public class ReceiptView {
    private Stage stage;
    private JakCard card;
    private Transaksi transaction;
    private TicketSelectionView.TicketSelection ticketSelection;
    private Runnable onBack;

    public ReceiptView(Stage stage, JakCard card, Transaksi transaction, 
                       TicketSelectionView.TicketSelection ticketSelection) {
        this.stage = stage;
        this.card = card;
        this.transaction = transaction;
        this.ticketSelection = ticketSelection;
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
        
        Scene scene = new Scene(root, 600, 700);
        stage.setScene(scene);
        stage.setTitle("Bukti Pembelian - Monas Ticket");
        stage.show();
    }
    
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #1a472a; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        
        Label title = new Label("✓ TRANSAKSI BERHASIL");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#4caf50"));
        
        Label subtitle = new Label("Bukti Pembelian Tiket Monas");
        subtitle.setFont(Font.font("Arial", 12));
        subtitle.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(title, subtitle);
        return header;
    }
    
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #f5f5f5;");
        
        // Receipt box
        VBox receiptBox = new VBox(15);
        receiptBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 25; -fx-background-color: white;");
        receiptBox.setPrefWidth(500);
        
        // Transaction ID section
        VBox idSection = createReceiptSection("ID Transaksi", transaction.getId());
        
        // Buyer info section
        VBox buyerSection = createReceiptSection(
            "Pembeli",
            transaction.getNamaPembeli() != null ? transaction.getNamaPembeli() : "Umum"
        );
        
        // Ticket info section
        VBox ticketSection = createReceiptSection(
            "Informasi Tiket",
            "Jenis: " + ticketSelection.ticket.getNamaTiket() + "\n" +
            "Kategori: " + ticketSelection.category + "\n" +
            "Harga Satuan: Rp " + String.format("%,d", (long)ticketSelection.price) + "\n" +
            "Jumlah: " + transaction.getJumlah() + "\n" +
            "Total: Rp " + String.format("%,d", (long)transaction.hitungTotal())
        );
        
        // Card info section
        VBox cardSection = createReceiptSection(
            "Metode Pembayaran",
            "Kartu: " + card.getCardNumber() + "\n" +
            "Saldo Akhir: Rp " + String.format("%,d", (long)card.getBalance())
        );
        
        // Timestamp section
        String timestamp = formatTimestamp(transaction.getTimestamp());
        VBox timeSection = createReceiptSection("Waktu Transaksi", timestamp);
        
        receiptBox.getChildren().addAll(
            idSection, 
            createDivider(),
            buyerSection,
            createDivider(),
            ticketSection,
            createDivider(),
            cardSection,
            createDivider(),
            timeSection
        );
        
        // Access info section
        VBox accessBox = new VBox(10);
        accessBox.setStyle("-fx-border-color: #4caf50; -fx-border-radius: 5; -fx-padding: 15; -fx-background-color: #e8f5e9; -fx-border-width: 2;");
        accessBox.setPrefWidth(500);
        
        Label accessTitle = new Label("✓ AKSES DITERIMA");
        accessTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        accessTitle.setTextFill(Color.web("#2e7d32"));
        
        Label accessInfo = new Label("Anda dapat memasuki Monumen Nasional (Monas) dengan tiket ini.\n" +
                                     "Tunjukkan ID transaksi di atas saat memasuki area.\n" +
                                     "Tiket berlaku untuk " + transaction.getJumlah() + " orang pada tanggal pembelian.");
        accessInfo.setWrapText(true);
        accessInfo.setFont(Font.font("Arial", 11));
        accessInfo.setTextFill(Color.web("#1b5e20"));
        
        accessBox.getChildren().addAll(accessTitle, accessInfo);
        
        content.getChildren().addAll(receiptBox, accessBox);
        return content;
    }
    
    private VBox createReceiptSection(String title, String content) {
        VBox section = new VBox(5);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        titleLabel.setTextFill(Color.web("#666"));
        
        Label contentLabel = new Label(content);
        contentLabel.setWrapText(true);
        contentLabel.setFont(Font.font("Courier New", 11));
        contentLabel.setTextFill(Color.web("#333"));
        
        section.getChildren().addAll(titleLabel, contentLabel);
        return section;
    }
    
    private VBox createDivider() {
        VBox divider = new VBox();
        divider.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        divider.setPrefHeight(1);
        divider.setPadding(new Insets(5, 0, 5, 0));
        return divider;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setPadding(new Insets(20));
        footer.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1 0 0 0;");
        footer.setAlignment(Pos.CENTER);
        
        // Buttons
        Button printButton = new Button("🖨️  Cetak Bukti");
        printButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;");
        printButton.setOnMouseEntered(e -> printButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        printButton.setOnMouseExited(e -> printButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        printButton.setOnAction(e -> handlePrint());
        
        Button backButton = new Button("← Kembali");
        backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        backButton.setOnMouseEntered(e -> backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold;"));
        backButton.setOnMouseExited(e -> backButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;"));
        backButton.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });
        
        Button newButton = new Button("🔄 Beli Tiket Lagi");
        newButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #f57c00; -fx-text-fill: white; -fx-font-weight: bold;");
        newButton.setOnMouseEntered(e -> newButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #e65100; -fx-text-fill: white; -fx-font-weight: bold;"));
        newButton.setOnMouseExited(e -> newButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #f57c00; -fx-text-fill: white; -fx-font-weight: bold;"));
        newButton.setOnAction(e -> stage.close());
        
        Button exitButton = new Button("🚪 Keluar");
        exitButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold;");
        exitButton.setOnMouseEntered(e -> exitButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #b71c1c; -fx-text-fill: white; -fx-font-weight: bold;"));
        exitButton.setOnMouseExited(e -> exitButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold;"));
        exitButton.setOnAction(e -> System.exit(0));
        
        VBox buttonBox = new VBox(8);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(printButton, backButton, newButton, exitButton);
        
        footer.getChildren().add(buttonBox);
        return footer;
    }
    
    private String formatTimestamp(long epochMs) {
        Instant instant = Instant.ofEpochMilli(epochMs);
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm:ss")
            .withZone(ZoneId.systemDefault());
        return formatter.format(instant);
    }
    
    private void handlePrint() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Cetak Bukti");
        alert.setHeaderText(null);
        alert.setContentText("Bukti transaksi dicetak. Silakan ambil bukti dari printer.");
        alert.showAndWait();
    }
}
