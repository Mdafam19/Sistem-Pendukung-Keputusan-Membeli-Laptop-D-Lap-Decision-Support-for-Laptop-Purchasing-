/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Kriteria {

    private final String kode;
    private final String nama;
    private final JenisKriteria jenis;
    private final String satuan;

    public Kriteria(String kode, String nama, JenisKriteria jenis, String satuan) {
        this.kode = kode;
        this.nama = nama;
        this.jenis = jenis;
        this.satuan = satuan;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public JenisKriteria getJenis() {
        return jenis;
    }

    public String getSatuan() {
        return satuan;
    }
}
