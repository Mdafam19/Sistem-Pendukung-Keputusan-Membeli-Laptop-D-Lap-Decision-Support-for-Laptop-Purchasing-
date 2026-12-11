package kontrol;

import basisdata.LaptopDAO;
import basisdata.ManajerBerkasDAO;
import eksepsi.BasisDataException;
import eksepsi.DataLaptopException;
import eksepsi.InputTidakValidException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.BobotKriteria;
import model.JenisKriteria;
import model.KomponenLaptop;
import model.Kriteria;
import model.RiwayatPerangkingan;
import model.StrategiSAW;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class KontrolDlapTest {

    private StubLaptopDAO stubDao;
    private KontrolDlap kontrol;

    static class StubLaptopDAO extends LaptopDAO {
        private final List<KomponenLaptop> data = new ArrayList<>();
        private final List<BobotKriteria> bobot = new ArrayList<>();

        StubLaptopDAO() {
            bobot.add(new BobotKriteria(new Kriteria("HARGA", "Harga", JenisKriteria.COST, "Jt"), 0.25));
            bobot.add(new BobotKriteria(new Kriteria("PERFORMA", "Performa", JenisKriteria.BENEFIT, "Poin"), 0.35));
            bobot.add(new BobotKriteria(new Kriteria("BATERAI", "Baterai", JenisKriteria.BENEFIT, "Poin"), 0.20));
            bobot.add(new BobotKriteria(new Kriteria("PORTABILITAS", "Portabilitas", JenisKriteria.BENEFIT, "Poin"), 0.20));
        }

        @Override
        public List<KomponenLaptop> ambilSemuaLaptop() {
            return new ArrayList<>(data);
        }

        @Override
        public void tambahLaptop(KomponenLaptop laptop, String tipeKelas) {
            data.add(laptop);
        }

        @Override
        public List<BobotKriteria> ambilDaftarBobotKriteria() {
            return bobot;
        }

        @Override
        public void simpanBobotKriteria(List<BobotKriteria> daftarBobot) {
            // Tidak perlu menulis ke MySQL saat unit test
        }

        @Override
        public void simpanRiwayat(RiwayatPerangkingan riwayat, String filterMerk) {
            // Tidak perlu menulis ke MySQL saat unit test
        }
    }

    @Before
    public void siapkanKontrol() throws BasisDataException {
        stubDao = new StubLaptopDAO();
        kontrol = new KontrolDlap(stubDao, new ManajerBerkasDAO(), new StrategiSAW());
        kontrol.muatKonfigurasiAwal();
    }

    @Test
    public void skorTepatBatasNolDanSeratusDiterima() throws Exception {
        kontrol.tambahLaptop("LP-10", "Laptop Batas", "ASUS", "PORTABEL", 7.5, 0.0, 100.0, 50.0);
        assertEquals(1, kontrol.ambilSemuaLaptop().size());
    }

    @Test(expected = InputTidakValidException.class)
    public void skorMelebihiSeratusDitolak() throws Exception {
        kontrol.tambahLaptop("LP-11", "Laptop Invalid", "ASUS", "KINERJA", 15.0, 100.1, 80.0, 75.0);
    }

    @Test(expected = DataLaptopException.class)
    public void kodeLaptopDuplikatDitolak() throws Exception {
        kontrol.tambahLaptop("LP-20", "Lenovo Slim", "Lenovo", "PORTABEL", 8.5, 70.0, 85.0, 88.0);
        kontrol.tambahLaptop("lp-20", "Lenovo Lain", "Lenovo", "KINERJA", 18.0, 88.0, 72.0, 70.0);
    }

    @Test(expected = InputTidakValidException.class)
    public void totalBobotTidakSatuDitolak() throws Exception {
        Map<String, Double> bobotSalah = new LinkedHashMap<>();
        bobotSalah.put("HARGA", 0.50);
        bobotSalah.put("PERFORMA", 0.50);
        bobotSalah.put("BATERAI", 0.20);
        bobotSalah.put("PORTABILITAS", 0.20);

        kontrol.perbaruiBobotKriteria(bobotSalah);
    }

    @Test
    public void filterBerdasarkanMerekMengembalikanUnitYangCocok() throws Exception {
        kontrol.tambahLaptop("LP-31", "ASUS ROG", "ASUS", "KINERJA", 24.0, 92.0, 78.0, 84.0);
        kontrol.tambahLaptop("LP-32", "Lenovo Legion", "Lenovo", "KINERJA", 22.0, 90.0, 72.0, 68.0);
        kontrol.tambahLaptop("LP-33", "ASUS Vivobook", "ASUS", "PORTABEL", 7.0, 64.0, 85.0, 90.0);

        List<KomponenLaptop> hasilAsus = kontrol.filterLaptop("", "ASUS");

        assertEquals(2, hasilAsus.size());
        assertTrue(hasilAsus.stream().allMatch(l -> "ASUS".equalsIgnoreCase(l.getMerk())));
    }
}