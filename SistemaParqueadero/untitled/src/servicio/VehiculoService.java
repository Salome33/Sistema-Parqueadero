package servicio;

import dao.DAOGenerico;
import modelo.Vehiculo;
import modelo.enums.TipoVehiculo;

import java.util.List;
import java.util.Optional;

public class VehiculoService {
    private final DAOGenerico<Vehiculo> vehiculoDAO;

    public VehiculoService() {
        this.vehiculoDAO = new DAOGenerico<>("vehiculos.dat", Vehiculo::getId);
    }

    public Vehiculo registrarVehiculo(String placa, TipoVehiculo tipo, String marca,
                                      String nombrePropietario, String telefono) {
        // Validaciones
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de vehículo");
        }
        if (nombrePropietario == null || nombrePropietario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del propietario no puede estar vacío");
        }

        String placaLimpia = placa.trim().toUpperCase();

        // Verificar si ya existe
        Optional<Vehiculo> existente = buscarPorPlaca(placaLimpia);
        if (existente.isPresent()) {
            return existente.get(); // Retornar el existente
        }

        // Crear nuevo vehículo
        Long nuevoId = vehiculoDAO.obtenerNuevoId();
        Vehiculo vehiculo = new Vehiculo(nuevoId, placaLimpia, tipo, marca, nombrePropietario);
        vehiculo.setTelefonoPropietario(telefono);

        vehiculoDAO.crear(vehiculo);
        return vehiculo;
    }

    public Optional<Vehiculo> buscarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            return Optional.empty();
        }

        String placaLimpia = placa.trim().toUpperCase();
        return vehiculoDAO.buscarPorCriterio(v ->
                v.getPlaca().equalsIgnoreCase(placaLimpia)
        ).stream().findFirst();
    }

    public List<Vehiculo> obtenerTodosLosVehiculos() {
        return vehiculoDAO.leerTodos();
    }

    public List<Vehiculo> buscarPorPropietario(String nombrePropietario) {
        if (nombrePropietario == null || nombrePropietario.trim().isEmpty()) {
            return List.of();
        }

        String nombre = nombrePropietario.toLowerCase();
        return vehiculoDAO.buscarPorCriterio(v ->
                v.getNombrePropietario().toLowerCase().contains(nombre)
        );
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null || vehiculo.getId() == null) {
            return false;
        }

        vehiculoDAO.actualizar(vehiculo);
        return true;
    }
}