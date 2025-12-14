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
import models.Anggota;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class AnggotaController {

    public void insert(Anggota a) {
        try {
            Connection con = Koneksi.getConnection();
            String sql = "INSERT INTO anggota (nama, kelas, username, password) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, a.getNama());
            pst.setString(2, a.getKelas());
            pst.setString(3, a.getUsername());
            pst.setString(4, a.getPassword());
            pst.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Anggota a) {
        try {
            Connection con = Koneksi.getConnection();
            String sql = "UPDATE anggota SET nama=?, kelas=?, username=?, password=? WHERE id_anggota=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, a.getNama());
            pst.setString(2, a.getKelas());
            pst.setString(3, a.getUsername());
            pst.setString(4, a.getPassword());
            pst.setInt(5, a.getId_anggota());
            pst.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        try {
            Connection con = Koneksi.getConnection();
            String sql = "DELETE FROM anggota WHERE id_anggota=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<Anggota> getAll() {
        List<Anggota> list = new ArrayList<>();
        try {
            Connection con = Koneksi.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM anggota");

            while (rs.next()) {
                Anggota a = new Anggota();
                a.setId_anggota(rs.getInt("id_anggota"));
                a.setNama(rs.getString("nama"));
                a.setKelas(rs.getString("kelas"));
                a.setUsername(rs.getString("username"));
                a.setPassword(rs.getString("password"));
                list.add(a);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}