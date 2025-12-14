/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views;
import controllers.PengembalianController;
import models.Pengembalian;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Syabil Matteo
 */
public class PengembalianView extends javax.swing.JFrame {

    private PengembalianController controller;

    private DefaultTableModel modelPeminjamanAktif;
    private DefaultTableModel modelDetailBuku;
    private DefaultTableModel modelPengembalian;
    private DefaultTableModel modelLaporanKerusakan;

    private int idPeminjamanTerpilih = 0;
    private int idAnggotaTerpilih = 0;
    
    /**
     * Creates new form PengembalianView
     */
    public PengembalianView() {
        initComponents();

        controller = new PengembalianController();
        setupTables();
        setupTanggal();
        loadData();

        setTitle("Halaman Pengembalian Buku");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    }

    private void setupTables() {
        // 1. Peminjaman Aktif
        modelPeminjamanAktif = new DefaultTableModel(
                new String[]{"ID Peminjaman", "Nama Anggota", "Tgl Pinjam", "Jatuh Tempo"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPeminjamanAktif.setModel(modelPeminjamanAktif);

        tblPeminjamanAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                peminjamanAktifDipilih();
            }
        });

        // 2. Detail Buku
        modelDetailBuku = new DefaultTableModel(
                new String[]{"ID Buku", "Judul Buku", "Kondisi"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) {
                // hanya kolom kondisi yang boleh diedit
                return c == 2;
            }
        };
        tblDetailBuku.setModel(modelDetailBuku);

        // ComboBox untuk kolom "Kondisi"
        TableColumn kondisiColumn = tblDetailBuku.getColumnModel().getColumn(2);
        JComboBox<String> cmbKondisi = new JComboBox<>();
        cmbKondisi.addItem("baik");
        cmbKondisi.addItem("rusak");
        cmbKondisi.addItem("hilang");
        kondisiColumn.setCellEditor(new DefaultCellEditor(cmbKondisi));

        // 3. Riwayat Pengembalian
        modelPengembalian = new DefaultTableModel(
                new String[]{"ID", "ID Pinjam", "Nama", "Buku", "Tgl Kembali", "Kondisi", "Denda"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPengembalian.setModel(modelPengembalian);

        // 4. Laporan Kerusakan
        modelLaporanKerusakan = new DefaultTableModel(
                new String[]{"ID", "Judul Buku", "Nama Anggota", "Tgl Lapor", "Deskripsi"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporanKerusakan.setModel(modelLaporanKerusakan);
    }

    private void setupTanggal() {
        // Spinner tanggal kembali = hari ini
        java.util.Date today = new java.util.Date();
        dateTanggalKembali.setModel(new SpinnerDateModel(today, null, null, java.util.Calendar.DAY_OF_MONTH));
        dateTanggalKembali.setEditor(new JSpinner.DateEditor(dateTanggalKembali, "dd-MM-yyyy"));

        // listener untuk auto hitung denda
        dateTanggalKembali.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                hitungDenda();
            }
        });
    }

    private void loadData() {
        controller.loadPeminjamanAktifToTable(modelPeminjamanAktif);
        controller.loadPengembalianToTable(modelPengembalian);
        controller.loadLaporanKerusakanToTable(modelLaporanKerusakan);

        txtIdPeminjaman.setEditable(false);
        txtNamaAnggota.setEditable(false);
        lblDenda.setText("Rp 0");
    }

    /* ========================
       LOGIKA FORM
       ======================== */

    private void peminjamanAktifDipilih() {
        int row = tblPeminjamanAktif.getSelectedRow();
        if (row < 0) return;

        idPeminjamanTerpilih = (int) modelPeminjamanAktif.getValueAt(row, 0);
        String nama = (String) modelPeminjamanAktif.getValueAt(row, 1);

        txtIdPeminjaman.setText(String.valueOf(idPeminjamanTerpilih));
        txtNamaAnggota.setText(nama);

        // load detail buku & id anggota
        controller.loadDetailBukuPeminjamanToTable(modelDetailBuku, idPeminjamanTerpilih);
        idAnggotaTerpilih = controller.getIdAnggotaByPeminjaman(idPeminjamanTerpilih);

        hitungDenda();
    }

    private void hitungDenda() {
        if (idPeminjamanTerpilih == 0) return;

        java.util.Date utilDate = (java.util.Date) dateTanggalKembali.getValue();
        Date tglKembali = new Date(utilDate.getTime());

        int denda = controller.hitungDenda(idPeminjamanTerpilih, tglKembali);
        lblDenda.setText("Rp " + String.format("%,d", denda));
    }

