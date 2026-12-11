/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eksepsi;

public class BasisDataException extends DlapException {

    public BasisDataException(String pesanPengguna, Throwable penyebab) {
        super(
                pesanPengguna,
                "Pastikan layanan MySQL aktif, nama database sesuai, dan hak akses berkas mencukupi.",
                penyebab);
    }

    public BasisDataException(String pesanPengguna, String saranTindakan, Throwable penyebab) {
        super(pesanPengguna, saranTindakan, penyebab);
    }
}