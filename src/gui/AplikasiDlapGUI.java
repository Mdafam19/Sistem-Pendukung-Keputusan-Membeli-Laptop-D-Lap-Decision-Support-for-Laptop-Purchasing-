/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import eksepsi.DlapException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolDlap;
import model.BobotKriteria;
import model.HasilPeringkat;
import model.KomponenLaptop;
import model.StrategiSAW;
import model.StrategiWP;

public class AplikasiDlapGUI extends JFrame {

    private final KontrolDlap kontrol;

    private JTextField txtCari;
    private JComboBox<String> cmbMerek;
    private JComboBox<String> cmbMetode;
    private JTable tabelUtama;
    private DefaultTableModel modelTabelUtama;
    private JLabel lblStatus;

    private JTextArea areaLangkahPerhitungan;
    private JTextArea areaRiwayat;

    private JTextField txtBobotHarga;
    private JTextField txtBobotPerforma;
    private JTextField txtBobotBaterai;
    private JTextField txtBobotPortabilitas;

    private JTextField txtKode;
    private JTextField txtNama;
    private JTextField txtMerkForm;
    private JComboBox<String> cmbTipeKelas;
    private JTextField txtHarga;
    private JTextField txtPerforma;
    private JTextField txtBaterai;
    private JTextField txtPortabilitas;

    public AplikasiDlapGUI(KontrolDlap kontrol) {
        super("D-LAP — Sistem Pendukung Keputusan Pemilihan Laptop");
        this.kontrol = kontrol;
        inisialisasiKomponen();
        muatDataAwalAsync();
    }

