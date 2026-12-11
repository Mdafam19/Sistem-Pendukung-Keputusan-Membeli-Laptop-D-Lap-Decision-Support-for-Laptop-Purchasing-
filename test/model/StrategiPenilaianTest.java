package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;
import org.junit.Test;

public class StrategiPenilaianTest {

    private List<BobotKriteria> buatDaftarBobotStandar() {
        Kriteria harga = new Kriteria("HARGA", "Harga Laptop", JenisKriteria.COST, "Juta Rp");
        Kriteria performa = new Kriteria("PERFORMA", "Skor Performa", JenisKriteria.BENEFIT, "Poin");
        Kriteria baterai = new Kriteria("BATERAI", "Daya Tahan Baterai", JenisKriteria.BENEFIT, "Poin");
        Kriteria portabilitas = new Kriteria("PORTABILITAS", "Portabilitas", JenisKriteria.BENEFIT, "Poin");

        return List.of(
                new BobotKriteria(harga, 0.25),
                new BobotKriteria(performa, 0.35),
                new BobotKriteria(baterai, 0.20),
                new BobotKriteria(portabilitas, 0.20));
    }

    private KomponenLaptop buatLaptop(
            String kode, String nama, String merk, boolean kinerja,
            double harga, double performa, double baterai, double portabilitas) {
        Map<String, Double> nilai = new LinkedHashMap<>();
        nilai.put("HARGA", harga);
        nilai.put("PERFORMA", performa);
        nilai.put("BATERAI", baterai);
        nilai.put("PORTABILITAS", portabilitas);

        if (kinerja) {
            return new LaptopKinerja(kode, nama, merk, harga, nilai);
        }
        return new LaptopPortabel(kode, nama, merk, harga, nilai);
    }

    @Test
    public void sawMengutamakanCostRendahDanBenefitTinggi() {
        StrategiSAW saw = new StrategiSAW();
        List<BobotKriteria> bobot = buatDaftarBobotStandar();
        KomponenLaptop hematKencang = buatLaptop("LP-A", "Laptop Hemat", "ASUS", true, 10.0, 90.0, 85.0, 85.0);
        KomponenLaptop mahalStandar = buatLaptop("LP-B", "Laptop Mahal", "Dell", true, 20.0, 70.0, 70.0, 70.0);

        List<HasilPeringkat> hasil = saw.hitungPeringkat(List.of(mahalStandar, hematKencang), bobot);

        assertEquals(2, hasil.size());
        assertEquals("LP-A", hasil.get(0).getAlternatif().getKode());
        assertEquals(1, hasil.get(0).getPeringkat());
        assertTrue(hasil.get(0).getSkorAkhir() > hasil.get(1).getSkorAkhir());
        assertTrue(saw.getLangkahPerhitunganTerakhir().contains("Langkah Perhitungan SAW"));
    }

    @Test
    public void wpMenghasilkanTotalVektorVSamaDenganSatu() {
        StrategiWP wp = new StrategiWP();
        List<BobotKriteria> bobot = buatDaftarBobotStandar();
        KomponenLaptop lap1 = buatLaptop("LP-1", "Vivobook", "ASUS", false, 8.0, 68.0, 88.0, 90.0);
        KomponenLaptop lap2 = buatLaptop("LP-2", "Legion", "Lenovo", true, 22.0, 92.0, 72.0, 68.0);
        KomponenLaptop lap3 = buatLaptop("LP-3", "MacBook Air", "Apple", false, 16.0, 85.0, 95.0, 93.0);

        List<HasilPeringkat> hasil = wp.hitungPeringkat(List.of(lap1, lap2, lap3), bobot);
        double totalV = hasil.stream().mapToDouble(HasilPeringkat::getSkorAkhir).sum();

        assertEquals(1.0, totalV, 0.0001);
        assertEquals(1, hasil.get(0).getPeringkat());
        assertEquals(3, hasil.get(2).getPeringkat());
    }

    @Test
    public void sawMenanganiNilaiBatasNolPadaKriteriaCost() {
        StrategiSAW saw = new StrategiSAW();
        List<BobotKriteria> bobot = buatDaftarBobotStandar();
        KomponenLaptop hargaNol = buatLaptop("LP-0", "Promo Nol", "Acer", false, 0.0, 75.0, 80.0, 80.0);
        KomponenLaptop normal = buatLaptop("LP-1", "Normal", "Acer", false, 10.0, 75.0, 80.0, 80.0);

        List<HasilPeringkat> hasil = saw.hitungPeringkat(List.of(hargaNol, normal), bobot);

        for (HasilPeringkat item : hasil) {
            assertFalse(Double.isNaN(item.getSkorAkhir()));
            assertFalse(Double.isInfinite(item.getSkorAkhir()));
        }
    }
}