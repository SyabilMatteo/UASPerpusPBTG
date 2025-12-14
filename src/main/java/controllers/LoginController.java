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
import java.sql.*;

public class LoginController {

    public boolean login(String username, String password) {
        boolean hasil = false;
        try {
            Connection c = Koneksi.getConnection();
            String sql = "SELECT * FROM pengguna WHERE username=? AND password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            hasil = rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return hasil;
    }
}