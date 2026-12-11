/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Atribusi AI: Kelas StrategiWP disusun dengan bantuan AI (Gemini) untuk
 * mengimplementasikan perhitungan metode WP (Weighted Product) dengan pangkat
 * positif untuk BENEFIT, pangkat negatif untuk COST, serta catatan langkahnya.
 */
package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Alasan penggunaan pattern Strategy pada StrategiWP:
 * Metode WP menghitung vektor S melalui perkalian nilai kriteria yang dipangkatkan
 * bobot ternormalisasi (positif untuk benefit, negatif untuk cost) lalu membaginya
 * dengan jumlah seluruh vektor S untuk memperoleh vektor V. Menyediakan WP berdampingan
 * dengan SAW lewat Strategy membuat pengguna bisa membandingkan hasil antar-metode
 * secara fleksibel. Arsitektur ini juga menjaga kode utama tetap bersih karena setiap
 * rumus metode terisolasi di kelasnya masing-masing.
 *
 * Kemungkinan nyata penggunaan:
 * 1. Pengguna yang ingin memberi penalti proporsional pada kriteria biaya seperti harga
 *    atau konsumsi daya tanpa sekadar membagi rasio linear.
 * 2. Mahasiswa atau analis yang ingin menguji konsistensi peringkat laptop antara metode
 *    penjumlahan terbobot (SAW) dan perkalian terbobot (WP).
 */
public class StrategiWP implements StrategiPenilaian {

    private String langkahTerakhir = "Belum ada perhitungan WP yang dijalankan.";

    @Override
    public String getNamaMetode() {
        return "WP (Weighted Product)";
    }

    @Override
    public List<HasilPeringkat> hitungPeringkat(List<KomponenLaptop> alternatif, List<BobotKriteria> daftarBobot) {
        StringBuilder log = new StringBuilder();
        log.append("=== Langkah Perhitungan WP ===\n");

        double totalBobot = 0.0;
        for (BobotKriteria bk : daftarBobot) {
            totalBobot += Math.max(0.0, bk.getBobot());
        }
        if (totalBobot <= 0.0) {
            totalBobot = 1.0;
        }

        Map<String, Double> bobotNormal = new HashMap<>();
        log.append("1. Normalisasi Bobot (W_j):\n");
        for (BobotKriteria bk : daftarBobot) {
            double wNorm = Math.max(0.0, bk.getBobot()) / totalBobot;
            bobotNormal.put(bk.getKriteria().getKode(), wNorm);
            log.append(String.format("   - %s: %.4f%n", bk.getKriteria().getKode(), wNorm));
        }

        Map<String, Double> vektorS = new HashMap<>();
        double totalS = 0.0;
        log.append("2. Perhitungan Vektor S:\n");
        for (KomponenLaptop item : alternatif) {
            double s = 1.0;
            StringBuilder faktor = new StringBuilder();
            for (BobotKriteria bk : daftarBobot) {
                Kriteria k = bk.getKriteria();
                double nilai = item.getNilai(k.getKode()) != null ? item.getNilai(k.getKode()) : 0.0;
                double basis = nilai <= 0.0 ? 0.0001 : nilai;
                double pangkat = k.getJenis() == JenisKriteria.COST
                        ? -bobotNormal.get(k.getKode())
                        : bobotNormal.get(k.getKode());
                double bagian = Math.pow(basis, pangkat);
                s *= bagian;
                faktor.append(String.format("%s(%.2f^%.3f)=%.3f ", k.getKode(), basis, pangkat, bagian));
            }
            s += item.hitungPenyesuaianKategori();
            vektorS.put(item.getKode(), s);
            totalS += s;
            log.append(String.format("   - %s (%s): %s => S=%.4f%n", item.getKode(), item.getNama(), faktor.toString().trim(), s));
        }

        if (totalS <= 0.0) {
            totalS = 1.0;
        }

        List<HasilPeringkat> sementara = new ArrayList<>();
        log.append("3. Perhitungan Vektor V (Skor Preferensi):\n");
        for (KomponenLaptop item : alternatif) {
            double s = vektorS.get(item.getKode());
            double v = s / totalS;
            String rincian = String.format("S=%.4f / TotalS=%.4f => V=%.4f", s, totalS, v);
            log.append(String.format("   - %s (%s): %s%n", item.getKode(), item.getNama(), rincian));
            sementara.add(new HasilPeringkat(0, item, v, rincian));
        }

        sementara.sort(Comparator.comparingDouble(HasilPeringkat::getSkorAkhir).reversed());
        List<HasilPeringkat> finalHasil = new ArrayList<>();
        for (int i = 0; i < sementara.size(); i++) {
            HasilPeringkat h = sementara.get(i);
            finalHasil.add(new HasilPeringkat(i + 1, h.getAlternatif(), h.getSkorAkhir(), h.getRincianLangkah()));
        }

        this.langkahTerakhir = log.toString();
        return finalHasil;
    }

    @Override
    public String getLangkahPerhitunganTerakhir() {
        return langkahTerakhir;
    }
}