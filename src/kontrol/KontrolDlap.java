/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package kontrol;

import basisdata.LaptopDAO;
import basisdata.ManajerBerkasDAO;
import eksepsi.BasisDataException;
import eksepsi.DataLaptopException;
import eksepsi.InputTidakValidException;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import model.BobotKriteria;
import model.HasilPeringkat;
import model.KomponenLaptop;
import model.LaptopKinerja;
import model.LaptopPortabel;
import model.RiwayatPerangkingan;
import model.StrategiPenilaian;
import model.StrategiSAW;

public class KontrolDlap {

    private final LaptopDAO laptopDAO;
    private final ManajerBerkasDAO berkasDAO;
    private StrategiPenilaian strategiAktif;
    private List<BobotKriteria> daftarBobot;
    private List<HasilPeringkat> hasilTerakhir;
    private String langkahTerakhir;

    public KontrolDlap() {
        this(new LaptopDAO(), new ManajerBerkasDAO(), new StrategiSAW());
    }

    public KontrolDlap(LaptopDAO laptopDAO, ManajerBerkasDAO berkasDAO, StrategiPenilaian strategiAwal) {
        this.laptopDAO = laptopDAO;
        this.berkasDAO = berkasDAO;
        this.strategiAktif = strategiAwal == null ? new StrategiSAW() : strategiAwal;
        this.daftarBobot = new ArrayList<>();
        this.hasilTerakhir = new ArrayList<>();
        this.langkahTerakhir = "Belum ada proses perangkingan yang dijalankan.";
    }

    public void muatKonfigurasiAwal() throws BasisDataException {
        this.daftarBobot = laptopDAO.ambilDaftarBobotKriteria();
    }

    public List<KomponenLaptop> ambilSemuaLaptop() throws BasisDataException {
        return laptopDAO.ambilSemuaLaptop();
    }

    public List<String> ambilDaftarMerekTersedia() throws BasisDataException {
        List<KomponenLaptop> semua = laptopDAO.ambilSemuaLaptop();
        Set<String> merekUnik = new TreeSet<>();
        for (KomponenLaptop laptop : semua) {
            if (laptop.getMerk() != null && !laptop.getMerk().isBlank()) {
                merekUnik.add(laptop.getMerk().trim());
            }
        }
        List<String> hasil = new ArrayList<>();
        hasil.add("Semua Merek");
        hasil.addAll(merekUnik);
        return hasil;
    }

    public List<KomponenLaptop> filterLaptop(String kataKunci, String pilihanMerk) throws BasisDataException {
        List<KomponenLaptop> semua = laptopDAO.ambilSemuaLaptop();
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        String merkFilter = (pilihanMerk == null || pilihanMerk.isBlank()) ? "Semua Merek" : pilihanMerk.trim();

        List<KomponenLaptop> tersaring = new ArrayList<>();
        for (KomponenLaptop item : semua) {
            boolean cocokMerk = "Semua Merek".equalsIgnoreCase(merkFilter)
                    || item.getMerk().equalsIgnoreCase(merkFilter);
            boolean cocokKata = kunci.isEmpty()
                    || item.getKode().toLowerCase().contains(kunci)
                    || item.getNama().toLowerCase().contains(kunci)
                    || item.getMerk().toLowerCase().contains(kunci)
                    || item.getKategoriRekomendasi().toLowerCase().contains(kunci);

            if (cocokMerk && cocokKata) {
                tersaring.add(item);
            }
        }
        return tersaring;
    }

    public void tambahLaptop(
            String kode,
            String nama,
            String merk,
            String tipeKelas,
            double harga,
            double performa,
            double baterai,
            double portabilitas) throws InputTidakValidException, DataLaptopException, BasisDataException {

        validasiDataLaptop(kode, nama, merk, tipeKelas, harga, performa, baterai, portabilitas);

        String kodeBersih = kode.trim().toUpperCase();
        for (KomponenLaptop eksisting : laptopDAO.ambilSemuaLaptop()) {
            if (eksisting.getKode().equalsIgnoreCase(kodeBersih)) {
                throw new DataLaptopException(
                        "Kode laptop '" + kodeBersih + "' sudah dipakai oleh unit lain.",
                        "Gunakan kode unik yang belum terdaftar, misalnya LP-99.");
            }
        }

        String tipeNormal = tipeKelas.trim().toUpperCase();
        KomponenLaptop laptopBaru = rakitLaptop(
                kodeBersih, nama.trim(), merk.trim(), tipeNormal, harga, performa, baterai, portabilitas);
        laptopDAO.tambahLaptop(laptopBaru, tipeNormal);
    }

