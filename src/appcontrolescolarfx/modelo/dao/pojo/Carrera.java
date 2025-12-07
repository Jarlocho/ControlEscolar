/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.modelo.dao.pojo;

/**
 *
 * @author HP
 */
public class Carrera {

    private int idCarrera;
    private String carrera;

    public Carrera() {
    }

    public Carrera(int idCarrera, String carrera) {
        this.idCarrera = idCarrera;
        this.carrera = carrera;
    }

    public int getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(int idCarrera) {
        this.idCarrera = idCarrera;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    @Override
    public String toString() {
        return carrera;
    }
}
