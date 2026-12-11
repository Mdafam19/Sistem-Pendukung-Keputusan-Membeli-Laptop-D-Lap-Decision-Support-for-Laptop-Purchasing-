/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package model;

import java.util.List;

public interface StrategiPenilaian {
/**
 * Mengembalikan nama metode SPK yang sedang digunakan.
 *
 * @return nama lengkap metode penilaian (SAW atau WP)
 */
String getNamaMetode();

/**
 * Menghitung skor preferensi dan mengurutkan peringkat alternatif laptop.
 *
 * @param alternatif daftar kandidat laptop yang dinilai
 * @param daftarBobot daftar kriteria beserta bobotnya
 * @return daftar hasil perangkingan terurut dari skor tertinggi
 */
List<HasilPeringkat> hitungPeringkat(List<KomponenLaptop> alternatif, List<BobotKriteria> daftarBobot);

/**
 * Mengambil log rincian langkah perhitungan dari proses perangkingan terakhir.
 *
 * @return teks berisi langkah normalisasi dan perhitungan skor akhir
 */
String getLangkahPerhitunganTerakhir();
}