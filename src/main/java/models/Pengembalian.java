/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;
import java.sql.Date;

/**
 *
 * @author Syabil Matteo
 */
public class Pengembalian {
    private int idPengembalian;
    private int idPeminjaman;
    private int idBuku;
    private Date tanggalKembali;
    private String kondisi;
    // kalau mau, bisa tambahkan denda di sini (tidak wajib disimpan ke DB)
    private int denda;

    public Pengembalian() {}

    public Pengembalian(int idPeminjaman, int idBuku, Date tanggalKembali, String kondisi, int denda) {
        this.idPeminjaman = idPeminjaman;
        this.idBuku = idBuku;
        this.tanggalKembali = tanggalKembali;
        this.kondisi = kondisi;
        this.denda = denda;
    }

    public int getIdPengembalian() { return idPengembalian; }
    public void setIdPengembalian(int idPengembalian) { this.idPengembalian = idPengembalian; }

    public int getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(int idPeminjaman) { this.idPeminjaman = idPeminjaman; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public Date getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(Date tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }

    public int getDenda() { return denda; }
    public void setDenda(int denda) { this.denda = denda; }
}
