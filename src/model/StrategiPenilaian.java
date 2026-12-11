/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package model;

import java.util.List;

public interface StrategiPenilaian {

    String getNamaMetode();

    List<HasilPeringkat> hitungPeringkat(List<KomponenLaptop> alternatif, List<BobotKriteria> daftarBobot);

    String getLangkahPerhitunganTerakhir();
}