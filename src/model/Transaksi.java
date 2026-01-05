package model;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String cardNumber;
    private String tiketJenis; // puncak/museum
    private String kategoriPengunjung; // dewasa/mahasiswa/anak
    private double amount; // unit price
    private int jumlah; // quantity from Tiket
    private long timestamp;
    private String namaPembeli;
    private long tanggalBeli; // from Tiket

    public Transaksi() {}

    public Transaksi(String cardNumber, String tiketJenis, String kategoriPengunjung, double amount) {
        this(cardNumber, tiketJenis, kategoriPengunjung, amount, "Umum", 1);
    }

    public Transaksi(String cardNumber, String tiketJenis, String kategoriPengunjung, double amount, String namaPembeli) {
        this(cardNumber, tiketJenis, kategoriPengunjung, amount, namaPembeli, 1);
    }

    public Transaksi(String cardNumber, String tiketJenis, String kategoriPengunjung, double amount, String namaPembeli, int jumlah) {
        this.id = UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.cardNumber = cardNumber;
        this.tiketJenis = tiketJenis;
        this.kategoriPengunjung = kategoriPengunjung;
        this.amount = amount;
        this.jumlah = Math.max(1, jumlah);
        this.timestamp = Instant.now().toEpochMilli();
        this.namaPembeli = namaPembeli;
        this.tanggalBeli = this.timestamp;
    }

    // Constructor that accepts a Tiket directly to capture tanggal_beli from it
    public Transaksi(String cardNumber, Tiket tiket, String kategoriPengunjung, String namaPembeli) {
        this.id = UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.cardNumber = cardNumber;
        this.tiketJenis = tiket.getNamaTiket();
        this.kategoriPengunjung = kategoriPengunjung;
        this.amount = tiket.hitungHarga(kategoriPengunjung);
        this.jumlah = tiket.getJumlah();
        this.timestamp = Instant.now().toEpochMilli();
        this.namaPembeli = namaPembeli;
        this.tanggalBeli = tiket.getTanggalBeli(); // Capture tanggal_beli from Tiket
    }

    public String getId() { return id; }
    public String getCardNumber() { return cardNumber; }
    public String getTiketJenis() { return tiketJenis; }
    public String getKategoriPengunjung() { return kategoriPengunjung; }
    public double getAmount() { return amount; }
    public int getJumlah() { return jumlah; }
    public long getTimestamp() { return timestamp; }
    public String getNamaPembeli() { return namaPembeli; }
    public long getTanggalBeli() { return tanggalBeli; }

    // Hitung total (unit price * jumlah)
    public double hitungTotal() {
        return amount * jumlah;
    }

    // Proses pembayaran terhadap sebuah JakCard; jika berhasil akan update timestamp/tanggalBeli
    public boolean prosesPembayaran(JakCard card) {
        double total = hitungTotal();
        if (card != null && card.deduct(total)) {
            this.timestamp = Instant.now().toEpochMilli();
            this.tanggalBeli = this.timestamp;
            return true;
        }
        return false;
    }

    // Setters used when restoring from JSON
    public void setTanggalBeli(long tanggalBeli) { this.tanggalBeli = tanggalBeli; }
    public void setId(String id) { this.id = id; }
}
