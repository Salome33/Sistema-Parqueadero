package modelo;

import modelo.enums.TipoVehiculo;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Vehiculo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String placa;
    private TipoVehiculo tipo;
    private String marca;
    private String modelo;
    private String color;
    private String nombrePropietario;
    private String telefonoPropietario;
    private LocalDateTime fechaRegistro;

    public Vehiculo() {
        this.fechaRegistro = LocalDateTime.now();
    }

    public Vehiculo(Long id, String placa, TipoVehiculo tipo, String marca, String nombrePropietario) {
        this.id = id;
        this.placa = placa.toUpperCase();
        this.tipo = tipo;
        this.marca = marca;
        this.nombrePropietario = nombrePropietario;
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa != null ? placa.toUpperCase() : null;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public void setTipo(TipoVehiculo tipo) {
        this.tipo = tipo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getNombrePropietario() {
        return nombrePropietario;
    }

    public void setNombrePropietario(String nombrePropietario) {
        this.nombrePropietario = nombrePropietario;
    }

    public String getTelefonoPropietario() {
        return telefonoPropietario;
    }

    public void setTelefonoPropietario(String telefonoPropietario) {
        this.telefonoPropietario = telefonoPropietario;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehiculo vehiculo = (Vehiculo) o;
        return Objects.equals(placa, vehiculo.placa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(placa);
    }

    @Override
    public String toString() {
        return "Vehiculo{" +
                "placa='" + placa + '\'' +
                ", tipo=" + tipo +
                ", marca='" + marca + '\'' +
                ", propietario='" + nombrePropietario + '\'' +
                '}';
    }
}