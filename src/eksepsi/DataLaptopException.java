/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eksepsi;

public class DataLaptopException extends DlapException {

    public DataLaptopException(String pesanPengguna) {
        super(pesanPengguna, "Periksa kembali kode atau daftar laptop yang tersedia.");
    }

    public DataLaptopException(String pesanPengguna, String saranTindakan) {
        super(pesanPengguna, saranTindakan);
    }
}