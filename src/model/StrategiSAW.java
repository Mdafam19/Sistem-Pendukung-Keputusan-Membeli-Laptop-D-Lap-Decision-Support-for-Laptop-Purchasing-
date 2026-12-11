/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Atribusi AI: Kelas StrategiSAW disusun dengan bantuan AI (Gemini) untuk
 * mengimplementasikan perhitungan metode SAW (Simple Additive Weighting),
 * normalisasi benefit/cost, dan pencatatan langkah perhitungan.
 */
package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Alasan penggunaan pattern Strategy pada StrategiSAW:
 * Metode SAW menormalisasi setiap nilai kriteria berdasarkan sifat BENEFIT atau COST
 * lalu mengalikan dengan bobot sebelum menjumlahkannya menjadi skor preferensi.
 * Pemisahan algoritma ini melalui Strategy memungkinkan sistem mengganti metode
 * perhitungan tanpa mengubah antarmuka pengguna maupun lapisan akses data. Pendekatan
 * ini juga menjaga agar penambahan metode baru tidak menumpuk percabangan kondisi
 * di dalam controller atau kelas tampilan.
 *
 * Kemungkinan nyata penggunaan:
 * 1. Pengguna yang ingin membandingkan alternatif laptop secara transparan dengan
 *    melihat nilai normalisasi dan penjumlahan berbobot di setiap kriteria.
 * 2. Pengambil keputusan yang ingin mengevaluasi beberapa laptop dalam skala seragam
 *    dengan membedakan kriteria keuntungan (seperti performa/baterai) dan biaya (seperti harga).
 */
public class StrategiSAW implements StrategiPenilaian {

    private String langkahTerakhir = "Belum ada perhitungan SAW yang dijalankan.";

    @Override
    public String getNamaMetode() {
        return "SAW (Simple Additive Weighting)";
    }

    @Override
    public List<HasilPeringkat> hitungPeringkat(List<KomponenLaptop> alternatif, List<BobotKriteria> daftarBobot) {
        StringBuilder log = new StringBuilder();
        log.append("=== Langkah Perhitungan SAW ===\n");

        Map<String, Double> nilaiEkstrem = new HashMap<>();
        for (BobotKriteria bk : daftarBobot) {
            Kriteria k = bk.getKriteria();
            double ekstrem = k.getJenis() == JenisKriteria.COST ? Double.MAX_VALUE : -Double.MAX_VALUE;
            for (KomponenLaptop item : alternatif) {
                double val = item.getNilai(k.getKode()) != null ? item.getNilai(k.getKode()) : 0.0;
                if (k.getJenis() == JenisKriteria.COST) {
                    if (val < ekstrem) {
                        ekstrem = val;
                    }
                } else {
                    if (val > ekstrem) {
                        ekstrem = val;
                    }
                }
            }
            if (ekstrem == Double.MAX_VALUE || ekstrem == -Double.MAX_VALUE) {
                ekstrem = 1.0;
            }
            nilaiEkstrem.put(k.getKode(), ekstrem);
            log.append(String.format("1. Referensi %s (%s): %.2f%n", k.getKode(), k.getJenis(), ekstrem));
        }

        List<HasilPeringkat> sementara = new ArrayList<>();
        log.append("2. Normalisasi & Skor Terbobot per Alternatif:\n");
        for (KomponenLaptop item : alternatif) {
            double totalSkor = 0.0;
            StringBuilder detailItem = new StringBuilder();
            for (BobotKriteria bk : daftarBobot) {
                Kriteria k = bk.getKriteria();
                double nilai = item.getNilai(k.getKode()) != null ? item.getNilai(k.getKode()) : 0.0;
                double ref = nilaiEkstrem.get(k.getKode());
                double normalisasi;
                if (k.getJenis() == JenisKriteria.COST) {
                    normalisasi = nilai == 0.0 ? 0.0 : ref / nilai;
                } else {
                    normalisasi = ref == 0.0 ? 0.0 : nilai / ref;
                }
                double kontribusi = normalisasi * bk.getBobot();
                totalSkor += kontribusi;
                detailItem.append(String.format("%s[norm=%.2f*bobot=%.2f=%.3f] ",
                        k.getKode(), normalisasi, bk.getBobot(), kontribusi));
            }
            totalSkor += item.hitungPenyesuaianKategori();
            String rincian = detailItem.toString().trim()
                    + String.format(" + penyesuaian(%s)=%.3f", item.getKategoriRekomendasi(), item.hitungPenyesuaianKategori());
            log.append(String.format("   - %s (%s): %s => Total=%.4f%n", item.getKode(), item.getNama(), rincian, totalSkor));
            sementara.add(new HasilPeringkat(0, item, totalSkor, rincian));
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