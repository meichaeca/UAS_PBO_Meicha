package JDBC;

public class BarangBawaan extends ItemKonser {
    private String kategori;
    private String status;

    public BarangBawaan(int id, String namaBarang, String kategori, String status) {
        super(id, namaBarang);
        this.kategori = kategori;
        this.status = status;
    }

    public String getKategori() {
        return kategori;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public void tampilInfo() {
        System.out.printf("[%d] %s | Kategori: %s | Status: %s%n",
                getId(), getNama(), kategori, status);
    }  
}
