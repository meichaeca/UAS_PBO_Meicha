package JDBC;

public class Konser extends ItemKonser {
    private String artis;
    private String tanggal;
    private String lokasi;
    private double hargaTiket;
    private String statusTiket;

    public Konser(int id, String namaKonser, String artis, String tanggal, String lokasi, double hargaTiket, String statusTiket) {
        super(id, namaKonser);
        this.artis = artis;
        this.tanggal = tanggal;
        this.lokasi = lokasi;
        this.hargaTiket = hargaTiket;
        this.statusTiket = statusTiket;
    }

    public String getArtis() {
        return artis;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getLokasi() {
        return lokasi;
    }

    public double getHargaTiket() {
        return hargaTiket;
    }

    public String getStatusTiket() {
        return statusTiket;
    }

    @Override
    public void tampilInfo() {
        System.out.printf("[%d] %s - %s | %s | %s | Rp%,.0f | Status: %s%n",
                getId(), getNama(), artis, tanggal, lokasi, hargaTiket, statusTiket);
    } 
}
