/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

/**
 *
 * @author Syabil Matteo
 */
import models.DetailPeminjaman;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.Peminjaman;

public class PeminjamanController {

    private Connection conn;

    public PeminjamanController() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/db_uaspbtgperpus",
                    "root",
                    ""
            );
            System.out.println("✅ Koneksi PeminjamanController OK");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Koneksi database gagal (PeminjamanController): " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================== COMBOBOX DATA ==================

    // dipakai di loadAnggota()
    public List<String> getAnggotaList() {
        List<String> result = new ArrayList<>();
        String sql = "SELECT id_anggota, nama, kelas FROM anggota ORDER BY nama";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id_anggota");
                String nama = rs.getString("nama");
                String kelas = rs.getString("kelas");
                // format: "id - nama (kelas)"
                result.add(id + " - " + nama + " (" + kelas + ")");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // dipakai di loadBuku()
    public List<String> getBukuList() {
        List<String> result = new ArrayList<>();
        String sql = "SELECT id_buku, judul, stok_baik FROM buku WHERE stok_baik > 0 ORDER BY judul";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id_buku");
                String judul = rs.getString("judul");
                int stok = rs.getInt("stok_baik");
                // format: "id - judul (stok: X)"
                result.add(id + " - " + judul + " (stok: " + stok + ")");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ================== LOAD TABEL ==================

    // dipakai di loadPeminjaman()
    public void loadPeminjamanToTable(DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT p.id_peminjaman, a.nama, p.tanggal_pinjam, " +
                     "p.tanggal_jatuh_tempo, p.status " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "ORDER BY p.id_peminjaman DESC";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id_peminjaman"),
                        rs.getString("nama"),
                        rs.getDate("tanggal_pinjam"),
                        rs.getDate("tanggal_jatuh_tempo"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal load peminjaman: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // dipakai saat klik baris tabel peminjaman
    public void loadDetailPeminjamanToTable(DefaultTableModel model, int idPeminjaman) {
        model.setRowCount(0);

        String sql = "SELECT dp.id_detail, b.id_buku, b.judul " +
                     "FROM detail_peminjaman dp " +
                     "JOIN buku b ON dp.id_buku = b.id_buku " +
                     "WHERE dp.id_peminjaman = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id_detail"),
                            rs.getInt("id_buku"),
                            rs.getString("judul")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal load detail peminjaman: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================== SIMPAN PEMINJAMAN ==================

    // dipakai di btnSimpanActionPerformed()
    public int simpanPeminjaman(Peminjaman peminjaman, List<Integer> listIdBuku) {
        int idBaru = -1;

        String sqlInsertPeminjaman =
                "INSERT INTO peminjaman (id_anggota, tanggal_pinjam, tanggal_jatuh_tempo, status) " +
                "VALUES (?, ?, ?, ?)";

        String sqlInsertDetail =
                "INSERT INTO detail_peminjaman (id_peminjaman, id_buku, jumlah) " +
                "VALUES (?, ?, 1)";

        String sqlUpdateStok =
                "UPDATE buku SET stok_baik = stok_baik - 1 WHERE id_buku = ?";

        try {
            conn.setAutoCommit(false);

            // 1. insert peminjaman
            try (PreparedStatement ps = conn.prepareStatement(
                    sqlInsertPeminjaman, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, peminjaman.getIdAnggota());
                ps.setDate(2, peminjaman.getTanggalPinjam());
                ps.setDate(3, peminjaman.getTanggalJatuhTempo());
                ps.setString(4, peminjaman.getStatus());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        idBaru = keys.getInt(1);
                    }
                }
            }

            if (idBaru <= 0) {
                throw new SQLException("Gagal mendapatkan ID peminjaman baru");
            }

            // 2. insert detail + update stok per buku
            try (PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail);
                 PreparedStatement psStok   = conn.prepareStatement(sqlUpdateStok)) {

                for (Integer idBuku : listIdBuku) {
                    // detail
                    psDetail.setInt(1, idBaru);
                    psDetail.setInt(2, idBuku);
                    psDetail.executeUpdate();

                    // stok
                    psStok.setInt(1, idBuku);
                    psStok.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            System.out.println("✅ Peminjaman tersimpan, id = " + idBaru);
            return idBaru;

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(null,
                    "Gagal simpan peminjaman: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
}