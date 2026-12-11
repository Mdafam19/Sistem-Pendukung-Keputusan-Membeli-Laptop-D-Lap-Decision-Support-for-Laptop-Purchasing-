/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Map;

public class LaptopKinerja extends KomponenLaptop {

    public LaptopKinerja(
            String kode,
            String nama,
            String merk,
            double harga,
            Map<String, Double> nilaiKriteria) {
        super(kode, nama, merk, harga, nilaiKriteria);
    }

    @Override
    public String getKategoriRekomendasi() {
        return "Laptop Kinerja Tinggi";
    }

    @Override
    public double hitungPenyesuaianKategori() {
        double performa = getNilai("PERFORMA") != null ? getNilai("PERFORMA") : 0.0;
        return performa * 0.02;
    }
}