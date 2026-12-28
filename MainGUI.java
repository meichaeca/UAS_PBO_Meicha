package JDBC;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MainGUI extends JFrame {
    private static final String URL = "jdbc:mysql://localhost:3306/db_konser";
    private static final String USER = "root";
    private static final String PASS = "meichacauy@";

    private Connection conn;

    // Model tabel
    private DefaultTableModel modelKonser, modelBarang, modelLagu;
    private JLabel lblRingkasanKonser, lblRingkasanBudget, lblRingkasanBarang, lblRingkasanLagu;

    public MainGUI() {
        conn = connect();
        if (conn == null) {
            JOptionPane.showMessageDialog(null,
                    "Gagal terhubung ke database db_konser!\nPastikan MySQL sudah menyala.",
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("Concert War & Setlist Survival Kit");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Jadwal & Budget Konser", panelKonser());
        tabbedPane.addTab("2. Checklist Barang Bawaan", panelBarang());
        tabbedPane.addTab("3. Setlist Lagu", panelLagu());
        tabbedPane.addTab("4. Ringkasan Survival Kit", panelRingkasan());

        // Auto refresh ringkasan saat pindah ke tab 4
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 3) {
                muatRingkasan();
            }
        });

        add(tabbedPane);

        // Muat semua data saat aplikasi dibuka
        muatKonser();
        muatBarang();
        muatLagu();
        muatRingkasan();
    }

    private Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            return null;
        }
    }

    // ================= TAB 1: KONSER =================
    private JPanel panelKonser() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form input
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        JTextField txtNama = new JTextField();
        JTextField txtArtis = new JTextField();
        JTextField txtTanggal = new JTextField("2026-12-31");
        JTextField txtLokasi = new JTextField();
        JTextField txtHarga = new JTextField();
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Rencana", "War", "Lunas", "Batal"});

        form.add(new JLabel("Nama Konser:")); form.add(txtNama);
        form.add(new JLabel("Artis:")); form.add(txtArtis);
        form.add(new JLabel("Tanggal (YYYY-MM-DD):")); form.add(txtTanggal);
        form.add(new JLabel("Lokasi:")); form.add(txtLokasi);
        form.add(new JLabel("Harga Tiket:")); form.add(txtHarga);
        form.add(new JLabel("Status Tiket:")); form.add(cbStatus);

        // Tabel
        modelKonser = new DefaultTableModel(
                new String[]{"ID", "Nama Konser", "Artis", "Tanggal", "Lokasi", "Harga Tiket", "Status"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(modelKonser);

        // Tombol aksi
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update Status");
        JButton btnHapus = new JButton("Hapus");
        tombol.add(btnTambah); tombol.add(btnUpdate); tombol.add(btnHapus);

        btnTambah.addActionListener(e -> {
            try {
                String sql = "INSERT INTO konser (nama_konser, artis, tanggal, lokasi, harga_tiket, status_tiket) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtNama.getText().trim());
                ps.setString(2, txtArtis.getText().trim());
                ps.setString(3, txtTanggal.getText().trim());
                ps.setString(4, txtLokasi.getText().trim());
                ps.setDouble(5, Double.parseDouble(txtHarga.getText().trim()));
                ps.setString(6, cbStatus.getSelectedItem().toString());
                ps.executeUpdate();
                ps.close();

                txtNama.setText(""); txtArtis.setText(""); txtLokasi.setText(""); txtHarga.setText("");
                muatKonser();
                JOptionPane.showMessageDialog(this, "Konser berhasil ditambahkan!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah: " + ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris konser di tabel terlebih dahulu!");
                return;
            }
            int id = (int) modelKonser.getValueAt(row, 0);
            String statusBaru = (String) JOptionPane.showInputDialog(this,
                    "Pilih status tiket baru:", "Update Status",
                    JOptionPane.QUESTION_MESSAGE, null,
                    new String[]{"Rencana", "War", "Lunas", "Batal"},
                    modelKonser.getValueAt(row, 6));
            if (statusBaru != null) {
                try {
                    PreparedStatement ps = conn.prepareStatement("UPDATE konser SET status_tiket = ? WHERE id = ?");
                    ps.setString(1, statusBaru);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    ps.close();
                    muatKonser();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
                }
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris konser yang mau dihapus!");
                return;
            }
            int id = (int) modelKonser.getValueAt(row, 0);
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM konser WHERE id = ?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                muatKonser();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private void muatKonser() {
        modelKonser.setRowCount(0);
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM konser ORDER BY tanggal ASC")) {
            while (rs.next()) {
                modelKonser.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_konser"),
                        rs.getString("artis"),
                        rs.getString("tanggal"),
                        rs.getString("lokasi"),
                        String.format("Rp%,.0f", rs.getDouble("harga_tiket")),
                        rs.getString("status_tiket")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal muat konser: " + e.getMessage());
        }
    }

    // ================= TAB 2: BARANG BAWAAN =================
    private JPanel panelBarang() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(1, 6, 8, 8));
        JTextField txtNama = new JTextField();
        JComboBox<String> cbKategori = new JComboBox<>(new String[]{"Wajib", "Elektronik", "Outfit", "Lainnya"});
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Belum", "Siap"});

        form.add(new JLabel("Nama Barang:")); form.add(txtNama);
        form.add(new JLabel("Kategori:")); form.add(cbKategori);
        form.add(new JLabel("Status:")); form.add(cbStatus);

        modelBarang = new DefaultTableModel(new String[]{"ID", "Nama Barang", "Kategori", "Status"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(modelBarang);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnToggle = new JButton("Toggle Siap / Belum");
        JButton btnHapus = new JButton("Hapus");
        tombol.add(btnTambah); tombol.add(btnToggle); tombol.add(btnHapus);

        btnTambah.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO barang_bawaan (nama_barang, kategori, status) VALUES (?, ?, ?)");
                ps.setString(1, txtNama.getText().trim());
                ps.setString(2, cbKategori.getSelectedItem().toString());
                ps.setString(3, cbStatus.getSelectedItem().toString());
                ps.executeUpdate();
                ps.close();
                txtNama.setText("");
                muatBarang();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah barang: " + ex.getMessage());
            }
        });

        btnToggle.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih barang di tabel terlebih dahulu!");
                return;
            }
            int id = (int) modelBarang.getValueAt(row, 0);
            String statusSekarang = modelBarang.getValueAt(row, 3).toString();
            String statusBaru = statusSekarang.equalsIgnoreCase("Siap") ? "Belum" : "Siap";
            try {
                PreparedStatement ps = conn.prepareStatement("UPDATE barang_bawaan SET status = ? WHERE id = ?");
                ps.setString(1, statusBaru);
                ps.setInt(2, id);
                ps.executeUpdate();
                ps.close();
                muatBarang();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih barang yang mau dihapus!");
                return;
            }
            int id = (int) modelBarang.getValueAt(row, 0);
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM barang_bawaan WHERE id = ?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                muatBarang();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private void muatBarang() {
        modelBarang.setRowCount(0);
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM barang_bawaan ORDER BY id ASC")) {
            while (rs.next()) {
                modelBarang.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_barang"),
                        rs.getString("kategori"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal muat barang: " + e.getMessage());
        }
    }

    // ================= TAB 3: SETLIST LAGU =================
    private JPanel panelLagu() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(1, 6, 8, 8));
        JTextField txtJudul = new JTextField();
        JTextField txtArtis = new JTextField();
        JTextField txtCatatan = new JTextField();

        form.add(new JLabel("Judul Lagu:")); form.add(txtJudul);
        form.add(new JLabel("Artis:")); form.add(txtArtis);
        form.add(new JLabel("Catatan:")); form.add(txtCatatan);

        modelLagu = new DefaultTableModel(new String[]{"ID", "Judul Lagu", "Artis", "Catatan"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(modelLagu);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Edit Catatan");
        JButton btnHapus = new JButton("Hapus");
        tombol.add(btnTambah); tombol.add(btnUpdate); tombol.add(btnHapus);

        btnTambah.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO lagu_setlist (judul_lagu, artis, catatan) VALUES (?, ?, ?)");
                ps.setString(1, txtJudul.getText().trim());
                ps.setString(2, txtArtis.getText().trim());
                ps.setString(3, txtCatatan.getText().trim());
                ps.executeUpdate();
                ps.close();
                txtJudul.setText(""); txtArtis.setText(""); txtCatatan.setText("");
                muatLagu();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah lagu: " + ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih lagu di tabel terlebih dahulu!");
                return;
            }
            int id = (int) modelLagu.getValueAt(row, 0);
            String catatanBaru = JOptionPane.showInputDialog(this,
                    "Catatan baru:", modelLagu.getValueAt(row, 3));
            if (catatanBaru != null) {
                try {
                    PreparedStatement ps = conn.prepareStatement("UPDATE lagu_setlist SET catatan = ? WHERE id = ?");
                    ps.setString(1, catatanBaru);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    ps.close();
                    muatLagu();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
                }
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih lagu yang mau dihapus!");
                return;
            }
            int id = (int) modelLagu.getValueAt(row, 0);
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM lagu_setlist WHERE id = ?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                muatLagu();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private void muatLagu() {
        modelLagu.setRowCount(0);
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM lagu_setlist ORDER BY id ASC")) {
            while (rs.next()) {
                modelLagu.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("judul_lagu"),
                        rs.getString("artis"),
                        rs.getString("catatan")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal muat lagu: " + e.getMessage());
        }
    }

    // ================= TAB 4: RINGKASAN =================
    private JPanel panelRingkasan() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        Font font = new Font("SansSerif", Font.BOLD, 20);
        lblRingkasanKonser = new JLabel("Total Konser Aktif: -", SwingConstants.CENTER);
        lblRingkasanBudget = new JLabel("Total Budget Tiket: -", SwingConstants.CENTER);
        lblRingkasanBarang = new JLabel("Barang Bawaan Siap: -", SwingConstants.CENTER);
        lblRingkasanLagu   = new JLabel("Total Lagu Setlist: -", SwingConstants.CENTER);

        lblRingkasanKonser.setFont(font);
        lblRingkasanBudget.setFont(font);
        lblRingkasanBarang.setFont(font);
        lblRingkasanLagu.setFont(font);

        panel.add(lblRingkasanKonser);
        panel.add(lblRingkasanBudget);
        panel.add(lblRingkasanBarang);
        panel.add(lblRingkasanLagu);
        return panel;
    }

    private void muatRingkasan() {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rsKonser = stmt.executeQuery(
                    "SELECT COUNT(*) AS jml, COALESCE(SUM(harga_tiket), 0) AS total FROM konser WHERE status_tiket != 'Batal'");
            if (rsKonser.next()) {
                lblRingkasanKonser.setText("Total Konser Aktif: " + rsKonser.getInt("jml") + " konser");
                lblRingkasanBudget.setText(String.format("Total Budget Tiket: Rp%,.0f", rsKonser.getDouble("total")));
            }

            ResultSet rsBarang = stmt.executeQuery(
                    "SELECT COUNT(*) AS total, COALESCE(SUM(CASE WHEN status = 'Siap' THEN 1 ELSE 0 END), 0) AS siap FROM barang_bawaan");
            if (rsBarang.next()) {
                lblRingkasanBarang.setText("Barang Bawaan Siap: " + rsBarang.getInt("siap") + " / " + rsBarang.getInt("total") + " item");
            }

            ResultSet rsLagu = stmt.executeQuery("SELECT COUNT(*) AS jml FROM lagu_setlist");
            if (rsLagu.next()) {
                lblRingkasanLagu.setText("Total Lagu Setlist: " + rsLagu.getInt("jml") + " lagu");
            }
        } catch (SQLException e) {
            System.out.println("Gagal muat ringkasan: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}
