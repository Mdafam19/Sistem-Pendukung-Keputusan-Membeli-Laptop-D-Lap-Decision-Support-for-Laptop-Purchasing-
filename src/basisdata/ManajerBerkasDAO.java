/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package basisdata;

import eksepsi.BasisDataException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.HasilPeringkat;
import model.KomponenLaptop;
import model.LaptopKinerja;
import model.LaptopPortabel;

public class ManajerBerkasDAO {

    public void eksporHasilPerangkingan(
            File berkasTujuan,
            String namaMetode,
            String langkahPerhitungan,
            List<HasilPeringkat> hasil) throws BasisDataException {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(berkasTujuan))) {
            bw.write("Peringkat,Kode,Merek,Nama Laptop,Kategori,Skor Akhir,Rincian Langkah");
            bw.newLine();
            for (HasilPeringkat item : hasil) {
                KomponenLaptop lap = item.getAlternatif();
                bw.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",%.4f,\"%s\"%n",
                        item.getPeringkat(),
                        bersihkanCsv(lap.getKode()),
                        bersihkanCsv(lap.getMerk()),
                        bersihkanCsv(lap.getNama()),
                        bersihkanCsv(lap.getKategoriRekomendasi()),
                        item.getSkorAkhir(),
                        bersihkanCsv(item.getRincianLangkah())));
            }
            bw.newLine();
            bw.write("--- LOG LANGKAH PERHITUNGAN (" + bersihkanCsv(namaMetode) + ") ---");
            bw.newLine();
            bw.write(langkahPerhitungan);
        } catch (IOException e) {
            throw new BasisDataException("Gagal mengekspor hasil perangkingan ke berkas.", e);
        }
    }

    public List<KomponenLaptop> imporLaptopDariCsv(File berkasCsv) throws BasisDataException {
        List<KomponenLaptop> daftarImpor = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(berkasCsv))) {
            String baris;
            boolean barisPertama = true;
            while ((baris = br.readLine()) != null) {
                if (baris.isBlank()) {
                    continue;
                }
                if (barisPertama && baris.toLowerCase().startsWith("kode,")) {
                    barisPertama = false;
                    continue;
                }
                barisPertama = false;

                String[] kolom = baris.split(",");
                if (kolom.length < 8) {
                    continue;
                }
                String kode = kolom[0].trim();
                String nama = kolom[1].trim();
                String merk = kolom[2].trim();
                String tipeKelas = kolom[3].trim();
                double harga = Double.parseDouble(kolom[4].trim());
                double performa = Double.parseDouble(kolom[5].trim());
                double baterai = Double.parseDouble(kolom[6].trim());
                double portabilitas = Double.parseDouble(kolom[7].trim());

                Map<String, Double> nilai = new LinkedHashMap<>();
                nilai.put("HARGA", harga);
                nilai.put("PERFORMA", performa);
                nilai.put("BATERAI", baterai);
                nilai.put("PORTABILITAS", portabilitas);

                if ("KINERJA".equalsIgnoreCase(tipeKelas)) {
                    daftarImpor.add(new LaptopKinerja(kode, nama, merk, harga, nilai));
                } else {
                    daftarImpor.add(new LaptopPortabel(kode, nama, merk, harga, nilai));
                }
            }
            return daftarImpor;
        } catch (IOException | NumberFormatException e) {
            throw new BasisDataException("Gagal mengimpor data laptop dari berkas CSV.", e);
        }
    }

    private String bersihkanCsv(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\"", "'").replace("\r", " ").replace("\n", " ");
    }
}