package JDBC;

public class LaguSetlist extends ItemKonser {
    private String artis;
    private String catatan;

    public LaguSetlist(int id, String judulLagu, String artis, String catatan) {
        super(id, judulLagu);
        this.artis = artis;
        this.catatan = catatan;
    }

    public String getArtis() {
        return artis;
    }

    public String getCatatan() {
        return catatan;
    }

    @Override
    public void tampilInfo() {
        System.out.printf("[%d] %s - %s | Catatan: %s%n",
                getId(), getNama(), artis, catatan);
    }
}
