/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eksepsi;

public class InputTidakValidException extends DlapException {

    public InputTidakValidException(String pesanPengguna) {
        super(pesanPengguna, "Pastikan semua kolom terisi benar dan angka berada pada rentang yang wajar.");
    }

    public InputTidakValidException(String pesanPengguna, String saranTindakan) {
        super(pesanPengguna, saranTindakan);
    }
}