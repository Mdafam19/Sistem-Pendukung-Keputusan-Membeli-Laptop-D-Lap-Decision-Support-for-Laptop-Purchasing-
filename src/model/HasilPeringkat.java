/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class HasilPeringkat {

    private final int peringkat;
    private final KomponenLaptop alternatif;
    private final double skorAkhir;
    private final String rincianLangkah;

    public HasilPeringkat(int peringkat, KomponenLaptop alternatif, double skorAkhir, String rincianLangkah) {
        this.peringkat = peringkat;
        this.alternatif = alternatif;
        this.skorAkhir = skorAkhir;
        this.rincianLangkah = rincianLangkah;
    }

    public int getPeringkat() {
        return peringkat;
    }

    public KomponenLaptop getAlternatif() {
        return alternatif;
    }

    public double getSkorAkhir() {
        return skorAkhir;
    }

    public String getRincianLangkah() {
        return rincianLangkah;
    }
}