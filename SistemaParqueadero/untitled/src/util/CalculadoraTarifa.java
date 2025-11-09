package util;

import modelo.enums.TipoVehiculo;

import java.time.Duration;
import java.time.LocalDateTime;

public class CalculadoraTarifa {

    public static double calcularCobro(LocalDateTime entrada, LocalDateTime salida, TipoVehiculo tipo) {
        if (entrada == null || salida == null || tipo == null) {
            throw new IllegalArgumentException("Parámetros inválidos para calcular cobro");
        }

        long minutos = Duration.between(entrada, salida).toMinutes();

        // Cada hora o fracción se cobra completa
        double horas = Math.ceil(minutos / 60.0);

        return horas * tipo.getTarifaPorHora();
    }

    public static long calcularMinutosTranscurridos(LocalDateTime entrada) {
        if (entrada == null) {
            return 0;
        }
        return Duration.between(entrada, LocalDateTime.now()).toMinutes();
    }

    public static String formatearTiempo(long minutos) {
        long horas = minutos / 60;
        long mins = minutos % 60;

        if (horas > 0) {
            return String.format("%d hora%s y %d minuto%s",
                    horas, horas != 1 ? "s" : "",
                    mins, mins != 1 ? "s" : "");
        } else {
            return String.format("%d minuto%s", mins, mins != 1 ? "s" : "");
        }
    }

    public static String formatearDinero(double monto) {
        return String.format("$%.0f", monto);
    }
}