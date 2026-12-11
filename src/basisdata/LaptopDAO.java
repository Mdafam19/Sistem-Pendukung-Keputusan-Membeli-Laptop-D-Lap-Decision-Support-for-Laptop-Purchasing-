/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package basisdata;

import eksepsi.BasisDataException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.BobotKriteria;
import model.HasilPeringkat;
import model.JenisKriteria;
import model.KomponenLaptop;
import model.Kriteria;
import model.LaptopKinerja;
import model.LaptopPortabel;
import model.RiwayatPerangkingan;

public class LaptopDAO {

    public List<KomponenLaptop> ambilSemuaLaptop() throws BasisDataException {
        String sql = "SELECT kode, nama, merk, tipe_kelas, harga, skor_performa, skor_baterai, skor_portabilitas "
                + "FROM laptop ORDER BY kode ASC";
        List<KomponenLaptop> hasil = new ArrayList<>();

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(petakanLaptop(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new BasisDataException("Gagal mengambil daftar laptop dari MySQL.", e);
        }
    }

    public void tambahLaptop(KomponenLaptop laptop, String tipeKelas) throws BasisDataException {
        String sql = "INSERT INTO laptop (kode, nama, merk, tipe_kelas, harga, skor_performa, skor_baterai, skor_portabilitas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, laptop.getKode());
            ps.setString(2, laptop.getNama());
            ps.setString(3, laptop.getMerk());
            ps.setString(4, tipeKelas);
            ps.setDouble(5, laptop.getHarga());
            ps.setDouble(6, nilaiAman(laptop, "PERFORMA"));
            ps.setDouble(7, nilaiAman(laptop, "BATERAI"));
            ps.setDouble(8, nilaiAman(laptop, "PORTABILITAS"));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BasisDataException("Gagal menyimpan data laptop baru ke MySQL.", e);
        }
    }

    public void perbaruiLaptop(KomponenLaptop laptop, String tipeKelas) throws BasisDataException {
        String sql = "UPDATE laptop SET nama = ?, merk = ?, tipe_kelas = ?, harga = ?, "
                + "skor_performa = ?, skor_baterai = ?, skor_portabilitas = ? WHERE kode = ?";

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, laptop.getNama());
            ps.setString(2, laptop.getMerk());
            ps.setString(3, tipeKelas);
            ps.setDouble(4, laptop.getHarga());
            ps.setDouble(5, nilaiAman(laptop, "PERFORMA"));
            ps.setDouble(6, nilaiAman(laptop, "BATERAI"));
            ps.setDouble(7, nilaiAman(laptop, "PORTABILITAS"));
            ps.setString(8, laptop.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BasisDataException("Gagal memperbarui data laptop di MySQL.", e);
        }
    }

    public void hapusLaptop(String kode) throws BasisDataException {
        String sql = "DELETE FROM laptop WHERE kode = ?";

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BasisDataException("Gagal menghapus data laptop dari MySQL.", e);
        }
    }

    public List<BobotKriteria> ambilDaftarBobotKriteria() throws BasisDataException {
        String sql = "SELECT kode, nama, jenis, satuan, bobot FROM kriteria ORDER BY kode ASC";
        List<BobotKriteria> daftar = new ArrayList<>();

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Kriteria k = new Kriteria(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        JenisKriteria.valueOf(rs.getString("jenis")),
                        rs.getString("satuan"));
                daftar.add(new BobotKriteria(k, rs.getDouble("bobot")));
            }
            return daftar;
        } catch (SQLException e) {
            throw new BasisDataException("Gagal memuat kriteria dan bobot dari MySQL.", e);
        }
    }

    public void simpanBobotKriteria(List<BobotKriteria> daftarBobot) throws BasisDataException {
        String sql = "UPDATE kriteria SET bobot = ? WHERE kode = ?";

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (BobotKriteria bk : daftarBobot) {
                ps.setDouble(1, bk.getBobot());
                ps.setString(2, bk.getKriteria().getKode());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new BasisDataException("Gagal menyimpan perubahan bobot kriteria ke MySQL.", e);
        }
    }

    public void simpanRiwayat(RiwayatPerangkingan riwayat, String filterMerk) throws BasisDataException {
        String sql = "INSERT INTO riwayat_perangkingan "
                + "(id_riwayat, waktu_proses, nama_metode, filter_merk, ringkasan_langkah, ringkasan_hasil) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        StringBuilder ringkasanHasil = new StringBuilder();
        for (HasilPeringkat h : riwayat.getDaftarHasil()) {
            ringkasanHasil.append(String.format("#%d %s (%s) - Skor %.4f%n",
                    h.getPeringkat(),
                    h.getAlternatif().getNama(),
                    h.getAlternatif().getMerk(),
                    h.getSkorAkhir()));
        }

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, riwayat.getIdRiwayat());
            ps.setString(2, riwayat.getWaktuProses().toString());
            ps.setString(3, riwayat.getNamaMetode());
            ps.setString(4, filterMerk);
            ps.setString(5, riwayat.getRingkasanLangkah());
            ps.setString(6, ringkasanHasil.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BasisDataException("Gagal menyimpan riwayat perangkingan ke MySQL.", e);
        }
    }

    public List<String> ambilRingkasanRiwayat() throws BasisDataException {
        String sql = "SELECT id_riwayat, waktu_proses, nama_metode, filter_merk, ringkasan_hasil "
                + "FROM riwayat_perangkingan ORDER BY waktu_proses DESC";
        List<String> list = new ArrayList<>();

        try (Connection conn = KoneksiBasisData.ambilKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(String.format("[%s] %s | Merek: %s%n%s",
                        rs.getString("waktu_proses"),
                        rs.getString("nama_metode"),
                        rs.getString("filter_merk"),
                        rs.getString("ringkasan_hasil")));
            }
            return list;
        } catch (SQLException e) {
            throw new BasisDataException("Gagal mengambil riwayat perangkingan dari MySQL.", e);
        }
    }

    private KomponenLaptop petakanLaptop(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String merk = rs.getString("merk");
        String tipeKelas = rs.getString("tipe_kelas");
        double harga = rs.getDouble("harga");

        Map<String, Double> nilai = new LinkedHashMap<>();
        nilai.put("HARGA", harga);
        nilai.put("PERFORMA", rs.getDouble("skor_performa"));
        nilai.put("BATERAI", rs.getDouble("skor_baterai"));
        nilai.put("PORTABILITAS", rs.getDouble("skor_portabilitas"));

        if ("KINERJA".equalsIgnoreCase(tipeKelas)) {
            return new LaptopKinerja(kode, nama, merk, harga, nilai);
        }
        return new LaptopPortabel(kode, nama, merk, harga, nilai);
    }

    private double nilaiAman(KomponenLaptop laptop, String kodeKriteria) {
        Double val = laptop.getNilai(kodeKriteria);
        return val == null ? 0.0 : val;
    }
}