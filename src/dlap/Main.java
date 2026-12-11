/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package dlap;

import gui.AplikasiDlapGUI;
import javax.swing.SwingUtilities;
import kontrol.KontrolDlap;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            KontrolDlap kontrol = new KontrolDlap();
            AplikasiDlapGUI gui = new AplikasiDlapGUI(kontrol);
            gui.setVisible(true);
        });
    }
}
