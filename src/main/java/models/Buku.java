/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Syabil Matteo
 */
public class Buku {
    private int id_buku;
    private String judul;
    private String penulis;
    private String penerbit;
    private int tahun_terbit;
    private String kategori;
    private int stok_baik;
    private int stok_rusak;
    private int stok_hilang;

    // Getter & Setter
    public int getId_buku() {
        return id_buku;
    }

    public void setId_buku(int id_buku) {
        this.id_buku = id_buku;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public int getTahun_terbit() {
        return tahun_terbit;
    }

    public void setTahun_terbit(int tahun_terbit) {
        this.tahun_terbit = tahun_terbit;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getStok_baik() {
        return stok_baik;
    }

    public void setStok_baik(int stok_baik) {
        this.stok_baik = stok_baik;
    }

    public int getStok_rusak() {
        return stok_rusak;
    }

    public void setStok_rusak(int stok_rusak) {
        this.stok_rusak = stok_rusak;
    }

    public int getStok_hilang() {
        return stok_hilang;
    }

    public void setStok_hilang(int stok_hilang) {
        this.stok_hilang = stok_hilang;
    }
}