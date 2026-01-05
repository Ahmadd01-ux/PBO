package data;

import model.JakCard;
import model.Tiket;
import model.TiketPuncak;
import model.TiketMuseum;
import model.Transaksi;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DataStore {
    private static DataStore instance;
    private List<JakCard> cards;
    private List<Tiket> tickets;
    private List<Transaksi> transactions;

    private static final String DATA_DIR = "data";
    private static final String CARDS_FILE = DATA_DIR + "/cards.json";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.json";

    private DataStore() {
        cards = new ArrayList<>();
        tickets = new ArrayList<>();
        transactions = new ArrayList<>();

        // Create data directory if not exists
        new File(DATA_DIR).mkdirs();

        // Try to load existing data, otherwise seed
        if (!loadAllData()) {
            seedData();
            saveAllData();
        }
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // ==================== Data Persistence (JSON) ====================

    private boolean loadAllData() {
        try {
            File cardsFile = new File(CARDS_FILE);
            File transactionsFile = new File(TRANSACTIONS_FILE);

            // Load cards if exists
            if (cardsFile.exists()) {
                cards = JsonHelper.readCards(CARDS_FILE);
            } else {
                return false; // No saved data, need to seed
            }

            // Load transactions if exists
            if (transactionsFile.exists()) {
                transactions = JsonHelper.readTransactions(TRANSACTIONS_FILE);
            }

            // ✅ IMPORTANT: Always seed tickets (not persisted in JSON)
            if (tickets.isEmpty()) {
                // Tiket Puncak: Dewasa 24k, Mahasiswa 13k, Anak 6k
                tickets.add(new TiketPuncak("Tiket Puncak", 24000, 13000, 6000));
                // Tiket Museum: Dewasa 8k, Mahasiswa 5k, Anak 3k
                tickets.add(new TiketMuseum("Tiket Museum", 8000, 5000, 3000));
            }

            System.out.println("Data loaded from JSON files successfully!");
            return true;
        } catch (Exception e) {
            System.out.println("Could not load data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void saveAllData() {
        try {
            // Save cards
            JsonHelper.writeCards(cards, CARDS_FILE);

            // Save transactions
            JsonHelper.writeTransactions(transactions, TRANSACTIONS_FILE);

            System.out.println("Data saved to JSON files!");
        } catch (Exception e) {
            System.err.println("Error saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== Seed Data ====================

    private void seedData() {
        // Seed a sample JakCard for Monas
        cards.add(new JakCard("JC-0001", 70000)); // Increased to 70k for better testing

        // ✅ Seed tickets (these are NOT persisted to JSON)
        // Tiket Puncak: Dewasa 24k, Mahasiswa 13k, Anak 6k
        tickets.add(new TiketPuncak("Tiket Puncak", 24000, 13000, 6000));
        // Tiket Museum: Dewasa 8k, Mahasiswa 5k, Anak 3k
        tickets.add(new TiketMuseum("Tiket Museum", 8000, 5000, 3000));

        System.out.println("Initial data seeded!");
    }


    // ==================== JakCard Methods ====================

    public List<JakCard> getCards() {
        return new ArrayList<>(cards);
    }

    public JakCard findCardByNumber(String number) {
        return cards.stream().filter(c -> c.getCardNumber().equals(number)).findFirst().orElse(null);
    }

    public void addCard(JakCard card) {
        if (findCardByNumber(card.getCardNumber()) == null) {
            cards.add(card);
            saveAllData();
        }
    }

    public void updateCard(JakCard card) {
        JakCard existing = findCardByNumber(card.getCardNumber());
        if (existing != null) {
            existing.setBalance(card.getBalance());
            saveAllData();
        }
    }

    // ==================== Tiket Methods ====================

    public List<Tiket> getTickets() {
        return new ArrayList<>(tickets);
    }

    // ==================== Transaksi Methods ====================

    public List<Transaksi> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void addTransaction(Transaksi t) {
        transactions.add(t);
        saveAllData();
    }

    // ==================== Card Operations ====================

    public void topUpCard(String cardNumber, double amount) {
        JakCard c = findCardByNumber(cardNumber);
        if (c != null) {
            c.topUp(amount);
            updateCard(c);
        }
    }

    public boolean chargeCard(String cardNumber, double amount) {
        JakCard c = findCardByNumber(cardNumber);
        if (c != null && c.deduct(amount)) {
            updateCard(c);
            return true;
        }
        return false;
    }
}
