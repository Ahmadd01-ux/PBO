package model;

import java.io.Serializable;
import java.time.Instant;

public abstract class Tiket implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String namaTiket;
    protected String kategori; // e.g., puncak / museum
    protected int jumlah = 1;
    protected long tanggalBeli = Instant.now().toEpochMilli();

    public Tiket() {}

    public Tiket(String namaTiket, String kategori) {
        this.namaTiket = namaTiket;
        this.kategori = kategori;
        this.jumlah = 1;
        this.tanggalBeli = Instant.now().toEpochMilli();
    }

    public Tiket(String namaTiket, String kategori, int jumlah) {
        this.namaTiket = namaTiket;
        this.kategori = kategori;
        this.jumlah = Math.max(1, jumlah);
        this.tanggalBeli = Instant.now().toEpochMilli();
    }

    public String getNamaTiket() {
        return namaTiket;
    }

    public String getKategori() {
        return kategori;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = Math.max(1, jumlah);
    }

    public long getTanggalBeli() {
        return tanggalBeli;
    }

    public void setTanggalBeli(long tanggalBeli) {
        this.tanggalBeli = tanggalBeli;
    }

    public abstract double hitungHarga(String jenis);
}
