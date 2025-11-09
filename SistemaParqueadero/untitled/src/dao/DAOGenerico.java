package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DAOGenerico<T> implements IDAO<T> {
    private final String archivo;
    private List<T> registros;
    private final Function<T, Long> idExtractor;

    public DAOGenerico(String nombreArchivo, Function<T, Long> idExtractor) {
        this.archivo = "data/" + nombreArchivo;
        this.registros = new ArrayList<>();
        this.idExtractor = idExtractor;
        crearDirectorioSiNoExiste();
        cargarDatos();
    }

    private void crearDirectorioSiNoExiste() {
        File directorio = new File("data");
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarDatos() {
        File file = new File(archivo);
        if (file.exists() && file.length() > 0) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                registros = (List<T>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error al cargar datos de " + archivo + ": " + e.getMessage());
                registros = new ArrayList<>();
            }
        }
    }

    private void guardarDatos() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(registros);
        } catch (IOException e) {
            System.err.println("Error al guardar datos en " + archivo + ": " + e.getMessage());
        }
    }

    @Override
    public void crear(T entidad) {
        registros.add(entidad);
        guardarDatos();
    }

    @Override
    public Optional<T> leer(Long id) {
        return registros.stream()
                .filter(e -> idExtractor.apply(e).equals(id))
                .findFirst();
    }

    @Override
    public List<T> leerTodos() {
        return new ArrayList<>(registros);
    }

    @Override
    public void actualizar(T entidad) {
        Long id = idExtractor.apply(entidad);
        for (int i = 0; i < registros.size(); i++) {
            if (idExtractor.apply(registros.get(i)).equals(id)) {
                registros.set(i, entidad);
                guardarDatos();
                return;
            }
        }
    }

    @Override
    public boolean eliminar(Long id) {
        boolean eliminado = registros.removeIf(e -> idExtractor.apply(e).equals(id));
        if (eliminado) {
            guardarDatos();
        }
        return eliminado;
    }

    @Override
    public Long obtenerNuevoId() {
        return registros.stream()
                .mapToLong(idExtractor::apply)
                .max()
                .orElse(0L) + 1;
    }

    public List<T> buscarPorCriterio(java.util.function.Predicate<T> criterio) {
        return registros.stream()
                .filter(criterio)
                .collect(Collectors.toList());
    }

    public long contarPorCriterio(java.util.function.Predicate<T> criterio) {
        return registros.stream()
                .filter(criterio)
                .count();
    }
}