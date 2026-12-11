/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Map;

public class LaptopPortabel extends KomponenLaptop {

    public LaptopPortabel(
            String kode,
            String nama,
            String merk,
            double harga,
            Map<String, Double> nilaiKriteria) {
        super(kode, nama, merk, harga, nilaiKriteria);
    }

    @Override
    public String getKategoriRekomendasi() {
        return "Laptop Portabel & Efisien";
    }

    @Override
    public double hitungPenyesuaianKategori() {
        double baterai = getNilai("BATERAI") != null ? getNilai("BATERAI") : 0.0;
        double portabilitas = getNilai("PORTABILITAS") != null ? getNilai("PORTABILITAS") : 0.0;
        return ((baterai + portabilitas) / 2.0) * 0.02;
    }
}