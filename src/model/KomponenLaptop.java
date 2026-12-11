/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class KomponenLaptop {

    private final String kode;
    private final String nama;
    private final String merk;
    private final double harga;
    private final Map<String, Double> nilaiKriteria;

    protected KomponenLaptop(
            String kode,
            String nama,
            String merk,
            double harga,
            Map<String, Double> nilaiKriteria) {
        this.kode = kode;
        this.nama = nama;
        this.merk = merk;
        this.harga = harga;
        this.nilaiKriteria = nilaiKriteria == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(nilaiKriteria);
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getMerk() {
        return merk;
    }

    public double getHarga() {
        return harga;
    }

    public Map<String, Double> getNilaiKriteria() {
        return Collections.unmodifiableMap(nilaiKriteria);
    }

    public Double getNilai(String kodeKriteria) {
        return nilaiKriteria.get(kodeKriteria);
    }

    public abstract String getKategoriRekomendasi();

    public abstract double hitungPenyesuaianKategori();
}