    public void perbaruiLaptop(
            String kode,
            String nama,
            String merk,
            String tipeKelas,
            double harga,
            double performa,
            double baterai,
            double portabilitas) throws InputTidakValidException, DataLaptopException, BasisDataException {

        validasiDataLaptop(kode, nama, merk, tipeKelas, harga, performa, baterai, portabilitas);

        String kodeBersih = kode.trim().toUpperCase();
        boolean ditemukan = false;
        for (KomponenLaptop eksisting : laptopDAO.ambilSemuaLaptop()) {
            if (eksisting.getKode().equalsIgnoreCase(kodeBersih)) {
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            throw new DataLaptopException(
                    "Data laptop dengan kode '" + kodeBersih + "' tidak ditemukan.",
                    "Pilih baris laptop yang valid pada tabel terlebih dahulu.");
        }

        String tipeNormal = tipeKelas.trim().toUpperCase();
        KomponenLaptop diperbarui = rakitLaptop(
                kodeBersih, nama.trim(), merk.trim(), tipeNormal, harga, performa, baterai, portabilitas);
        laptopDAO.perbaruiLaptop(diperbarui, tipeNormal);
    }

    public void hapusLaptop(String kode) throws InputTidakValidException, DataLaptopException, BasisDataException {
        if (kode == null || kode.isBlank()) {
            throw new InputTidakValidException("Pilih data laptop yang ingin dihapus terlebih dahulu.");
        }

        String kodeBersih = kode.trim().toUpperCase();
        boolean ada = false;
        for (KomponenLaptop item : laptopDAO.ambilSemuaLaptop()) {
            if (item.getKode().equalsIgnoreCase(kodeBersih)) {
                ada = true;
                break;
            }
        }
        if (!ada) {
            throw new DataLaptopException("Laptop dengan kode '" + kodeBersih + "' tidak ada di daftar.");
        }

        laptopDAO.hapusLaptop(kodeBersih);
    }

    public List<BobotKriteria> getDaftarBobot() {
        return daftarBobot;
    }

    public void perbaruiBobotKriteria(Map<String, Double> bobotBaruPerKode)
            throws InputTidakValidException, BasisDataException {

        if (daftarBobot.isEmpty()) {
            muatKonfigurasiAwal();
        }
        if (bobotBaruPerKode == null || bobotBaruPerKode.isEmpty()) {
            throw new InputTidakValidException("Bobot kriteria belum diisi.");
        }

        double totalBobot = 0.0;
        for (Map.Entry<String, Double> entry : bobotBaruPerKode.entrySet()) {
            Double nilai = entry.getValue();
            if (nilai == null || nilai <= 0.0 || nilai > 1.0) {
                throw new InputTidakValidException(
                        "Bobot kriteria '" + entry.getKey() + "' harus lebih dari 0 dan maksimal 1.0.",
                        "Masukkan nilai desimal yang wajar, misalnya 0.25.");
            }
            totalBobot += nilai;
        }

        if (Math.abs(totalBobot - 1.0) > 0.01) {
            throw new InputTidakValidException(
                    String.format("Total seluruh bobot kriteria saat ini %.2f (harus sama dengan 1.00).", totalBobot),
                    "Sesuaikan angka bobot tiap kriteria agar jumlahnya pas 1.00.");
        }

        for (BobotKriteria bk : daftarBobot) {
            String kode = bk.getKriteria().getKode();
            if (bobotBaruPerKode.containsKey(kode)) {
                bk.setBobot(bobotBaruPerKode.get(kode));
            }
        }
        laptopDAO.simpanBobotKriteria(daftarBobot);
    }

    public void setStrategiPenilaian(StrategiPenilaian strategiBaru) throws InputTidakValidException {
        if (strategiBaru == null) {
            throw new InputTidakValidException("Metode penilaian SPK tidak boleh kosong.");
        }
        this.strategiAktif = strategiBaru;
    }

    public String getNamaStrategiAktif() {
        return strategiAktif.getNamaMetode();
    }

    public List<HasilPeringkat> jalankanPerangkingan(String pilihanMerk)
            throws DataLaptopException, BasisDataException {

        if (daftarBobot.isEmpty()) {
            muatKonfigurasiAwal();
        }

        String merkDipakai = (pilihanMerk == null || pilihanMerk.isBlank()) ? "Semua Merek" : pilihanMerk.trim();
        List<KomponenLaptop> kandidat = filterLaptop("", merkDipakai);

        if (kandidat.isEmpty()) {
            throw new DataLaptopException(
                    "Tidak ada data laptop untuk merek '" + merkDipakai + "'.",
                    "Pilih 'Semua Merek' atau tambah data laptop untuk merek tersebut.");
        }

        List<HasilPeringkat> hasil = strategiAktif.hitungPeringkat(kandidat, daftarBobot);
        String langkah = strategiAktif.getLangkahPerhitunganTerakhir();

        this.hasilTerakhir = hasil;
        this.langkahTerakhir = langkah;

        String id = "RWY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        RiwayatPerangkingan riwayat = new RiwayatPerangkingan(
                id, LocalDateTime.now(), strategiAktif.getNamaMetode(), langkah, hasil);
        laptopDAO.simpanRiwayat(riwayat, merkDipakai);

        return hasil;
    }

    public List<HasilPeringkat> getHasilTerakhir() {
        return hasilTerakhir;
    }