    private void inisialisasiKomponen() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelTengah(), BorderLayout.CENTER);
        add(buatStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buatPanelAtas() {
        JPanel panelAtas = new JPanel(new BorderLayout(6, 6));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JPanel barisFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barisFilter.add(new JLabel("Cari:"));
        txtCari = new JTextField(16);
        barisFilter.add(txtCari);

        barisFilter.add(new JLabel("Merek:"));
        cmbMerek = new JComboBox<>(new String[]{"Semua Merek"});
        barisFilter.add(cmbMerek);

        barisFilter.add(new JLabel("Metode:"));
        cmbMetode = new JComboBox<>(new String[]{
            "SAW (Simple Additive Weighting)",
            "WP (Weighted Product)"
        });
        barisFilter.add(cmbMetode);

        JButton btnCari = new JButton("Cari / Filter");
        JButton btnMuatUlang = new JButton("Muat Ulang");
        barisFilter.add(btnCari);
        barisFilter.add(btnMuatUlang);

        JPanel barisAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnHitung = new JButton("Hitung Peringkat");
        JButton btnEkspor = new JButton("Ekspor Hasil CSV");
        JButton btnImpor = new JButton("Impor CSV");
        JButton btnRiwayat = new JButton("Muat Riwayat");
        barisAksi.add(btnHitung);
        barisAksi.add(btnEkspor);
        barisAksi.add(btnImpor);
        barisAksi.add(btnRiwayat);

        panelAtas.add(barisFilter, BorderLayout.NORTH);
        panelAtas.add(barisAksi, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> terapkanFilterAsync());
        txtCari.addActionListener(e -> terapkanFilterAsync());
        cmbMerek.addActionListener(e -> terapkanFilterAsync());
        cmbMetode.addActionListener(e -> gantiMetodeSpk());
        btnMuatUlang.addActionListener(e -> muatDataAwalAsync());
        btnHitung.addActionListener(e -> jalankanPerangkinganAsync());
        btnEkspor.addActionListener(e -> eksporHasilAsync());
        btnImpor.addActionListener(e -> imporDataAsync());
        btnRiwayat.addActionListener(e -> muatRiwayatAsync());

        return panelAtas;
    }

    private JPanel buatPanelTengah() {
        JPanel panelTengah = new JPanel(new BorderLayout(8, 8));
        panelTengah.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        modelTabelUtama = new DefaultTableModel(
                new Object[]{"Kode / Rank", "Merek", "Nama Laptop", "Tipe / Kategori", "Harga (Jt)", "Performa", "Baterai", "Portabilitas / Skor"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelUtama = new JTable(modelTabelUtama);
        tabelUtama.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelUtama);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Daftar Alternatif Laptop / Hasil Perangkingan"));

        JTabbedPane tabBawah = new JTabbedPane();
        tabBawah.addTab("Langkah Perhitungan", buatPanelLangkah());
        tabBawah.addTab("Bobot Kriteria", buatPanelBobot());
        tabBawah.addTab("Kelola Data Laptop (CRUD)", buatPanelFormCrud());
        tabBawah.addTab("Riwayat Perangkingan", buatPanelRiwayat());

        panelTengah.add(scrollTabel, BorderLayout.CENTER);
        panelTengah.add(tabBawah, BorderLayout.SOUTH);
        tabBawah.setPreferredSize(new java.awt.Dimension(1040, 260));

        return panelTengah;
    }

    private JPanel buatPanelLangkah() {
        JPanel panel = new JPanel(new BorderLayout());
        areaLangkahPerhitungan = new JTextArea(8, 80);
        areaLangkahPerhitungan.setEditable(false);
        panel.add(new JScrollPane(areaLangkahPerhitungan), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelBobot() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel grid = new JPanel(new GridLayout(2, 4, 8, 8));
        txtBobotHarga = new JTextField("0.25");
        txtBobotPerforma = new JTextField("0.35");
        txtBobotBaterai = new JTextField("0.20");
        txtBobotPortabilitas = new JTextField("0.20");

        grid.add(new JLabel("Bobot HARGA (COST):"));
        grid.add(txtBobotHarga);
        grid.add(new JLabel("Bobot PERFORMA (BENEFIT):"));
        grid.add(txtBobotPerforma);
        grid.add(new JLabel("Bobot BATERAI (BENEFIT):"));
        grid.add(txtBobotBaterai);
        grid.add(new JLabel("Bobot PORTABILITAS (BENEFIT):"));
        grid.add(txtBobotPortabilitas);

        JButton btnSimpanBobot = new JButton("Simpan Bobot Kriteria");
        btnSimpanBobot.addActionListener(e -> simpanBobotAsync());

        panel.add(grid, BorderLayout.CENTER);
        panel.add(btnSimpanBobot, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelFormCrud() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formGrid = new JPanel(new GridLayout(2, 8, 6, 6));
        txtKode = new JTextField();
        txtNama = new JTextField();
        txtMerkForm = new JTextField();
        cmbTipeKelas = new JComboBox<>(new String[]{"KINERJA", "PORTABEL"});
        txtHarga = new JTextField();
        txtPerforma = new JTextField();
        txtBaterai = new JTextField();
        txtPortabilitas = new JTextField();

        formGrid.add(new JLabel("Kode"));
        formGrid.add(txtKode);
        formGrid.add(new JLabel("Nama"));
        formGrid.add(txtNama);
        formGrid.add(new JLabel("Merek"));
        formGrid.add(txtMerkForm);
        formGrid.add(new JLabel("Tipe"));
        formGrid.add(cmbTipeKelas);

        formGrid.add(new JLabel("Harga (Jt)"));
        formGrid.add(txtHarga);
        formGrid.add(new JLabel("Performa"));
        formGrid.add(txtPerforma);
        formGrid.add(new JLabel("Baterai"));
        formGrid.add(txtBaterai);
        formGrid.add(new JLabel("Portabilitas"));
        formGrid.add(txtPortabilitas);

        JPanel tombolCrud = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan Form");

        tombolCrud.add(btnTambah);
        tombolCrud.add(btnUbah);
        tombolCrud.add(btnHapus);
        tombolCrud.add(btnBersihkan);

        btnTambah.addActionListener(e -> tambahLaptopAsync());
        btnUbah.addActionListener(e -> ubahLaptopAsync());
        btnHapus.addActionListener(e -> hapusLaptopAsync());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        panel.add(formGrid, BorderLayout.CENTER);
        panel.add(tombolCrud, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new BorderLayout());
        areaRiwayat = new JTextArea(8, 80);
        areaRiwayat.setEditable(false);
        panel.add(new JScrollPane(areaRiwayat), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, java.awt.Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        lblStatus = new JLabel("Siap.");
        statusPanel.add(lblStatus, BorderLayout.WEST);
        return statusPanel;
    }

    private void muatDataAwalAsync() {
        lblStatus.setText("Memuat data laptop dan konfigurasi kriteria dari MySQL...");
        new SwingWorker<Void, Void>() {
            private List<KomponenLaptop> daftarLaptop;
            private List<String> daftarMerek;
            private List<BobotKriteria> daftarBobot;
            private DlapException errorDlap;

            @Override
            protected Void doInBackground() {
                try {
                    kontrol.muatKonfigurasiAwal();
                    daftarBobot = kontrol.getDaftarBobot();
                    daftarMerek = kontrol.ambilDaftarMerekTersedia();
                    daftarLaptop = kontrol.ambilSemuaLaptop();
                } catch (DlapException ex) {
                    errorDlap = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal memuat data awal.");
                    return;
                }
                perbaruiDropdownMerek(daftarMerek);
                tampilkanLaptopKeTabel(daftarLaptop);
                isiFieldBobot(daftarBobot);
                lblStatus.setText("Total laptop tersedia: " + daftarLaptop.size()
                        + " | Metode aktif: " + kontrol.getNamaStrategiAktif());
            }
        }.execute();
    }

    private void terapkanFilterAsync() {
        String kata = txtCari.getText();
        String merek = (String) cmbMerek.getSelectedItem();
        lblStatus.setText("Menyaring data laptop...");

        new SwingWorker<List<KomponenLaptop>, Void>() {
            private DlapException errorDlap;

            @Override
            protected List<KomponenLaptop> doInBackground() {
                try {
                    return kontrol.filterLaptop(kata, merek);
                } catch (DlapException ex) {
                    errorDlap = ex;
                    return List.of();
                }
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal menyaring data.");
                    return;
                }
                tampilkanLaptopKeTabel(getResultAman());
                lblStatus.setText("Menampilkan " + modelTabelUtama.getRowCount()
                        + " laptop (Merek: " + merek + ")");
            }

            private List<KomponenLaptop> getResultAman() {
                try {
                    return get();
                } catch (Exception ex) {
                    return List.of();
                }
            }
        }.execute();
    }

    private void gantiMetodeSpk() {
        try {
            int idx = cmbMetode.getSelectedIndex();
            if (idx == 1) {
                kontrol.setStrategiPenilaian(new StrategiWP());
            } else {
                kontrol.setStrategiPenilaian(new StrategiSAW());
            }
            lblStatus.setText("Metode SPK diubah ke: " + kontrol.getNamaStrategiAktif());
        } catch (DlapException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void jalankanPerangkinganAsync() {
        String merek = (String) cmbMerek.getSelectedItem();
        lblStatus.setText("Menghitung peringkat dengan " + kontrol.getNamaStrategiAktif() + "...");

        new SwingWorker<List<HasilPeringkat>, Void>() {
            private DlapException errorDlap;

            @Override
            protected List<HasilPeringkat> doInBackground() {
                try {
                    return kontrol.jalankanPerangkingan(merek);
                } catch (DlapException ex) {
                    errorDlap = ex;
                    return List.of();
                }
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Perangkingan dibatalkan.");
                    return;
                }
                List<HasilPeringkat> hasil = hasilAman();
                tampilkanHasilKeTabel(hasil);
                areaLangkahPerhitungan.setText(kontrol.getLangkahTerakhir());
                lblStatus.setText("Selesai merangking " + hasil.size()
                        + " laptop (" + kontrol.getNamaStrategiAktif() + "). Riwayat tersimpan.");
            }

            private List<HasilPeringkat> hasilAman() {
                try {
                    return get();
                } catch (Exception ex) {
                    return List.of();
                }
            }
        }.execute();
    }

    private void simpanBobotAsync() {
        Map<String, Double> bobotMap = new LinkedHashMap<>();
        try {
            bobotMap.put("HARGA", parseDoubleInput(txtBobotHarga.getText(), "Bobot Harga"));
            bobotMap.put("PERFORMA", parseDoubleInput(txtBobotPerforma.getText(), "Bobot Performa"));
            bobotMap.put("BATERAI", parseDoubleInput(txtBobotBaterai.getText(), "Bobot Baterai"));
            bobotMap.put("PORTABILITAS", parseDoubleInput(txtBobotPortabilitas.getText(), "Bobot Portabilitas"));
        } catch (DlapException ex) {
            tampilkanKesalahan(ex);
            return;
        }

        lblStatus.setText("Menyimpan bobot kriteria ke MySQL...");
        new SwingWorker<Void, Void>() {
            private DlapException errorDlap;

            @Override
            protected Void doInBackground() {
                try {
                    kontrol.perbaruiBobotKriteria(bobotMap);
                } catch (DlapException ex) {
                    errorDlap = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal menyimpan bobot.");
                    return;
                }
                lblStatus.setText("Bobot kriteria berhasil diperbarui dan disimpan ke MySQL.");
                JOptionPane.showMessageDialog(AplikasiDlapGUI.this,
                        "Bobot kriteria berhasil disimpan.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
            }
        }.execute();
    }

    private void tambahLaptopAsync() {
        try {
            String kode = txtKode.getText();
            String nama = txtNama.getText();
            String merk = txtMerkForm.getText();
            String tipe = (String) cmbTipeKelas.getSelectedItem();
            double harga = parseDoubleInput(txtHarga.getText(), "Harga");
            double performa = parseDoubleInput(txtPerforma.getText(), "Skor Performa");
            double baterai = parseDoubleInput(txtBaterai.getText(), "Skor Baterai");
            double portabilitas = parseDoubleInput(txtPortabilitas.getText(), "Skor Portabilitas");

            lblStatus.setText("Menyimpan data laptop baru...");
            new SwingWorker<Void, Void>() {
                private DlapException errorDlap;

                @Override
                protected Void doInBackground() {
                    try {
                        kontrol.tambahLaptop(kode, nama, merk, tipe, harga, performa, baterai, portabilitas);
                    } catch (DlapException ex) {
                        errorDlap = ex;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (errorDlap != null) {
                        tampilkanKesalahan(errorDlap);
                        lblStatus.setText("Gagal menambah laptop.");
                        return;
                    }
                    bersihkanForm();
                    muatDataAwalAsync();
                    lblStatus.setText("Data laptop baru berhasil ditambahkan.");
                }
            }.execute();
        } catch (DlapException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void ubahLaptopAsync() {
        try {
            String kode = txtKode.getText();
            String nama = txtNama.getText();
            String merk = txtMerkForm.getText();
            String tipe = (String) cmbTipeKelas.getSelectedItem();
            double harga = parseDoubleInput(txtHarga.getText(), "Harga");
            double performa = parseDoubleInput(txtPerforma.getText(), "Skor Performa");
            double baterai = parseDoubleInput(txtBaterai.getText(), "Skor Baterai");
            double portabilitas = parseDoubleInput(txtPortabilitas.getText(), "Skor Portabilitas");

            lblStatus.setText("Memperbarui data laptop...");
            new SwingWorker<Void, Void>() {
                private DlapException errorDlap;

                @Override
                protected Void doInBackground() {
                    try {
                        kontrol.perbaruiLaptop(kode, nama, merk, tipe, harga, performa, baterai, portabilitas);
                    } catch (DlapException ex) {
                        errorDlap = ex;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (errorDlap != null) {
                        tampilkanKesalahan(errorDlap);
                        lblStatus.setText("Gagal mengubah data laptop.");
                        return;
                    }
                    muatDataAwalAsync();
                    lblStatus.setText("Data laptop " + kode + " berhasil diperbarui.");
                }
            }.execute();
        } catch (DlapException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void hapusLaptopAsync() {
        String kode = txtKode.getText();
        if (kode == null || kode.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris laptop pada tabel terlebih dahulu.",
                    "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus data laptop dengan kode '" + kode + "'?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        lblStatus.setText("Menghapus data laptop " + kode + "...");
        new SwingWorker<Void, Void>() {
            private DlapException errorDlap;

            @Override
            protected Void doInBackground() {
                try {
                    kontrol.hapusLaptop(kode);
                } catch (DlapException ex) {
                    errorDlap = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal menghapus data laptop.");
                    return;
                }
                bersihkanForm();
                muatDataAwalAsync();
                lblStatus.setText("Data laptop " + kode + " berhasil dihapus.");
            }
        }.execute();
    }

    private void eksporHasilAsync() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("hasil_perangkingan_dlap.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File target = chooser.getSelectedFile();
        lblStatus.setText("Mengekspor hasil perangkingan ke berkas...");
        new SwingWorker<Void, Void>() {
            private DlapException errorDlap;

            @Override
            protected Void doInBackground() {
                try {
                    kontrol.eksporHasilKeBerkas(target);
                } catch (DlapException ex) {
                    errorDlap = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal mengekspor hasil.");
                    return;
                }
                lblStatus.setText("Hasil berhasil diekspor ke: " + target.getName());
                JOptionPane.showMessageDialog(AplikasiDlapGUI.this,
                        "Hasil perangkingan berhasil disimpan ke:\n" + target.getAbsolutePath(),
                        "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
            }
        }.execute();
    }

    private void imporDataAsync() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File sumber = chooser.getSelectedFile();
        lblStatus.setText("Mengimpor data laptop dari CSV...");
        new SwingWorker<Integer, Void>() {
            private DlapException errorDlap;

            @Override
            protected Integer doInBackground() {
                try {
                    return kontrol.imporDataLaptopDariBerkas(sumber);
                } catch (DlapException ex) {
                    errorDlap = ex;
                    return 0;
                }
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal mengimpor CSV.");
                    return;
                }
                muatDataAwalAsync();
                lblStatus.setText("Impor CSV selesai.");
            }
        }.execute();
    }

    private void muatRiwayatAsync() {
        lblStatus.setText("Memuat riwayat perangkingan dari MySQL...");
        new SwingWorker<List<String>, Void>() {
            private DlapException errorDlap;

            @Override
            protected List<String> doInBackground() {
                try {
                    return kontrol.ambilRiwayatPerangkingan();
                } catch (DlapException ex) {
                    errorDlap = ex;
                    return List.of();
                }
            }

            @Override
            protected void done() {
                if (errorDlap != null) {
                    tampilkanKesalahan(errorDlap);
                    lblStatus.setText("Gagal memuat riwayat.");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                try {
                    for (String item : get()) {
                        sb.append(item).append("\n----------------------------------------\n");
                    }
                } catch (Exception ex) {
                    sb.append("Tidak dapat menampilkan riwayat.");
                }
                areaRiwayat.setText(sb.toString());
                lblStatus.setText("Riwayat perangkingan diperbarui.");
            }
        }.execute();
    }

    private void tampilkanLaptopKeTabel(List<KomponenLaptop> daftar) {
        modelTabelUtama.setRowCount(0);
        for (KomponenLaptop lap : daftar) {
            modelTabelUtama.addRow(new Object[]{
                lap.getKode(),
                lap.getMerk(),
                lap.getNama(),
                lap.getKategoriRekomendasi(),
                String.format("%.1f", lap.getHarga()),
                String.format("%.0f", nilaiAman(lap, "PERFORMA")),
                String.format("%.0f", nilaiAman(lap, "BATERAI")),
                String.format("%.0f", nilaiAman(lap, "PORTABILITAS"))
            });
        }
    }

    private void tampilkanHasilKeTabel(List<HasilPeringkat> hasil) {
        modelTabelUtama.setRowCount(0);
        for (HasilPeringkat h : hasil) {
            KomponenLaptop lap = h.getAlternatif();
            modelTabelUtama.addRow(new Object[]{
                "#" + h.getPeringkat() + " (" + lap.getKode() + ")",
                lap.getMerk(),
                lap.getNama(),
                lap.getKategoriRekomendasi(),
                String.format("%.1f", lap.getHarga()),
                String.format("%.0f", nilaiAman(lap, "PERFORMA")),
                String.format("%.0f", nilaiAman(lap, "BATERAI")),
                String.format("%.4f", h.getSkorAkhir())
            });
        }
    }

    private void perbaruiDropdownMerek(List<String> daftarMerek) {
        String pilihanSebelumnya = (String) cmbMerek.getSelectedItem();
        cmbMerek.removeAllItems();
        for (String m : daftarMerek) {
            cmbMerek.addItem(m);
        }
        if (pilihanSebelumnya != null) {
            cmbMerek.setSelectedItem(pilihanSebelumnya);
        }
    }

    private void isiFieldBobot(List<BobotKriteria> daftarBobot) {
        for (BobotKriteria bk : daftarBobot) {
            String kode = bk.getKriteria().getKode();
            String nilaiStr = String.valueOf(bk.getBobot());
            if ("HARGA".equalsIgnoreCase(kode)) {
                txtBobotHarga.setText(nilaiStr);
            } else if ("PERFORMA".equalsIgnoreCase(kode)) {
                txtBobotPerforma.setText(nilaiStr);
            } else if ("BATERAI".equalsIgnoreCase(kode)) {
                txtBobotBaterai.setText(nilaiStr);
            } else if ("PORTABILITAS".equalsIgnoreCase(kode)) {
                txtBobotPortabilitas.setText(nilaiStr);
            }
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tabelUtama.getSelectedRow();
        if (baris < 0) {
            return;
        }
        String kodeKolom = String.valueOf(modelTabelUtama.getValueAt(baris, 0));
        if (kodeKolom.contains("(") && kodeKolom.endsWith(")")) {
            kodeKolom = kodeKolom.substring(kodeKolom.indexOf('(') + 1, kodeKolom.length() - 1);
        }
        txtKode.setText(kodeKolom);
        txtMerkForm.setText(String.valueOf(modelTabelUtama.getValueAt(baris, 1)));
        txtNama.setText(String.valueOf(modelTabelUtama.getValueAt(baris, 2)));
        txtHarga.setText(String.valueOf(modelTabelUtama.getValueAt(baris, 4)));
        txtPerforma.setText(String.valueOf(modelTabelUtama.getValueAt(baris, 5)));
        txtBaterai.setText(String.valueOf(modelTabelUtama.getValueAt(baris, 6)));
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtMerkForm.setText("");
        txtHarga.setText("");
        txtPerforma.setText("");
        txtBaterai.setText("");
        txtPortabilitas.setText("");
        tabelUtama.clearSelection();
    }

    private double parseDoubleInput(String teks, String label) throws DlapException {
        try {
            return Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException ex) {
            throw new eksepsi.InputTidakValidException(
                    "Nilai '" + label + "' harus berupa angka yang valid.",
                    "Periksa kembali isian angka pada kolom " + label + ".");
        }
    }

    private double nilaiAman(KomponenLaptop lap, String kodeKriteria) {
        Double val = lap.getNilai(kodeKriteria);
        return val == null ? 0.0 : val;
    }

    private void tampilkanKesalahan(DlapException ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getPesanLengkap(),
                "Pemberitahuan",
                JOptionPane.WARNING_MESSAGE);
    }
}
