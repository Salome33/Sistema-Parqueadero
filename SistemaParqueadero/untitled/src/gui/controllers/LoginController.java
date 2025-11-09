package gui.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelo.Usuario;
import modelo.enums.Rol;
import servicio.UsuarioService;
import util.SessionManager;

import java.util.Optional;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;
    @FXML private Button btnLogin;

    private UsuarioService usuarioService;

    @FXML
    public void initialize() {
        usuarioService = new UsuarioService();

        // Enter en password ejecuta login
        txtPassword.setOnAction(event -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        // Validaciones básicas
        if (username.isEmpty()) {
            mostrarError("Por favor ingrese su usuario");
            txtUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            mostrarError("Por favor ingrese su contraseña");
            txtPassword.requestFocus();
            return;
        }

        // Deshabilitar botón mientras procesa
        btnLogin.setDisable(true);

        try {
            // Autenticar
            Optional<Usuario> usuarioOpt = usuarioService.autenticar(username, password);

            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();

                // Iniciar sesión
                SessionManager.getInstance().iniciarSesion(usuario);

                // Redirigir según rol
                if (usuario.getRol() == Rol.ADMIN) {
                    abrirDashboard("admin-dashboard.fxml", "Dashboard Administrador");
                } else if (usuario.getRol() == Rol.OPERARIO) {
                    abrirDashboard("operario-dashboard.fxml", "Dashboard Operario");
                }

                // Cerrar ventana de login
                cerrarVentana();

            } else {
                mostrarError("Usuario o contraseña incorrectos");
                txtPassword.clear();
                txtPassword.requestFocus();
            }

        } catch (Exception e) {
            mostrarError("Error al intentar iniciar sesión: " + e.getMessage());
            e.printStackTrace();
        } finally {
            btnLogin.setDisable(false);
        }
    }

    private void abrirDashboard(String fxmlFile, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/views/" + fxmlFile));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(titulo + " - Sistema Parqueadero");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

            // Manejar cierre de ventana
            stage.setOnCloseRequest(event -> {
                SessionManager.getInstance().cerrarSesion();
                System.exit(0);
            });

        } catch (Exception e) {
            mostrarError("Error al abrir dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnLogin.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSalir() {
        System.exit(0);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
    }
}