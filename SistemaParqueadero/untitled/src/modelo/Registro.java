package modelo;

import modelo.enums.TipoVehiculo;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Objects;

public class Registro implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String placa;
    private TipoVehiculo tipoVehiculo;
    private String marca;
    private String nombrePropietario;
    private LocalDateTime fechaHoraEntrada;
    private LocalDateTime fechaHoraSalida;
    private Long tiempoPermanenciaMinutos;
    private Double tarifaPorHora;
    private Double montoCobrado;
    private Long usuarioEntradaId;
    private Long usuarioSalidaId;
    private String estado; // "DENTRO", "SALIDO", "ANULADO"
    private String observaciones;

    public Registro() {
        this.fechaHoraEntrada = LocalDateTime.now();
        this.estado = "DENTRO";
    }

    public Registro(String placa, TipoVehiculo tipoVehiculo, String marca, String nombrePropietario, Long usuarioId) {
        this.placa = placa.toUpperCase();
        this.tipoVehiculo = tipoVehiculo;
        this.marca = marca;
        this.nombrePropietario = nombrePropietario;
        this.fechaHoraEntrada = LocalDateTime.now();
        this.usuarioEntradaId = usuarioId;
        this.tarifaPorHora = tipoVehiculo.getTarifaPorHora();
        this.estado = "DENTRO";
    }

    // Método para calcular el tiempo de permanencia
    public long calcularTiempoTranscurrido() {
        LocalDateTime ahora = LocalDateTime.now();
        return Duration.between(fechaHoraEntrada, ahora).toMinutes();
    }

    // Método para registrar la salida y calcular cobro
    public void registrarSalida(Long usuarioSalidaId) {
        this.fechaHoraSalida = LocalDateTime.now();
        this.usuarioSalidaId = usuarioSalidaId;
        this.tiempoPermanenciaMinutos = Duration.between(fechaHoraEntrada, fechaHoraSalida).toMinutes();
        this.estado = "SALIDO";

        // Calcular cobro (cada hora o fracción se cobra completa)
        double horas = Math.ceil(tiempoPermanenciaMinutos / 60.0);
        this.montoCobrado = horas * tarifaPorHora;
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

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getNombrePropietario() {
        return nombrePropietario;
    }

    public void setNombrePropietario(String nombrePropietario) {
        this.nombrePropietario = nombrePropietario;
    }

    public LocalDateTime getFechaHoraEntrada() {
        return fechaHoraEntrada;
    }

    public void setFechaHoraEntrada(LocalDateTime fechaHoraEntrada) {
        this.fechaHoraEntrada = fechaHoraEntrada;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
    }

    public Long getTiempoPermanenciaMinutos() {
        return tiempoPermanenciaMinutos;
    }

    public void setTiempoPermanenciaMinutos(Long tiempoPermanenciaMinutos) {
        this.tiempoPermanenciaMinutos = tiempoPermanenciaMinutos;
    }

    public Double getTarifaPorHora() {
        return tarifaPorHora;
    }

    public void setTarifaPorHora(Double tarifaPorHora) {
        this.tarifaPorHora = tarifaPorHora;
    }

    public Double getMontoCobrado() {
        return montoCobrado;
    }

    public void setMontoCobrado(Double montoCobrado) {
        this.montoCobrado = montoCobrado;
    }

    public Long getUsuarioEntradaId() {
        return usuarioEntradaId;
    }

    public void setUsuarioEntradaId(Long usuarioEntradaId) {
        this.usuarioEntradaId = usuarioEntradaId;
    }

    public Long getUsuarioSalidaId() {
        return usuarioSalidaId;
    }

    public void setUsuarioSalidaId(Long usuarioSalidaId) {
        this.usuarioSalidaId = usuarioSalidaId;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Registro registro = (Registro) o;
        return Objects.equals(id, registro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Registro{" +
                "id=" + id +
                ", placa='" + placa + '\'' +
                ", tipo=" + tipoVehiculo +
                ", propietario='" + nombrePropietario + '\'' +
                ", entrada=" + fechaHoraEntrada +
                ", estado='" + estado + '\'' +
                '}';
    }
}