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
import models.Buku;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuController {

    public void insertBuku(String judul, String penulis, String penerbit, String tahun, 
                           String kategori, int stokBaik, int stokRusak, int stokHilang) {

        try {
            Connection con = Koneksi.getConnection();

            String sql = "INSERT INTO buku (judul, penulis, penerbit, tahun_terbit, kategori, stok_baik, stok_rusak, stok_hilang) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, judul);
            pst.setString(2, penulis);
            pst.setString(3, penerbit);
            pst.setString(4, tahun);
            pst.setString(5, kategori);
            pst.setInt(6, stokBaik);
            pst.setInt(7, stokRusak);
            pst.setInt(8, stokHilang);

            pst.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    // CREATE
    public void insert(Buku b) throws SQLException {
        String sql = "INSERT INTO buku (judul, penulis, penerbit, tahun_terbit, kategori, stok_baik, stok_rusak, stok_hilang) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection c = Koneksi.getConnection();
        PreparedStatement p = c.prepareStatement(sql);
        p.setString(1, b.getJudul());
        p.setString(2, b.getPenulis());
        p.setString(3, b.getPenerbit());
        p.setInt(4, b.getTahun_terbit());
        p.setString(5, b.getKategori());
        p.setInt(6, b.getStok_baik());
        p.setInt(7, b.getStok_rusak());
        p.setInt(8, b.getStok_hilang());
        p.executeUpdate();
    }

    // READ
    public List<Buku> getAll() throws SQLException {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku";
        Connection c = Koneksi.getConnection();
        Statement s = c.createStatement();
        ResultSet r = s.executeQuery(sql);

        while (r.next()) {
            Buku b = new Buku();
            b.setId_buku(r.getInt("id_buku"));
            b.setJudul(r.getString("judul"));
            b.setPenulis(r.getString("penulis"));
            b.setPenerbit(r.getString("penerbit"));
            b.setTahun_terbit(r.getInt("tahun_terbit"));
            b.setKategori(r.getString("kategori"));
            b.setStok_baik(r.getInt("stok_baik"));
            b.setStok_rusak(r.getInt("stok_rusak"));
            b.setStok_hilang(r.getInt("stok_hilang"));
            list.add(b);
        }

        return list;
    }

    // UPDATE
    public void update(Buku b) throws SQLException {
        String sql = "UPDATE buku SET judul=?, penulis=?, penerbit=?, tahun_terbit=?, kategori=?, stok_baik=?, stok_rusak=?, stok_hilang=? WHERE id_buku=?";

        Connection c = Koneksi.getConnection();
        PreparedStatement p = c.prepareStatement(sql);
        p.setString(1, b.getJudul());
        p.setString(2, b.getPenulis());
        p.setString(3, b.getPenerbit());
        p.setInt(4, b.getTahun_terbit());
        p.setString(5, b.getKategori());
        p.setInt(6, b.getStok_baik());
        p.setInt(7, b.getStok_rusak());
        p.setInt(8, b.getStok_hilang());
        p.setInt(9, b.getId_buku());
        p.executeUpdate();
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM buku WHERE id_buku=?";
        Connection c = Koneksi.getConnection();
        PreparedStatement p = c.prepareStatement(sql);
        p.setInt(1, id);
        p.executeUpdate();
    }
    
// SEARCH by judul / penulis
public List<Buku> search(String keyword) throws SQLException {
    List<Buku> list = new ArrayList<>();

    String sql = "SELECT * FROM buku " +
                 "WHERE judul LIKE ? OR penulis LIKE ?";

    Connection c = Koneksi.getConnection();
    PreparedStatement p = c.prepareStatement(sql);

    String like = "%" + keyword + "%";
    p.setString(1, like);
    p.setString(2, like);

    ResultSet r = p.executeQuery();
    while (r.next()) {
        Buku b = new Buku();
        b.setId_buku(r.getInt("id_buku"));
        b.setJudul(r.getString("judul"));
        b.setPenulis(r.getString("penulis"));
        b.setPenerbit(r.getString("penerbit"));
        b.setTahun_terbit(r.getInt("tahun_terbit"));
        b.setKategori(r.getString("kategori"));
        b.setStok_baik(r.getInt("stok_baik"));
        b.setStok_rusak(r.getInt("stok_rusak"));
        b.setStok_hilang(r.getInt("stok_hilang"));
        list.add(b);
    }

    return list;
}
}