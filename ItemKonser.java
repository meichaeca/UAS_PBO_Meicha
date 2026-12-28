package JDBC;

public abstract class ItemKonser {
    private int id;
    private String nama;

    public ItemKonser(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    // Method abstract yang wajib di-override oleh class turunan
    public abstract void tampilInfo();
}
