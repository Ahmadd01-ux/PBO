package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.JakCard;
import data.DataStore;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * View untuk cek/input JakCard
 * User bisa memilih untuk menggunakan existing card atau beli kartu baru
 */
public class JakCardCheckView {
    private Stage stage;
    private JakCard foundCard;
    private Runnable onCardFound;
    private Runnable onCardNotFound;
    private Runnable onBuyNewCard;
    private Runnable onBack;
    
    private TextField nameField;
    private Spinner<Integer> quantitySpinner;
    private DatePicker datePicker;

    public JakCardCheckView(Stage stage) {
        this.stage = stage;
    }
    
    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Header
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #1a472a; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);
        Label title = new Label("Verifikasi JakCard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        header.getChildren().add(title);
        root.setTop(header);
        
        // Content - two options
        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #f5f5f5;");
        
        // Combined form: Nama, Jumlah, Tanggal
        VBox detailsForm = new VBox(12);
        detailsForm.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        detailsForm.setPrefWidth(500);
        
        Label nameLabel = new Label("Nama Pengunjung (opsional)");
        nameLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        nameField = new TextField();
        nameField.setPromptText("Nama Pengunjung (kosong = Umum)");
        nameField.setMaxWidth(500);
        nameField.setPrefHeight(35);

        Label jumlahLabel = new Label("Jumlah Tiket");
        jumlahLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        SpinnerValueFactory<Integer> quantityFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1);
        quantitySpinner = new Spinner<>(quantityFactory);
        quantitySpinner.setPrefWidth(200);
        quantitySpinner.setPrefHeight(35);

        Label tanggalLabel = new Label("Tanggal Pembelian");
        tanggalLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(300);
        datePicker.setPrefHeight(35);

        detailsForm.getChildren().addAll(
            nameLabel, nameField,
            jumlahLabel, quantitySpinner,
            tanggalLabel, datePicker
        );

        Label instruction = new Label("Pilih opsi Anda:");
        instruction.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        instruction.setPadding(new Insets(10, 0, 5, 0));
        
        // Option 1: Use existing card
        VBox option1 = createOptionBox(
            "Saya sudah punya JakCard atau saya sudah punya Kartu Bank DKI",
            "Masukkan nomor JakCard (JC-xxxx) atau Kartu Bank DKI (DKI-xxxx) untuk verifikasi",
            "JC-0001 / DKI-0001",
            true
        );
        
        // Divider
        Label divider = new Label("ATAU");
        divider.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        divider.setTextFill(Color.web("#666"));
        divider.setPadding(new Insets(10, 0, 10, 0));
        
        // Option 2: Buy new card
        VBox option2Box = new VBox(10);
        option2Box.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        option2Box.setPrefWidth(500);
        
        Label opt2Title = new Label("Beli JakCard Baru");
        opt2Title.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        opt2Title.setTextFill(Color.web("#1a472a"));
        
        Label opt2Desc = new Label("Anda belum punya JakCard? Beli sekarang dengan harga Rp 30.000 (termasuk saldo awal Rp 20.000)");
        opt2Desc.setWrapText(true);
        opt2Desc.setFont(Font.font("Arial", 11));
        
        Button buyButton = new Button("➕ Beli JakCard Sekarang");
        buyButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #f57c00; -fx-text-fill: white; -fx-font-weight: bold;");
        buyButton.setOnMouseEntered(e -> buyButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #e65100; -fx-text-fill: white; -fx-font-weight: bold;"));
        buyButton.setOnMouseExited(e -> buyButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #f57c00; -fx-text-fill: white; -fx-font-weight: bold;"));
        buyButton.setOnAction(e -> {
            if (onBuyNewCard != null) {
                onBuyNewCard.run();
            }
        });
        
        option2Box.getChildren().addAll(opt2Title, opt2Desc, buyButton);
        
        content.getChildren().addAll(detailsForm, instruction, option1, divider, option2Box);
        root.setCenter(content);
        
        Scene scene = new Scene(root, 700, 650);
        stage.setScene(scene);
        stage.setTitle("Verifikasi JakCard - Monas Ticket");
        stage.show();
    }
    
    private VBox createOptionBox(String title, String description, String placeholder, boolean isInput) {
        VBox box = new VBox(10);
        box.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 20; -fx-background-color: white;");
        box.setPrefWidth(500);
        
        Label boxTitle = new Label(title);
        boxTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        boxTitle.setTextFill(Color.web("#1a472a"));
        
        Label boxDesc = new Label(description);
        boxDesc.setWrapText(true);
        boxDesc.setFont(Font.font("Arial", 11));
        boxDesc.setTextFill(Color.web("#666"));
        
        VBox inputSection = new VBox(10);
        
        TextField cardInput = new TextField();
        cardInput.setPromptText(placeholder);
        cardInput.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        cardInput.setPrefWidth(300);
        cardInput.setPrefHeight(35);
        
        Button checkButton = new Button("✓ Cek JakCard");
        checkButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;");
        checkButton.setOnMouseEntered(e -> checkButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #0d2918; -fx-text-fill: white; -fx-font-weight: bold;"));
        checkButton.setOnMouseExited(e -> checkButton.setStyle("-fx-font-size: 12; -fx-padding: 10 30; -fx-background-color: #1a472a; -fx-text-fill: white; -fx-font-weight: bold;"));
        checkButton.setOnAction(e -> {
            String cardNumber = cardInput.getText().trim();
            if (!cardNumber.isEmpty()) {
                verifyCard(cardNumber);
            }
        });
        
        inputSection.getChildren().addAll(cardInput, checkButton);
        inputSection.setAlignment(Pos.CENTER_LEFT);
        
        box.getChildren().addAll(boxTitle, boxDesc, inputSection);
        return box;
    }
    
    private void verifyCard(String cardNumber) {
        JakCard card = DataStore.getInstance().findCardByNumber(cardNumber);
        
        if (card != null) {
            foundCard = card;
            if (onCardFound != null) {
                onCardFound.run();
            }
        } else {
            if (onCardNotFound != null) {
                onCardNotFound.run();
            }
        }
    }
    
    public void setOnCardFound(Runnable callback) {
        this.onCardFound = callback;
    }
    
    public void setOnCardNotFound(Runnable callback) {
        this.onCardNotFound = callback;
    }
    
    public void setOnBuyNewCard(Runnable callback) {
        this.onBuyNewCard = callback;
    }

    public void setOnBack(Runnable callback) {
        this.onBack = callback;
    }
    
    public JakCard getCard() {
        return foundCard;
    }

    public String getBuyerName() {
        if (nameField == null) return null;
        String v = nameField.getText();
        if (v == null) return null;
        v = v.trim();
        return v.isEmpty() ? null : v;
    }

    public int getQuantity() {
        return quantitySpinner != null ? quantitySpinner.getValue() : 1;
    }

    public long getPurchaseDate() {
        if (datePicker == null) return System.currentTimeMillis();
        LocalDate selected = datePicker.getValue();
        if (selected == null) selected = LocalDate.now();
        return selected.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
