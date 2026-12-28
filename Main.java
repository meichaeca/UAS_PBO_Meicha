package JDBC;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    private static final String URL = "jdbc:mysql://localhost:3306/db_konser";
    private static final String USER = "root";
    private static final String PASS = "meichacauy@";

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Connection conn = connect();
        if (conn == null) {
            System.out.println("Pastikan MySQL sudah menyala dan driver JDBC sudah terpasang.");
            return;
        }
        System.out.println("Koneksi ke database db_konser BERHASIL!\n");

        Scanner input = new Scanner(System.in);
        int pilihan;

        do {
            System.out.println("=== CONCERT WAR & SETLIST SURVIVAL KIT ===");
            System.out.println("1. Kelola Jadwal & Budget Konser");
            System.out.println("2. Checklist Barang Bawaan");
            System.out.println("3. Daftar Lagu (Setlist)");
            System.out.println("4. Ringkasan Survival Kit");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            while (!input.hasNextInt()) {
                System.out.print("Input harus angka! Pilih menu: ");
                input.next();
            }
            pilihan = input.nextInt();
            input.nextLine();

            switch (pilihan) {
                case 1 -> menuKonser(conn, input);
                case 2 -> menuBarang(conn, input);
                case 3 -> menuSetlist(conn, input);
                case 4 -> tampilRingkasan(conn);
                case 0 -> System.out.println("Sampai jumpa! Semangat war tiketnya!");
                default -> System.out.println("Pilihan tidak valid.\n");
            }
        } while (pilihan != 0);

        input.close();
    }

    // ================= MENU 1: CRUD KONSER =================
    public static void menuKonser(Connection conn, Scanner input) {
        int pilih;
        do {
            System.out.println("\n--- KELOLA JADWAL & BUDGET KONSER ---");
            System.out.println("1. Tambah Konser (Create)");
            System.out.println("2. Lihat Daftar Konser & Total Budget (Read)");
            System.out.println("3. Ubah Status Tiket (Update)");
            System.out.println("4. Hapus Konser (Delete)");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih: ");

            while (!input.hasNextInt()) {
                System.out.print("Input harus angka! Pilih: ");
                input.next();
            }
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1 -> tambahKonser(conn, input);
                case 2 -> lihatKonser(conn);
                case 3 -> updateStatusKonser(conn, input);
                case 4 -> hapusKonser(conn, input);
                case 0 -> System.out.println();
                default -> System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 0);
    }

    public static void tambahKonser(Connection conn, Scanner input) {
        System.out.print("Nama Konser : ");
        String nama = input.nextLine();
        System.out.print("Artis       : ");
        String artis = input.nextLine();
        System.out.print("Tanggal (YYYY-MM-DD, contoh 2026-12-30): ");
        String tanggal = input.nextLine();
        System.out.print("Lokasi      : ");
        String lokasi = input.nextLine();
        System.out.print("Harga Tiket : ");
        double harga = input.nextDouble();
        input.nextLine();
        System.out.print("Status (Rencana / War / Lunas / Batal): ");
        String status = input.nextLine();

        String sql = "INSERT INTO konser (nama_konser, artis, tanggal, lokasi, harga_tiket, status_tiket) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, artis);
            ps.setString(3, tanggal);
            ps.setString(4, lokasi);
            ps.setDouble(5, harga);
            ps.setString(6, status);
            ps.executeUpdate();
            System.out.println(">> Konser berhasil ditambahkan!");
        } catch (SQLException e) {
            System.out.println("Gagal menambah konser: " + e.getMessage());
        }
    }

    public static void lihatKonser(Connection conn) {
        String sql = "SELECT * FROM konser ORDER BY tanggal ASC";
        double totalBudget = 0;
        int jumlah = 0;

        System.out.println("\n=== DAFTAR KONSER ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Konser k = new Konser(
                        rs.getInt("id"),
                        rs.getString("nama_konser"),
                        rs.getString("artis"),
                        rs.getString("tanggal"),
                        rs.getString("lokasi"),
                        rs.getDouble("harga_tiket"),
                        rs.getString("status_tiket")
                );
                k.tampilInfo();
                if (!k.getStatusTiket().equalsIgnoreCase("Batal")) {
                    totalBudget += k.getHargaTiket();
                }
                jumlah++;
            }

            if (jumlah == 0) {
                System.out.println("(Belum ada data konser)");
            } else {
                System.out.printf("Total Konser: %d | Total Budget (selain Batal): Rp%,.0f%n", jumlah, totalBudget);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data: " + e.getMessage());
        }
    }

    public static void updateStatusKonser(Connection conn, Scanner input) {
        lihatKonser(conn);
        System.out.print("\nMasukkan ID konser yang mau diubah statusnya: ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Status baru (Rencana / War / Lunas / Batal): ");
        String statusBaru = input.nextLine();

        String sql = "UPDATE konser SET status_tiket = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(">> Status konser berhasil diperbarui!");
            } else {
                System.out.println(">> ID konser tidak ditemukan.");
            }
        } catch (SQLException e) {
            System.out.println("Gagal update status: " + e.getMessage());
        }
    }

    public static void hapusKonser(Connection conn, Scanner input) {
        lihatKonser(conn);
        System.out.print("\nMasukkan ID konser yang mau dihapus: ");
        int id = input.nextInt();
        input.nextLine();

        String sql = "DELETE FROM konser WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(">> Konser berhasil dihapus!");
            } else {
                System.out.println(">> ID konser tidak ditemukan.");
            }
        } catch (SQLException e) {
            System.out.println("Gagal menghapus konser: " + e.getMessage());
        }
    }

    // ================= MENU 2: CRUD BARANG BAWAAN =================
    public static void menuBarang(Connection conn, Scanner input) {
        int pilih;
        do {
            System.out.println("\n--- CHECKLIST BARANG BAWAAN ---");
            System.out.println("1. Tambah Barang (Create)");
            System.out.println("2. Lihat Checklist Barang (Read)");
            System.out.println("3. Ubah Status Barang (Update)");
            System.out.println("4. Hapus Barang (Delete)");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih: ");

            while (!input.hasNextInt()) {
                System.out.print("Input harus angka! Pilih: ");
                input.next();
            }
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1 -> tambahBarang(conn, input);
                case 2 -> lihatBarang(conn);
                case 3 -> updateStatusBarang(conn, input);
                case 4 -> hapusBarang(conn, input);
                case 0 -> System.out.println();
                default -> System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 0);
    }

    public static void tambahBarang(Connection conn, Scanner input) {
        System.out.print("Nama Barang : ");
        String nama = input.nextLine();
        System.out.print("Kategori (Wajib / Elektronik / Outfit / Lainnya): ");
        String kategori = input.nextLine();
        System.out.print("Status (Belum / Siap): ");
        String status = input.nextLine();

        String sql = "INSERT INTO barang_bawaan (nama_barang, kategori, status) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setString(3, status);
            ps.executeUpdate();
            System.out.println(">> Barang berhasil ditambahkan!");
        } catch (SQLException e) {
            System.out.println("Gagal menambah barang: " + e.getMessage());
        }
    }

    public static void lihatBarang(Connection conn) {
        String sql = "SELECT * FROM barang_bawaan ORDER BY id ASC";
        int jumlah = 0;

        System.out.println("\n=== CHECKLIST BARANG BAWAAN ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                BarangBawaan b = new BarangBawaan(
                        rs.getInt("id"),
                        rs.getString("nama_barang"),
                        rs.getString("kategori"),
                        rs.getString("status")
                );
                b.tampilInfo();
                jumlah++;
            }
            if (jumlah == 0) {
                System.out.println("(Belum ada data barang)");
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan barang: " + e.getMessage());
        }
    }

    public static void updateStatusBarang(Connection conn, Scanner input) {
        lihatBarang(conn);
        System.out.print("\nMasukkan ID barang yang mau diubah statusnya: ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Status baru (Belum / Siap): ");
        String statusBaru = input.nextLine();

        String sql = "UPDATE barang_bawaan SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? ">> Status barang diperbarui!" : ">> ID barang tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal update status barang: " + e.getMessage());
        }
    }

    public static void hapusBarang(Connection conn, Scanner input) {
        lihatBarang(conn);
        System.out.print("\nMasukkan ID barang yang mau dihapus: ");
        int id = input.nextInt();
        input.nextLine();

        String sql = "DELETE FROM barang_bawaan WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? ">> Barang berhasil dihapus!" : ">> ID barang tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal menghapus barang: " + e.getMessage());
        }
    }

    // ================= MENU 3: CRUD SETLIST LAGU =================
    public static void menuSetlist(Connection conn, Scanner input) {
        int pilih;
        do {
            System.out.println("\n--- DAFTAR LAGU (SETLIST) ---");
            System.out.println("1. Tambah Lagu (Create)");
            System.out.println("2. Lihat Daftar Lagu (Read)");
            System.out.println("3. Ubah Catatan Lagu (Update)");
            System.out.println("4. Hapus Lagu (Delete)");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih: ");

            while (!input.hasNextInt()) {
                System.out.print("Input harus angka! Pilih: ");
                input.next();
            }
            pilih = input.nextInt();
            input.nextLine();

            switch (pilih) {
                case 1 -> tambahLagu(conn, input);
                case 2 -> lihatLagu(conn);
                case 3 -> updateCatatanLagu(conn, input);
                case 4 -> hapusLagu(conn, input);
                case 0 -> System.out.println();
                default -> System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 0);
    }

    public static void tambahLagu(Connection conn, Scanner input) {
        System.out.print("Judul Lagu : ");
        String judul = input.nextLine();
        System.out.print("Artis      : ");
        String artis = input.nextLine();
        System.out.print("Catatan (contoh: Opening / Fanchant / Encore): ");
        String catatan = input.nextLine();

        String sql = "INSERT INTO lagu_setlist (judul_lagu, artis, catatan) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, judul);
            ps.setString(2, artis);
            ps.setString(3, catatan);
            ps.executeUpdate();
            System.out.println(">> Lagu berhasil ditambahkan!");
        } catch (SQLException e) {
            System.out.println("Gagal menambah lagu: " + e.getMessage());
        }
    }

    public static void lihatLagu(Connection conn) {
        String sql = "SELECT * FROM lagu_setlist ORDER BY id ASC";
        int jumlah = 0;

        System.out.println("\n=== DAFTAR LAGU (SETLIST) ===");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                LaguSetlist l = new LaguSetlist(
                        rs.getInt("id"),
                        rs.getString("judul_lagu"),
                        rs.getString("artis"),
                        rs.getString("catatan")
                );
                l.tampilInfo();
                jumlah++;
            }
            if (jumlah == 0) {
                System.out.println("(Belum ada data lagu)");
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan lagu: " + e.getMessage());
        }
    }

    public static void updateCatatanLagu(Connection conn, Scanner input) {
        lihatLagu(conn);
        System.out.print("\nMasukkan ID lagu yang mau diubah catatannya: ");
        int id = input.nextInt();
        input.nextLine();
        System.out.print("Catatan baru: ");
        String catatanBaru = input.nextLine();

        String sql = "UPDATE lagu_setlist SET catatan = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, catatanBaru);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? ">> Catatan lagu diperbarui!" : ">> ID lagu tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal update catatan: " + e.getMessage());
        }
    }

    public static void hapusLagu(Connection conn, Scanner input) {
        lihatLagu(conn);
        System.out.print("\nMasukkan ID lagu yang mau dihapus: ");
        int id = input.nextInt();
        input.nextLine();

        String sql = "DELETE FROM lagu_setlist WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? ">> Lagu berhasil dihapus!" : ">> ID lagu tidak ditemukan.");
        } catch (SQLException e) {
            System.out.println("Gagal menghapus lagu: " + e.getMessage());
        }
    }

    // ================= MENU 4: RINGKASAN SURVIVAL KIT =================
    public static void tampilRingkasan(Connection conn) {
        System.out.println("\n=== RINGKASAN SURVIVAL KIT ===");
        try (Statement stmt = conn.createStatement()) {
            ResultSet rsKonser = stmt.executeQuery(
                    "SELECT COUNT(*) AS jml, COALESCE(SUM(harga_tiket), 0) AS total FROM konser WHERE status_tiket != 'Batal'");
            if (rsKonser.next()) {
                System.out.printf("Total Konser Aktif   : %d konser%n", rsKonser.getInt("jml"));
                System.out.printf("Total Budget Tiket   : Rp%,.0f%n", rsKonser.getDouble("total"));
            }

            ResultSet rsBarang = stmt.executeQuery(
                    "SELECT COUNT(*) AS total, COALESCE(SUM(CASE WHEN status = 'Siap' THEN 1 ELSE 0 END), 0) AS siap FROM barang_bawaan");
            if (rsBarang.next()) {
                System.out.printf("Barang Bawaan Siap   : %d / %d item%n", rsBarang.getInt("siap"), rsBarang.getInt("total"));
            }

            ResultSet rsLagu = stmt.executeQuery("SELECT COUNT(*) AS jml FROM lagu_setlist");
            if (rsLagu.next()) {
                System.out.printf("Total Lagu Setlist   : %d lagu%n", rsLagu.getInt("jml"));
            }
            System.out.println();
        } catch (SQLException e) {
            System.out.println("Gagal memuat ringkasan: " + e.getMessage());
        }
    }
}