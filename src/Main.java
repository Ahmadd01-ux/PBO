import javafx.application.Application;
import javafx.stage.Stage;
import view.*;
import data.DataStore;
import model.JakCard;

/**
 * Main launcher for Monas Ticket Purchase System
 * Flow: Ticket Selection → Card Check → (Optional) Buy Card → (Optional) Top-up → Payment → Receipt
 */
public class Main extends Application {
    private Stage primaryStage;
    private TicketSelectionView ticketSelectionView;
    private JakCardCheckView cardCheckView;
    private JakCardPurchaseView cardPurchaseView;
    private TopUpView topUpView;
    private PaymentView paymentView;
    private ReceiptView receiptView;

    private TicketSelectionView.TicketSelection ticketSelection;
    private JakCard currentCard;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        DataStore.getInstance();
        showTicketSelection();
    }

    // ===== Step 1: Ticket Selection =====
    private void showTicketSelection() {
        ticketSelectionView = new TicketSelectionView(primaryStage);
        ticketSelectionView.setOnNext(this::onTicketSelected);
        ticketSelectionView.setOnBack(() -> {
            // No back from main menu - stay on ticket selection
        });
        ticketSelectionView.show();
    }

    private void onTicketSelected() {
        ticketSelection = ticketSelectionView.getSelection();
        if (ticketSelection != null) {
            showCardCheck();
        }
    }

    // ===== Step 2: Card Check or Buy =====
    private void showCardCheck() {
        cardCheckView = new JakCardCheckView(primaryStage);
        cardCheckView.setOnCardFound(this::onCardFound);
        cardCheckView.setOnCardNotFound(this::onBuyNewCard);
        cardCheckView.setOnBuyNewCard(this::showCardPurchase);
        cardCheckView.setOnBack(this::showTicketSelection);
        cardCheckView.show();
    }

    private void onCardFound() {
        currentCard = cardCheckView.getCard();
        if (currentCard != null) {
            // Collect buyer name, quantity, and purchase date from card verification screen
            if (ticketSelection != null) {
                String buyerName = cardCheckView.getBuyerName();
                if (buyerName != null && !buyerName.isEmpty()) {
                    ticketSelection.buyerName = buyerName;
                }
                int quantity = cardCheckView.getQuantity();
                long purchaseDate = cardCheckView.getPurchaseDate();
                ticketSelection.quantity = quantity;
                ticketSelection.purchaseDate = purchaseDate;
                // Update tiket's jumlah dan tanggalBeli
                ticketSelection.ticket.setJumlah(quantity);
                ticketSelection.ticket.setTanggalBeli(purchaseDate);
            }
            checkBalanceAndProceed();
        }
    }

    private void showCardPurchase() {
        cardPurchaseView = new JakCardPurchaseView(primaryStage);
        cardPurchaseView.setOnPurchaseComplete(() -> {
            currentCard = cardPurchaseView.getNewCard();
            showPayment();
        });
        cardPurchaseView.setOnBack(this::showTicketSelection);  // Go to home screen on cancel
        cardPurchaseView.show();
    }

    private void onBuyNewCard() {
        showCardPurchase();
    }

    // ===== Step 3: Check Balance or Top-up =====
    private void checkBalanceAndProceed() {
        double totalAmount = ticketSelection.price * ticketSelection.quantity;
        if (currentCard.getBalance() >= totalAmount) {
            showPayment();
        } else {
            showTopUp();
        }
    }

    private void showTopUp() {
        topUpView = new TopUpView(primaryStage, currentCard);
        topUpView.setOnComplete(() -> {
            DataStore.getInstance().saveAllData();
            showPayment();
        });
        topUpView.setOnBack(this::showCardCheck);
        topUpView.show();
    }

    // ===== Step 4: Payment =====
    private void showPayment() {
        paymentView = new PaymentView(primaryStage, currentCard, ticketSelection);
        paymentView.setOnSuccess(this::onPaymentSuccess);
        paymentView.setOnBack(this::showTicketSelection);  // Go to home screen on cancel
        paymentView.show();
    }

    private void onPaymentSuccess() {
        var transactions = DataStore.getInstance().getTransactions();
        if (!transactions.isEmpty()) {
            var latestTransaction = transactions.get(transactions.size() - 1);
            showReceipt(latestTransaction);
        }
    }

    // ===== Step 5: Receipt =====
    private void showReceipt(model.Transaksi transaction) {
        receiptView = new ReceiptView(primaryStage, currentCard, transaction, ticketSelection);
        receiptView.setOnBack(this::showTicketSelection);
        receiptView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
