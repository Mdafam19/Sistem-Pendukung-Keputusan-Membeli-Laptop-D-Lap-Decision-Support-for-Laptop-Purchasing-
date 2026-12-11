/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package basisdata;

import eksepsi.BasisDataException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiBasisData {

    private static final String URL = "jdbc:mysql://localhost:3306/dlap_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private KoneksiBasisData() {
    }

    public static Connection ambilKoneksi() throws BasisDataException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            throw new BasisDataException(
                    "Gagal terhubung ke basis data MySQL D-LAP.",
                    e);
        }
    }
}