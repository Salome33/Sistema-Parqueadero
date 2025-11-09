package dao;

import java.util.List;
import java.util.Optional;

public interface IDAO<T> {
    void crear(T entidad);
    Optional<T> leer(Long id);
    List<T> leerTodos();
    void actualizar(T entidad);
    boolean eliminar(Long id);
    Long obtenerNuevoId();
}