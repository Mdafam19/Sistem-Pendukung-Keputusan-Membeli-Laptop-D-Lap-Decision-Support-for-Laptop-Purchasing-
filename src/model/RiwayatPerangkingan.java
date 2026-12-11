/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RiwayatPerangkingan {

    private final String idRiwayat;
    private final LocalDateTime waktuProses;
    private final String namaMetode;
    private final String ringkasanLangkah;
    private final List<HasilPeringkat> daftarHasil;

    public RiwayatPerangkingan(
            String idRiwayat,
            LocalDateTime waktuProses,
            String namaMetode,
            String ringkasanLangkah,
            List<HasilPeringkat> daftarHasil) {
        this.idRiwayat = idRiwayat;
        this.waktuProses = waktuProses;
        this.namaMetode = namaMetode;
        this.ringkasanLangkah = ringkasanLangkah;
        if (daftarHasil == null) {
            this.daftarHasil = Collections.emptyList();
        } else {
            this.daftarHasil = Collections.unmodifiableList(new ArrayList<>(daftarHasil));
        }
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public LocalDateTime getWaktuProses() {
        return waktuProses;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public String getRingkasanLangkah() {
        return ringkasanLangkah;
    }

    public List<HasilPeringkat> getDaftarHasil() {
        return daftarHasil;
    }
}