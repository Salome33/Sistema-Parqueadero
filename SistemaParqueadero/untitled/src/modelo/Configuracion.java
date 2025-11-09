package modelo;

import java.io.Serializable;

public class Configuracion implements Serializable {
    private static final long serialVersionUID = 1L;

    private int capacidadMaxima;
    private String nombreParqueadero;

    public Configuracion() {
        this.capacidadMaxima = 50;
        this.nombreParqueadero = "Parqueadero Central";
    }

    public Configuracion(int capacidadMaxima, String nombreParqueadero) {
        this.capacidadMaxima = capacidadMaxima;
        this.nombreParqueadero = nombreParqueadero;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public String getNombreParqueadero() {
        return nombreParqueadero;
    }

    public void setNombreParqueadero(String nombreParqueadero) {
        this.nombreParqueadero = nombreParqueadero;
    }

    @Override
    public String toString() {
        return "Configuracion{" +
                "capacidadMaxima=" + capacidadMaxima +
                ", nombreParqueadero='" + nombreParqueadero + '\'' +
                '}';
    }
}