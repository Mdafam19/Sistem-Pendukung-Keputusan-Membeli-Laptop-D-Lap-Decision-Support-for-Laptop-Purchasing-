/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eksepsi;

public class DlapException extends Exception {

    private final String saranTindakan;

    public DlapException(String pesanPengguna) {
        this(pesanPengguna, "Periksa kembali input atau koneksi data lalu coba lagi.");
    }

    public DlapException(String pesanPengguna, String saranTindakan) {
        super(pesanPengguna);
        this.saranTindakan = saranTindakan;
    }

    public DlapException(String pesanPengguna, String saranTindakan, Throwable penyebab) {
        super(pesanPengguna, penyebab);
        this.saranTindakan = saranTindakan;
    }

    public String getSaranTindakan() {
        return saranTindakan;
    }

    public String getPesanLengkap() {
        if (saranTindakan == null || saranTindakan.isBlank()) {
            return getMessage();
        }
        return getMessage() + " (" + saranTindakan + ")";
    }
}

