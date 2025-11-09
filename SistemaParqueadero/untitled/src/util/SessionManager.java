package util;

import modelo.Usuario;

public class SessionManager {
    private static SessionManager instance;
    private Usuario usuarioActual;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
        System.out.println("✓ Sesión iniciada: " + usuario.getUsername() + " (" + usuario.getRol() + ")");
    }

    public void cerrarSesion() {
        System.out.println("✓ Sesión cerrada: " + (usuarioActual != null ? usuarioActual.getUsername() : ""));
        this.usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean hayUsuarioLogueado() {
        return usuarioActual != null;
    }

    public boolean esAdmin() {
        return usuarioActual != null &&
                usuarioActual.getRol() == modelo.enums.Rol.ADMIN;
    }

    public boolean esOperario() {
        return usuarioActual != null &&
                usuarioActual.getRol() == modelo.enums.Rol.OPERARIO;
    }

    public Long getUsuarioId() {
        return usuarioActual != null ? usuarioActual.getId() : null;
    }

    public String getNombreUsuario() {
        return usuarioActual != null ? usuarioActual.getNombreCompleto() : "";
    }
}