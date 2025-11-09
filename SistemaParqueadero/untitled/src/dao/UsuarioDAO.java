package dao;

import modelo.Usuario;
import modelo.enums.Rol;

import java.util.Optional;

public class UsuarioDAO extends DAOGenerico<Usuario> {

    public UsuarioDAO() {
        super("usuarios.dat", Usuario::getId);
        inicializarUsuariosPorDefecto();
    }

    private void inicializarUsuariosPorDefecto() {
        if (leerTodos().isEmpty()) {
            // Crear usuarios por defecto
            Usuario admin = new Usuario(1L, "admin", "admin123", Rol.ADMIN, "Administrador del Sistema");
            Usuario operario = new Usuario(2L, "operario", "op123", Rol.OPERARIO, "Operario de Turno");

            crear(admin);
            crear(operario);

            System.out.println("✓ Usuarios por defecto creados");
        }
    }

    public Optional<Usuario> autenticar(String username, String password) {
        return buscarPorCriterio(u ->
                u.getUsername().equals(username) &&
                        u.getPassword().equals(password) &&
                        u.isActivo()
        ).stream().findFirst();
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return buscarPorCriterio(u -> u.getUsername().equals(username))
                .stream().findFirst();
    }

    public boolean existeUsername(String username) {
        return buscarPorUsername(username).isPresent();
    }
}