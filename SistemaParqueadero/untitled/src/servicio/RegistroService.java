package servicio;

import dao.RegistroDAO;
import modelo.Registro;
import modelo.enums.TipoVehiculo;

import java.util.List;
import java.util.Optional;

public class RegistroService {
    private final RegistroDAO registroDAO;
    private static final int CAPACIDAD_MAXIMA = 50; // Configurable

    public RegistroService() {
        this.registroDAO = new RegistroDAO();
    }

    public Registro registrarEntrada(String placa, TipoVehiculo tipoVehiculo, String marca,
                                     String nombrePropietario, Long usuarioId) {
        // Validaciones
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía");
        }
        if (tipoVehiculo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de vehículo");
        }
        if (nombrePropietario == null || nombrePropietario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del propietario no puede estar vacío");
        }

        // Validar formato de placa (6 caracteres alfanuméricos)
        String placaLimpia = placa.trim().toUpperCase();
        if (!placaLimpia.matches("^[A-Z0-9]{5,7}$")) {
            throw new IllegalArgumentException("Formato de placa inválido. Debe tener 5-7 caracteres alfanuméricos");
        }

        // Verificar que la placa no esté ya dentro
        if (registroDAO.estaPlacaDentro(placaLimpia)) {
            throw new IllegalArgumentException("La placa " + placaLimpia + " ya está registrada como DENTRO");
        }

        // Verificar capacidad
        long espaciosOcupados = registroDAO.contarEspaciosOcupados();
        if (espaciosOcupados >= CAPACIDAD_MAXIMA) {
            throw new IllegalArgumentException("Parqueadero lleno. Capacidad máxima: " + CAPACIDAD_MAXIMA);
        }

        // Crear registro
        Registro registro = new Registro(placaLimpia, tipoVehiculo, marca, nombrePropietario, usuarioId);
        registro.setId(registroDAO.obtenerNuevoId());
        registroDAO.crear(registro);

        return registro;
    }

    public Registro registrarSalida(String placa, Long usuarioSalidaId) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía");
        }

        String placaLimpia = placa.trim().toUpperCase();

        // Buscar el registro activo
        Optional<Registro> registroOpt = registroDAO.buscarRegistroActivoPorPlaca(placaLimpia);

        if (!registroOpt.isPresent()) {
            throw new IllegalArgumentException("La placa " + placaLimpia + " no está registrada como DENTRO");
        }

        Registro registro = registroOpt.get();
        registro.registrarSalida(usuarioSalidaId);
        registroDAO.actualizar(registro);

        return registro;
    }

    public List<Registro> obtenerVehiculosDentro() {
        return registroDAO.obtenerVehiculosDentro();
    }

    public List<Registro> obtenerHistorico() {
        return registroDAO.obtenerHistorico();
    }

    public List<Registro> obtenerRegistrosDelDia() {
        return registroDAO.obtenerRegistrosDelDia();
    }

    public boolean anularRegistro(Long registroId, String observacion) {
        Optional<Registro> registroOpt = registroDAO.leer(registroId);
        if (registroOpt.isPresent()) {
            Registro registro = registroOpt.get();
            registro.setEstado("ANULADO");
            registro.setObservaciones(observacion);
            registroDAO.actualizar(registro);
            return true;
        }
        return false;
    }

    // Estadísticas
    public long contarEspaciosOcupados() {
        return registroDAO.contarEspaciosOcupados();
    }

    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    public double calcularPorcentajeOcupacion() {
        long ocupados = contarEspaciosOcupados();
        return (ocupados * 100.0) / CAPACIDAD_MAXIMA;
    }

    public double calcularIngresosTotales() {
        return registroDAO.calcularIngresosTotales();
    }

    public double calcularIngresosDelDia() {
        return registroDAO.calcularIngresosDelDia();
    }

    public double calcularPromedioPermnanencia() {
        return registroDAO.calcularPromedioPermnanencia();
    }

    public int contarTotalVehiculos() {
        return registroDAO.leerTodos().size();
    }
}