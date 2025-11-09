package servicio;

import dao.UsuarioDAO;
import modelo.Usuario;
import modelo.enums.Rol;

import java.util.List;
import java.util.Optional;

public class UsuarioService {
    private final UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public Optional<Usuario> autenticar(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return Optional.empty();
        }
        return usuarioDAO.autenticar(username.trim(), password);
    }

    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioDAO.leerTodos();
    }

    public boolean crearUsuario(String username, String password, Rol rol, String nombreCompleto) {
        // Validaciones
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El username no puede estar vacío");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        if (rol == null) {
            throw new IllegalArgumentException("Debe seleccionar un rol");
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío");
        }

        // Verificar que no exista el username
        if (usuarioDAO.existeUsername(username.trim())) {
            throw new IllegalArgumentException("El username '" + username + "' ya existe");
        }

        Long nuevoId = usuarioDAO.obtenerNuevoId();
        Usuario nuevoUsuario = new Usuario(nuevoId, username.trim(), password, rol, nombreCompleto.trim());
        usuarioDAO.crear(nuevoUsuario);
        return true;
    }

    public boolean cambiarContrasena(Long usuarioId, String nuevaContrasena) {
        if (nuevaContrasena == null || nuevaContrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("La nueva contraseña no puede estar vacía");
        }

        Optional<Usuario> usuarioOpt = usuarioDAO.leer(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setPassword(nuevaContrasena);
            usuarioDAO.actualizar(usuario);
            return true;
        }
        return false;
    }

    public boolean desactivarUsuario(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioDAO.leer(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(false);
            usuarioDAO.actualizar(usuario);
            return true;
        }
        return false;
    }

    public boolean activarUsuario(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioDAO.leer(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(true);
            usuarioDAO.actualizar(usuario);
            return true;
        }
        return false;
    }
}