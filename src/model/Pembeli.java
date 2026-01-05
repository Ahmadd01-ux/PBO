package model;

import java.io.Serializable;

public class Pembeli implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaPembeli;
    private long tanggalBeli; // epoch ms

    public Pembeli() {}

    public Pembeli(String namaPembeli, long tanggalBeli) {
        this.namaPembeli = namaPembeli;
        this.tanggalBeli = tanggalBeli;
    }

    public String getNamaPembeli() { return namaPembeli; }
    public long getTanggalBeli() { return tanggalBeli; }
}
