/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class BobotKriteria {

    private final Kriteria kriteria;
    private double bobot;

    public BobotKriteria(Kriteria kriteria, double bobot) {
        this.kriteria = kriteria;
        this.bobot = bobot;
    }

    public Kriteria getKriteria() {
        return kriteria;
    }

    public double getBobot() {
        return bobot;
    }

    public void setBobot(double bobot) {
        this.bobot = bobot;
    }
}
