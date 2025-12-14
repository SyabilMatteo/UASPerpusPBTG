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
public class LaporanKerusakan {
    private int idLaporan;
    private int idBuku;
    private int idAnggota;
    private int idPeminjaman;
    private Date tanggalLapor;
    private String deskripsi;

    public LaporanKerusakan() {}

    public LaporanKerusakan(int idBuku, int idAnggota, int idPeminjaman, Date tanggalLapor, String deskripsi) {
        this.idBuku = idBuku;
        this.idAnggota = idAnggota;
        this.idPeminjaman = idPeminjaman;
        this.tanggalLapor = tanggalLapor;
        this.deskripsi = deskripsi;
    }

    public int getIdLaporan() { return idLaporan; }
    public void setIdLaporan(int idLaporan) { this.idLaporan = idLaporan; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public int getIdAnggota() { return idAnggota; }
    public void setIdAnggota(int idAnggota) { this.idAnggota = idAnggota; }

    public int getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(int idPeminjaman) { this.idPeminjaman = idPeminjaman; }

    public Date getTanggalLapor() { return tanggalLapor; }
    public void setTanggalLapor(Date tanggalLapor) { this.tanggalLapor = tanggalLapor; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
}