    private void prosesKembali() {
        if (idPeminjamanTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih peminjaman terlebih dahulu!");
            return;
        }

        if (modelDetailBuku.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada buku yang perlu dikembalikan!");
            return;
        }

        java.util.Date utilDate = (java.util.Date) dateTanggalKembali.getValue();
        Date tglKembali = new Date(utilDate.getTime());

        int totalDenda = controller.hitungDenda(idPeminjamanTerpilih, tglKembali);
        int jumlahBuku = modelDetailBuku.getRowCount();
        int dendaPerBuku = (jumlahBuku > 0) ? totalDenda / jumlahBuku : 0;

        List<Pengembalian> list = new ArrayList<>();
        for (int i = 0; i < modelDetailBuku.getRowCount(); i++) {
            int idBuku = (int) modelDetailBuku.getValueAt(i, 0);
            String kondisi = (String) modelDetailBuku.getValueAt(i, 2);

            Pengembalian p = new Pengembalian(
                    idPeminjamanTerpilih,
                    idBuku,
                    tglKembali,
                    kondisi,
                    dendaPerBuku
            );
            list.add(p);
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Proses pengembalian " + list.size() + " buku?\n" +
                        "Total denda: Rp " + String.format("%,d", totalDenda),
                "Konfirmasi Pengembalian",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = controller.simpanPengembalian(idPeminjamanTerpilih, idAnggotaTerpilih, list);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Pengembalian berhasil!\n" +
                                "Jumlah buku: " + list.size() + "\n" +
                                "Total denda: Rp " + String.format("%,d", totalDenda));
                resetForm();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan pengembalian!");
            }
        }
    }

    private void resetForm() {
        idPeminjamanTerpilih = 0;
        idAnggotaTerpilih = 0;
        txtIdPeminjaman.setText("");
        txtNamaAnggota.setText("");
        lblDenda.setText("Rp 0");
        modelDetailBuku.setRowCount(0);
        tblPeminjamanAktif.clearSelection();
        dateTanggalKembali.setValue(new java.util.Date());
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetailBuku = new javax.swing.JTable();
        btnProsesKembali = new javax.swing.JButton();
        dateTanggalKembali = new javax.swing.JSpinner();
        lblInfoAnggota = new javax.swing.JLabel();
        lblTanggalKembali = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPeminjamanAktif = new javax.swing.JTable();
        lblBuku1 = new javax.swing.JLabel();
        lblBuku2 = new javax.swing.JLabel();
        btnBatal = new javax.swing.JButton();
        txtNamaAnggota = new javax.swing.JTextField();
        lblInfoPeminjaman = new javax.swing.JLabel();
        txtIdPeminjaman = new javax.swing.JTextField();
        lblDendaText = new javax.swing.JLabel();
        lblDenda = new javax.swing.JLabel();
        lblRiwayat = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPengembalian = new javax.swing.JTable();
        lblLaporanKerusakan = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblLaporanKerusakan = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        panelHeader.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setBackground(new java.awt.Color(51, 51, 51));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Halaman Pengembalian");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 799, Short.MAX_VALUE)
            .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHeaderLayout.createSequentialGroup()
                    .addContainerGap(72, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 656, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(71, Short.MAX_VALUE)))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 72, Short.MAX_VALUE)
            .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHeaderLayout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        getContentPane().add(panelHeader, java.awt.BorderLayout.NORTH);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(800, 500));

        tblDetailBuku.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblDetailBuku.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDetailBukuMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDetailBuku);

        btnProsesKembali.setBackground(new java.awt.Color(32, 32, 116));
        btnProsesKembali.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnProsesKembali.setForeground(new java.awt.Color(255, 255, 255));
        btnProsesKembali.setText("Proses Pengembalian");
        btnProsesKembali.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsesKembaliActionPerformed(evt);
            }
        });

        dateTanggalKembali.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), new java.util.Date(1765117840587L), null, java.util.Calendar.DAY_OF_MONTH));
        dateTanggalKembali.setEditor(new javax.swing.JSpinner.DateEditor(dateTanggalKembali, ""));

        lblInfoAnggota.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblInfoAnggota.setText("Nama Anggota");
        lblInfoAnggota.setToolTipText("");
        lblInfoAnggota.setPreferredSize(new java.awt.Dimension(100, 100));

        lblTanggalKembali.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblTanggalKembali.setText("Tanggal Pengembalian");
        lblTanggalKembali.setToolTipText("");
        lblTanggalKembali.setPreferredSize(new java.awt.Dimension(100, 100));

        tblPeminjamanAktif.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblPeminjamanAktif.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPeminjamanAktifMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblPeminjamanAktif);

        lblBuku1.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblBuku1.setText("Detail Buku dalam Peminjaman");
        lblBuku1.setToolTipText("");
        lblBuku1.setPreferredSize(new java.awt.Dimension(100, 100));

        lblBuku2.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblBuku2.setText("Peminjaman Aktif");
        lblBuku2.setToolTipText("");
        lblBuku2.setPreferredSize(new java.awt.Dimension(100, 100));

        btnBatal.setBackground(new java.awt.Color(107, 8, 14));
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(255, 255, 255));
        btnBatal.setText("Batal");
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        lblInfoPeminjaman.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblInfoPeminjaman.setText("ID Peminjaman");
        lblInfoPeminjaman.setToolTipText("");
        lblInfoPeminjaman.setPreferredSize(new java.awt.Dimension(100, 100));

        lblDendaText.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblDendaText.setText("Total Denda");
        lblDendaText.setToolTipText("");
        lblDendaText.setPreferredSize(new java.awt.Dimension(100, 100));

        lblDenda.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblDenda.setText("Rp 0");
        lblDenda.setToolTipText("");
        lblDenda.setPreferredSize(new java.awt.Dimension(100, 100));

        lblRiwayat.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblRiwayat.setText("Riwayat Pengembalian");
        lblRiwayat.setToolTipText("");
        lblRiwayat.setPreferredSize(new java.awt.Dimension(100, 100));

        tblPengembalian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblPengembalian.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPengembalianMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblPengembalian);

        lblLaporanKerusakan.setFont(new java.awt.Font("Sans Serif Collection", 0, 12)); // NOI18N
        lblLaporanKerusakan.setText("Laporan Kerusakan Buku");
        lblLaporanKerusakan.setToolTipText("");
        lblLaporanKerusakan.setPreferredSize(new java.awt.Dimension(100, 100));

        tblLaporanKerusakan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblLaporanKerusakan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblLaporanKerusakanMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblLaporanKerusakan);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblBuku2, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblBuku1, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblInfoAnggota, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNamaAnggota)
                            .addComponent(lblInfoPeminjaman, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIdPeminjaman, javax.swing.GroupLayout.DEFAULT_SIZE, 290, Short.MAX_VALUE)
                            .addComponent(dateTanggalKembali)
                            .addComponent(lblTanggalKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDendaText, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDenda, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnProsesKembali, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(15, 15, 15))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 370, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblLaporanKerusakan, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(231, 231, 231))
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblInfoAnggota, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBuku2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtNamaAnggota, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblInfoPeminjaman, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtIdPeminjaman, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblTanggalKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(dateTanggalKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addComponent(lblDendaText, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDenda, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48)
                        .addComponent(btnProsesKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblBuku1, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(lblRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(lblLaporanKerusakan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(143, 143, 143))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblDetailBukuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDetailBukuMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblDetailBukuMouseClicked

    private void btnProsesKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesKembaliActionPerformed
        prosesKembali();
    }//GEN-LAST:event_btnProsesKembaliActionPerformed

    private void tblPeminjamanAktifMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPeminjamanAktifMouseClicked
        peminjamanAktifDipilih();
    }//GEN-LAST:event_tblPeminjamanAktifMouseClicked

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Batalkan pengembalian dan reset form?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        resetForm();
    }
    }//GEN-LAST:event_btnBatalActionPerformed

    private void tblPengembalianMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPengembalianMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblPengembalianMouseClicked

    private void tblLaporanKerusakanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblLaporanKerusakanMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblLaporanKerusakanMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PengembalianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PengembalianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PengembalianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PengembalianView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PengembalianView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnProsesKembali;
    private javax.swing.JSpinner dateTanggalKembali;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblBuku1;
    private javax.swing.JLabel lblBuku2;
    private javax.swing.JLabel lblDenda;
    private javax.swing.JLabel lblDendaText;
    private javax.swing.JLabel lblInfoAnggota;
    private javax.swing.JLabel lblInfoPeminjaman;
    private javax.swing.JLabel lblLaporanKerusakan;
    private javax.swing.JLabel lblRiwayat;
    private javax.swing.JLabel lblTanggalKembali;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JTable tblDetailBuku;
    private javax.swing.JTable tblLaporanKerusakan;
    private javax.swing.JTable tblPeminjamanAktif;
    private javax.swing.JTable tblPengembalian;
    private javax.swing.JTextField txtIdPeminjaman;
    private javax.swing.JTextField txtNamaAnggota;
    // End of variables declaration//GEN-END:variables
}
