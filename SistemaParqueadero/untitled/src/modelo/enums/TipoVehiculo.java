package modelo.enums;

public enum TipoVehiculo {
    CARRO("Carro", 3000.0),
    MOTO("Moto", 2000.0),
    CAMIONETA("Camioneta", 4000.0);

    private final String nombre;
    private final double tarifaPorHora;

    TipoVehiculo(String nombre, double tarifaPorHora) {
        this.nombre = nombre;
        this.tarifaPorHora = tarifaPorHora;
    }

    public String getNombre() {
        return nombre;
    }

    public double getTarifaPorHora() {
        return tarifaPorHora;
    }

    @Override
    public String toString() {
        return nombre;
    }
}