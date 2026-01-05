package view;

import data.DataStore;
import model.Tiket;
import model.TiketPuncak;
import model.TiketMuseum;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class TicketSelectionView {
    private Stage stage;
    private Runnable onNext;
    private Runnable onBack;

    public static class TicketSelection {
        public Tiket ticket;
        public String category; // dewasa, mahasiswa, anak
        public double price;
        public String buyerName;
        public int quantity;
        public long purchaseDate; // tanggal pembelian (epoch milli)

        public TicketSelection(Tiket ticket, String category, double price, String buyerName) {
            this(ticket, category, price, buyerName, 1);
        }

        public TicketSelection(Tiket ticket, String category, double price, String buyerName, int quantity) {
            this(ticket, category, price, buyerName, quantity, System.currentTimeMillis());
        }

        public TicketSelection(Tiket ticket, String category, double price, String buyerName, int quantity, long purchaseDate) {
            this.ticket = ticket;
            this.category = category;
            this.price = price;
            this.buyerName = buyerName;
            this.quantity = Math.max(1, quantity);
            this.purchaseDate = purchaseDate;
        }
    }

    private TicketSelection selection;

    public TicketSelectionView(Stage stage) {
        this.stage = stage;
    }

    public void setOnNext(Runnable callback) {
        this.onNext = callback;
    }

    public void setOnBack(Runnable callback) {
        this.onBack = callback;
    }

    public TicketSelection getSelection() {
        return selection;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8f9fa;");

        // Header
        HBox header = createHeader();
        root.setTop(header);

        // Center content
        VBox content = createContent();
        root.setCenter(content);

        Scene scene = new Scene(root, 900, 700);
        stage.setScene(scene);
        stage.setTitle("Monas - Pilih Tiket & Kategori");
        stage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #1a472a;");

        Label titleLabel = new Label("🏛️  MONUMEN NASIONAL - Pilih Tiket");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        header.getChildren().add(titleLabel);
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);

        Label stepLabel = new Label("Langkah 1: Pilih Tiket & Kategori Pengunjung");
        stepLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        // Ticket cards
        HBox ticketCardsBox = new HBox(30);
        ticketCardsBox.setAlignment(Pos.CENTER);
        ticketCardsBox.setPadding(new Insets(20));

        for (Tiket ticket : DataStore.getInstance().getTickets()) {
            VBox ticketCard = createTicketCard(ticket);
            ticketCardsBox.getChildren().add(ticketCard);
        }

        content.getChildren().addAll(stepLabel, ticketCardsBox);
        return content;
    }

    private VBox createTicketCard(Tiket ticket) {
        VBox card = new VBox(20);
        card.setPadding(new Insets(25));
        card.setPrefWidth(350);
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 2; " +
                "-fx-border-radius: 10; -fx-background-radius: 10;");

        Label titleLabel = new Label(ticket.getNamaTiket());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #c0392b;");

        // Category buttons
        VBox categoryBox = new VBox(12);
        categoryBox.setStyle("-fx-border-color: #ecf0f1; -fx-border-width: 1; -fx-border-radius: 8; " +
                "-fx-padding: 15; -fx-background-color: #f9f9f9; -fx-background-radius: 8;");

        if (ticket instanceof TiketPuncak) {
            TiketPuncak tp = (TiketPuncak) ticket;
            addCategoryButton(categoryBox, ticket, "Dewasa", tp.getHargaDewasa());
            addCategoryButton(categoryBox, ticket, "Mahasiswa", tp.getHargaMahasiswa());
            addCategoryButton(categoryBox, ticket, "Anak", tp.getHargaAnak());
        } else if (ticket instanceof TiketMuseum) {
            TiketMuseum tm = (TiketMuseum) ticket;
            addCategoryButton(categoryBox, ticket, "Dewasa", tm.getHargaDewasa());
            addCategoryButton(categoryBox, ticket, "Mahasiswa", tm.getHargaMahasiswa());
            addCategoryButton(categoryBox, ticket, "Anak", tm.getHargaAnak());
        }

        card.getChildren().addAll(titleLabel, categoryBox);
        return card;
    }

    private void addCategoryButton(VBox container, Tiket ticket, String category, double price) {
        Button btn = new Button(category + " - Rp " + String.format("%,d", (int) price));
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(45);
        btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 14px; -fx-background-radius: 6;");

        btn.setOnAction(e -> {
            // Simple selection: jumlah akan ditanya di verification screen
            selection = new TicketSelection(ticket, category, price, "Umum");
            if (onNext != null) onNext.run();
        });

        container.getChildren().add(btn);
    }
}
