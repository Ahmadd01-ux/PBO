package model;

public class TiketMuseum extends Tiket {
    private double hargaDewasa;
    private double hargaMahasiswa;
    private double hargaAnak;

    public TiketMuseum() {}

    public TiketMuseum(String namaTiket, double hargaDewasa, double hargaMahasiswa, double hargaAnak) {
        super(namaTiket, "museum");
        this.hargaDewasa = hargaDewasa;
        this.hargaMahasiswa = hargaMahasiswa;
        this.hargaAnak = hargaAnak;
    }

    public TiketMuseum(String namaTiket, double hargaDewasa, double hargaMahasiswa, double hargaAnak, int jumlah) {
        super(namaTiket, "museum", jumlah);
        this.hargaDewasa = hargaDewasa;
        this.hargaMahasiswa = hargaMahasiswa;
        this.hargaAnak = hargaAnak;
    }

    public double getHargaDewasa() { return hargaDewasa; }
    public double getHargaMahasiswa() { return hargaMahasiswa; }
    public double getHargaAnak() { return hargaAnak; }

    // Alias methods to match UML naming
    public double hargaDewasa() { return hargaDewasa; }
    public double hargaMahasiswa() { return hargaMahasiswa; }
    public double hargaAnak() { return hargaAnak; }

    @Override
    public double hitungHarga(String jenis) {
        switch (jenis.toLowerCase()) {
            case "dewasa": return hargaDewasa;
            case "mahasiswa": return hargaMahasiswa;
            case "anak": return hargaAnak;
            default: return 0;
        }
    }
}
