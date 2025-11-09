package dao;

import modelo.Registro;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RegistroDAO extends DAOGenerico<Registro> {

    public RegistroDAO() {
        super("registros.dat", Registro::getId);
    }

    // Obtener todos los vehículos actualmente dentro del parqueadero
    public List<Registro> obtenerVehiculosDentro() {
        return buscarPorCriterio(r -> "DENTRO".equals(r.getEstado()));
    }

    // Verificar si una placa ya está dentro
    public boolean estaPlacaDentro(String placa) {
        return buscarPorCriterio(r ->
                r.getPlaca().equalsIgnoreCase(placa) &&
                        "DENTRO".equals(r.getEstado())
        ).size() > 0;
    }

    // Buscar registro activo por placa
    public Optional<Registro> buscarRegistroActivoPorPlaca(String placa) {
        return buscarPorCriterio(r ->
                r.getPlaca().equalsIgnoreCase(placa) &&
                        "DENTRO".equals(r.getEstado())
        ).stream().findFirst();
    }

    // Obtener registros del día actual
    public List<Registro> obtenerRegistrosDelDia() {
        LocalDate hoy = LocalDate.now();
        return buscarPorCriterio(r ->
                r.getFechaHoraEntrada().toLocalDate().equals(hoy)
        );
    }

    // Obtener registros históricos (vehículos que ya salieron)
    public List<Registro> obtenerHistorico() {
        return buscarPorCriterio(r -> "SALIDO".equals(r.getEstado()));
    }

    // Calcular ingresos totales
    public double calcularIngresosTotales() {
        return leerTodos().stream()
                .filter(r -> "SALIDO".equals(r.getEstado()))
                .mapToDouble(r -> r.getMontoCobrado() != null ? r.getMontoCobrado() : 0.0)
                .sum();
    }

    // Calcular ingresos del día
    public double calcularIngresosDelDia() {
        LocalDate hoy = LocalDate.now();
        return leerTodos().stream()
                .filter(r -> "SALIDO".equals(r.getEstado()) &&
                        r.getFechaHoraSalida() != null &&
                        r.getFechaHoraSalida().toLocalDate().equals(hoy))
                .mapToDouble(r -> r.getMontoCobrado() != null ? r.getMontoCobrado() : 0.0)
                .sum();
    }

    // Calcular promedio de permanencia (en minutos)
    public double calcularPromedioPermnanencia() {
        return leerTodos().stream()
                .filter(r -> "SALIDO".equals(r.getEstado()) && r.getTiempoPermanenciaMinutos() != null)
                .mapToLong(Registro::getTiempoPermanenciaMinutos)
                .average()
                .orElse(0.0);
    }

    // Contar espacios ocupados
    public long contarEspaciosOcupados() {
        return contarPorCriterio(r -> "DENTRO".equals(r.getEstado()));
    }
}