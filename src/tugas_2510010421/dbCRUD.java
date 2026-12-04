package tugas_2510010421;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class dbCRUD {

    private final String jdbcUrl = "jdbc:mysql://localhost:3306/db_yuki_bakery?useSSL=false&serverTimezone=UTC&useInformationSchema=true";
    private final String username = "root";
    private final String password = "";

    public dbCRUD() {
    }

    public dbCRUD(String url, String user, String pass) {
        try (Connection koneksi = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Berhasil");
        } catch (SQLException error) {
            System.err.println("Koneksi gagal: " + error.getMessage());
        }
    }

    public Connection getKoneksi() throws SQLException {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                System.err.println("Driver MySQL tidak ditemukan: " + ex.getMessage());
            }
        }
        return DriverManager.getConnection(this.jdbcUrl, this.username, this.password);
    }

    public boolean duplicateKey(String table, String primaryKey, String value) {
        boolean hasil = false;
        String sql = "SELECT 1 FROM " + table + " WHERE " + primaryKey + " = ? LIMIT 1";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                hasil = rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error cek duplikasi: " + e.getMessage());
        }
        return hasil;
    }

    // --- SIMPAN PRODUK VIA STATEMENT (UNTUK TOMBOL 4 DI tesFrame) ---
    public void SimpanProdukStatement(String kodeProduk, String namaProduk, int idKategori, double harga, int stok) {
        if (duplicateKey("produk", "kode_produk", kodeProduk)) {
            JOptionPane.showMessageDialog(null, "Kode Produk Sudah Terdaftar");
            return;
        }
        String sql = "INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga, stok) VALUES ("
                + idKategori + ", '"
                + kodeProduk.replace("'", "''") + "', '"
                + namaProduk.replace("'", "''") + "', "
                + harga + ", "
                + stok + ")";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            JOptionPane.showMessageDialog(null, "Data Produk Berhasil Disimpan (Statement dbCRUD)");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Simpan Produk: " + e.getMessage());
        }
    }

    // --- SIMPAN PRODUK VIA PREPARED STATEMENT (UNTUK TOMBOL 3 DI tesFrame) ---
    public void SimpanProdukPrepared(String kodeProduk, String namaProduk, int idKategori, double harga, int stok) {
        if (duplicateKey("produk", "kode_produk", kodeProduk)) {
            JOptionPane.showMessageDialog(null, "Kode Produk Sudah Terdaftar");
            return;
        }
        String sql = "INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            ps.setString(2, kodeProduk);
            ps.setString(3, namaProduk);
            ps.setDouble(4, harga);
            ps.setInt(5, stok);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Produk Berhasil Disimpan (Prepared dbCRUD)");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Simpan Produk: " + e.getMessage());
        }
    }

    public void UbahProduk(String kodeProduk, String namaProduk, int idKategori, double harga, int stok) {
        String sql = "UPDATE produk SET id_kategori = ?, nama_produk = ?, harga = ?, stok = ? WHERE kode_produk = ?";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            ps.setString(2, namaProduk);
            ps.setDouble(3, harga);
            ps.setInt(4, stok);
            ps.setString(5, kodeProduk);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Produk Berhasil Diubah");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Ubah Produk: " + e.getMessage());
        }
    }

    public void HapusProduk(String kodeProduk) {
        String sql = "DELETE FROM produk WHERE kode_produk = ?";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeProduk);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Produk Berhasil Dihapus");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Hapus Produk: " + e.getMessage());
        }
    }

    public void CetakProduk() {
        String sql = "SELECT p.kode_produk, p.nama_produk, k.nama_kategori, p.harga, p.stok "
                + "FROM produk p JOIN kategori k ON p.id_kategori = k.id_kategori";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("--- DATA TABEL PRODUK (YUKI BAKERY) ---");
            while (rs.next()) {
                System.out.println(
                        rs.getString("kode_produk") + " | "
                        + rs.getString("nama_produk") + " | "
                        + rs.getString("nama_kategori") + " | "
                        + rs.getDouble("harga") + " | "
                        + rs.getInt("stok")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error cetak produk: " + e.getMessage());
        }
    }

    public void CetakKategori() {
        String sql = "SELECT * FROM kategori";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("--- DATA TABEL KATEGORI ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id_kategori") + " | " + rs.getString("nama_kategori"));
            }
        } catch (SQLException e) {
            System.err.println("Error cetak kategori: " + e.getMessage());
        }
    }

    public void CetakAdmin() {
        String sql = "SELECT * FROM admin";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("--- DATA TABEL ADMIN ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id_admin") + " | " + rs.getString("nama_admin") + " | " + rs.getString("username"));
            }
        } catch (SQLException e) {
            System.err.println("Error cetak admin: " + e.getMessage());
        }
    }

    public void CetakMember() {
        String sql = "SELECT * FROM member";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("--- DATA TABEL MEMBER ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id_member") + " | " + rs.getString("nama_lengkap") + " | " + rs.getString("telepon"));
            }
        } catch (SQLException e) {
            System.err.println("Error cetak member: " + e.getMessage());
        }
    }

    public void CetakOrders() {
        String sql = "SELECT * FROM orders";
        try (Connection conn = getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("--- DATA TABEL ORDERS ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id_order") + " | " + rs.getDate("tanggal_beli") + " | " + rs.getDouble("total_beli") + " | " + rs.getString("status"));
            }
        } catch (SQLException e) {
            System.err.println("Error cetak orders: " + e.getMessage());
        }
    }
}