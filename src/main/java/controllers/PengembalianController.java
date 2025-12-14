/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

/**
 *
 * @author Syabil Matteo
 */
import config.Koneksi;
import models.Pengembalian;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.List;

public class PengembalianController {

    private Connection conn;
    private static final int TARIF_DENDA_PER_HARI_PER_BUKU = 1000;  // bebas kamu atur

    public PengembalianController() {
        conn = Koneksi.getConnection();
    }

    /* =========================
       LOAD DATA KE TABEL VIEW
       ========================= */

    // 1. Tabel "Peminjaman Aktif" di PengembalianView
    public void loadPeminjamanAktifToTable(DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT p.id_peminjaman, a.nama, p.tanggal_pinjam, p.tanggal_jatuh_tempo " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "WHERE p.status = 'dipinjam' " +
                     "ORDER BY p.tanggal_pinjam DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idPeminjaman = rs.getInt("id_peminjaman");
                String nama = rs.getString("nama");
                Date tglPinjam = rs.getDate("tanggal_pinjam");
                Date jatuhTempo = rs.getDate("tanggal_jatuh_tempo");

                model.addRow(new Object[]{idPeminjaman, nama, tglPinjam, jatuhTempo});
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. Tabel "Detail Buku" (buku yang sedang dipinjam untuk 1 peminjaman)
    public void loadDetailBukuPeminjamanToTable(DefaultTableModel model, int idPeminjaman) {
        model.setRowCount(0);

        String sql = "SELECT d.id_buku, b.judul " +
                     "FROM detail_peminjaman d " +
                     "JOIN buku b ON d.id_buku = b.id_buku " +
                     "WHERE d.id_peminjaman = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idBuku = rs.getInt("id_buku");
                    String judul = rs.getString("judul");

                    // kolom 3 = kondisi, default "baik"
                    model.addRow(new Object[]{idBuku, judul, "baik"});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3. Ambil id_anggota dari id_peminjaman
    public int getIdAnggotaByPeminjaman(int idPeminjaman) {
        String sql = "SELECT id_anggota FROM peminjaman WHERE id_peminjaman = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_anggota");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 4. Hitung denda total (untuk 1 peminjaman & 1 tanggal kembali)
    public int hitungDenda(int idPeminjaman, Date tanggalKembali) {
        if (tanggalKembali == null) return 0;

        String sql = "SELECT tanggal_jatuh_tempo FROM peminjaman WHERE id_peminjaman = ?";
        Date tglJatuhTempo = null;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tglJatuhTempo = rs.getDate("tanggal_jatuh_tempo");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (tglJatuhTempo == null) return 0;

        long millisPerDay = 24L * 60 * 60 * 1000;
        long selisih = (tanggalKembali.getTime() - tglJatuhTempo.getTime()) / millisPerDay;
        long hariTerlambat = Math.max(0, selisih);

        if (hariTerlambat <= 0) return 0;

        int jumlahBuku = getJumlahBukuDalamPeminjaman(idPeminjaman);
        if (jumlahBuku <= 0) jumlahBuku = 1;

        return (int) (hariTerlambat * TARIF_DENDA_PER_HARI_PER_BUKU * jumlahBuku);
    }

    private int getJumlahBukuDalamPeminjaman(int idPeminjaman) {
        String sql = "SELECT COUNT(*) AS jml FROM detail_peminjaman WHERE id_peminjaman = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("jml");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 5. Load riwayat pengembalian ke tabel "tblPengembalian"
    public void loadPengembalianToTable(DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT g.id_pengembalian, p.id_peminjaman, a.nama, b.judul, " +
                     "       g.tanggal_kembali, g.kondisi " +
                     "FROM pengembalian g " +
                     "JOIN peminjaman p ON g.id_peminjaman = p.id_peminjaman " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "JOIN buku b ON g.id_buku = b.id_buku " +
                     "ORDER BY g.tanggal_kembali DESC, g.id_pengembalian DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_pengembalian");
                int idPinjam = rs.getInt("id_peminjaman");
                String nama = rs.getString("nama");
                String judul = rs.getString("judul");
                Date tglKembali = rs.getDate("tanggal_kembali");
                String kondisi = rs.getString("kondisi");

                // denda bisa dihitung ulang
                int denda = hitungDenda(idPinjam, tglKembali);

                model.addRow(new Object[]{
                        id, idPinjam, nama, judul, tglKembali, kondisi, denda
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 6. Load laporan kerusakan
    public void loadLaporanKerusakanToTable(DefaultTableModel model) {
        model.setRowCount(0);

        String sql = "SELECT l.id_laporan, b.judul, a.nama, l.tanggal_lapor, l.deskripsi " +
                     "FROM laporan_kerusakan l " +
                     "JOIN buku b ON l.id_buku = b.id_buku " +
                     "JOIN anggota a ON l.id_anggota = a.id_anggota " +
                     "ORDER BY l.tanggal_lapor DESC, l.id_laporan DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_laporan");
                String judul = rs.getString("judul");
                String nama = rs.getString("nama");
                Date tgl = rs.getDate("tanggal_lapor");
                String deskripsi = rs.getString("deskripsi");

                model.addRow(new Object[]{id, judul, nama, tgl, deskripsi});
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /* =========================
       SIMPAN PENGEMBALIAN
       ========================= */

    public boolean simpanPengembalian(int idPeminjaman, int idAnggota, List<Pengembalian> listPengembalian) {
        if (listPengembalian == null || listPengembalian.isEmpty()) return false;

        String sqlInsertPengembalian = "INSERT INTO pengembalian " +
                "(id_peminjaman, id_buku, tanggal_kembali, kondisi) " +
                "VALUES (?, ?, ?, ?)";

        String sqlUpdateStokBaik  = "UPDATE buku SET stok_baik  = stok_baik  + 1 WHERE id_buku = ?";
        String sqlUpdateStokRusak = "UPDATE buku SET stok_rusak = stok_rusak + 1 WHERE id_buku = ?";
        String sqlUpdateStokHilang= "UPDATE buku SET stok_hilang= stok_hilang+ 1 WHERE id_buku = ?";

        String sqlInsertLaporan = "INSERT INTO laporan_kerusakan " +
                "(id_buku, id_anggota, id_peminjaman, tanggal_lapor, deskripsi) " +
                "VALUES (?, ?, ?, ?, ?)";

        String sqlUpdateStatusPinjam = "UPDATE peminjaman SET status = 'dikembalikan' WHERE id_peminjaman = ?";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psInsertPengembalian = conn.prepareStatement(sqlInsertPengembalian);
                 PreparedStatement psBaik  = conn.prepareStatement(sqlUpdateStokBaik);
                 PreparedStatement psRusak = conn.prepareStatement(sqlUpdateStokRusak);
                 PreparedStatement psHilang= conn.prepareStatement(sqlUpdateStokHilang);
                 PreparedStatement psLap   = conn.prepareStatement(sqlInsertLaporan);
                 PreparedStatement psUpdateStatus = conn.prepareStatement(sqlUpdateStatusPinjam)) {

                for (Pengembalian p : listPengembalian) {
                    // INSERT ke pengembalian
                    psInsertPengembalian.setInt(1, p.getIdPeminjaman());
                    psInsertPengembalian.setInt(2, p.getIdBuku());
                    psInsertPengembalian.setDate(3, p.getTanggalKembali());
                    psInsertPengembalian.setString(4, p.getKondisi());
                    psInsertPengembalian.addBatch();

                    // Update stok + buat laporan jika rusak/hilang
                    switch (p.getKondisi().toLowerCase()) {
                        case "baik":
                            psBaik.setInt(1, p.getIdBuku());
                            psBaik.addBatch();
                            break;
                        case "rusak":
                            psRusak.setInt(1, p.getIdBuku());
                            psRusak.addBatch();

                            psLap.setInt(1, p.getIdBuku());
                            psLap.setInt(2, idAnggota);
                            psLap.setInt(3, idPeminjaman);
                            psLap.setDate(4, p.getTanggalKembali());
                            psLap.setString(5, "Buku rusak saat dikembalikan.");
                            psLap.addBatch();
                            break;
                        case "hilang":
                            psHilang.setInt(1, p.getIdBuku());
                            psHilang.addBatch();

                            psLap.setInt(1, p.getIdBuku());
                            psLap.setInt(2, idAnggota);
                            psLap.setInt(3, idPeminjaman);
                            psLap.setDate(4, p.getTanggalKembali());
                            psLap.setString(5, "Buku hilang saat masa pinjam.");
                            psLap.addBatch();
                            break;
                        default:
                            // kalau nilai aneh, treat seperti baik
                            psBaik.setInt(1, p.getIdBuku());
                            psBaik.addBatch();
                    }
                }

                // Eksekusi batch
                psInsertPengembalian.executeBatch();
                psBaik.executeBatch();
                psRusak.executeBatch();
                psHilang.executeBatch();
                psLap.executeBatch();

                // Update status peminjaman
                psUpdateStatus.setInt(1, idPeminjaman);
                psUpdateStatus.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}