    public String getLangkahTerakhir() {
        return langkahTerakhir;
    }

    public List<String> ambilRiwayatPerangkingan() throws BasisDataException {
        return laptopDAO.ambilRingkasanRiwayat();
    }

    public void eksporHasilKeBerkas(File berkasTujuan) throws InputTidakValidException, BasisDataException {
        if (berkasTujuan == null) {
            throw new InputTidakValidException("Lokasi berkas tujuan ekspor belum dipilih.");
        }
        if (hasilTerakhir.isEmpty()) {
            throw new InputTidakValidException(
                    "Belum ada hasil perangkingan yang dapat diekspor.",
                    "Jalankan proses perangkingan terlebih dahulu sebelum mengekspor.");
        }
        berkasDAO.eksporHasilPerangkingan(
                berkasTujuan, strategiAktif.getNamaMetode(), langkahTerakhir, hasilTerakhir);
    }

    public int imporDataLaptopDariBerkas(File berkasCsv)
            throws InputTidakValidException, DataLaptopException, BasisDataException {

        if (berkasCsv == null || !berkasCsv.exists()) {
            throw new InputTidakValidException("Berkas CSV yang dipilih tidak ditemukan.");
        }
        List<KomponenLaptop> dataImpor = berkasDAO.imporLaptopDariCsv(berkasCsv);
        if (dataImpor.isEmpty()) {
            throw new DataLaptopException("Berkas CSV tidak memuat baris data laptop yang valid.");
        }

        int berhasilMasuk = 0;
        for (KomponenLaptop item : dataImpor) {
            String tipe = item instanceof LaptopKinerja ? "KINERJA" : "PORTABEL";
            try {
                tambahLaptop(
                        item.getKode(),
                        item.getNama(),
                        item.getMerk(),
                        tipe,
                        item.getHarga(),
                        nilaiAman(item, "PERFORMA"),
                        nilaiAman(item, "BATERAI"),
                        nilaiAman(item, "PORTABILITAS"));
                berhasilMasuk++;
            } catch (DataLaptopException | InputTidakValidException ex) {
                perbaruiLaptop(
                        item.getKode(),
                        item.getNama(),
                        item.getMerk(),
                        tipe,
                        item.getHarga(),
                        nilaiAman(item, "PERFORMA"),
                        nilaiAman(item, "BATERAI"),
                        nilaiAman(item, "PORTABILITAS"));
                berhasilMasuk++;
            }
        }
        return berhasilMasuk;
    }

    private void validasiDataLaptop(
            String kode,
            String nama,
            String merk,
            String tipeKelas,
            double harga,
            double performa,
            double baterai,
            double portabilitas) throws InputTidakValidException {

        if (kode == null || kode.isBlank()) {
            throw new InputTidakValidException("Kode laptop wajib diisi.");
        }
        if (nama == null || nama.isBlank()) {
            throw new InputTidakValidException("Nama laptop wajib diisi.");
        }
        if (merk == null || merk.isBlank()) {
            throw new InputTidakValidException("Merek laptop wajib diisi.");
        }
        if (tipeKelas == null
                || (!"KINERJA".equalsIgnoreCase(tipeKelas.trim())
                && !"PORTABEL".equalsIgnoreCase(tipeKelas.trim()))) {
            throw new InputTidakValidException(
                    "Tipe kelas laptop harus KINERJA atau PORTABEL.",
                    "Pilih tipe kelas yang tersedia pada formulir.");
        }
        if (harga <= 0) {
            throw new InputTidakValidException("Harga laptop harus lebih besar dari 0 (dalam juta rupiah).");
        }
        validasiSkorRentang(performa, "Performa");
        validasiSkorRentang(baterai, "Baterai");
        validasiSkorRentang(portabilitas, "Portabilitas");
    }

    private void validasiSkorRentang(double skor, String label) throws InputTidakValidException {
        if (skor < 0 || skor > 100) {
            throw new InputTidakValidException(
                    "Skor " + label + " harus berada di antara 0 sampai 100.",
                    "Masukkan angka pada rentang 0 - 100.");
        }
    }

    private KomponenLaptop rakitLaptop(
            String kode,
            String nama,
            String merk,
            String tipeNormal,
            double harga,
            double performa,
            double baterai,
            double portabilitas) {

        Map<String, Double> nilai = new LinkedHashMap<>();
        nilai.put("HARGA", harga);
        nilai.put("PERFORMA", performa);
        nilai.put("BATERAI", baterai);
        nilai.put("PORTABILITAS", portabilitas);

        if ("KINERJA".equals(tipeNormal)) {
            return new LaptopKinerja(kode, nama, merk, harga, nilai);
        }
        return new LaptopPortabel(kode, nama, merk, harga, nilai);
    }

    private double nilaiAman(KomponenLaptop laptop, String kodeKriteria) {
        Double val = laptop.getNilai(kodeKriteria);
        return val == null ? 0.0 : val;
    }
}
