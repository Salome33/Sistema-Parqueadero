package gui.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modelo.Registro;
import modelo.enums.TipoVehiculo;
import servicio.RegistroService;
import util.CalculadoraTarifa;
import util.SessionManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class OperarioDashboardController {

    // Campos de entrada
    @FXML private TextField txtPlaca;
    @FXML private ComboBox<TipoVehiculo> cmbTipoVehiculo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPropietario;

    // Tabla de vehículos dentro
    @FXML private TableView<Registro> tableVehiculosDentro;
    @FXML private TableColumn<Registro, String> colPlaca;
    @FXML private TableColumn<Registro, String> colTipo;
    @FXML private TableColumn<Registro, String> colMarca;
    @FXML private TableColumn<Registro, String> colPropietario;
    @FXML private TableColumn<Registro, String> colHoraEntrada;
    @FXML private TableColumn<Registro, String> colTiempoTranscurrido;

    // Labels de información
    @FXML private Label lblUsuario;
    @FXML private Label lblEspaciosOcupados;
    @FXML private Label lblMensaje;

    private RegistroService registroService;
    private ObservableList<Registro> listaVehiculos;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        registroService = new RegistroService();
        listaVehiculos = FXCollections.observableArrayList();

        configurarTabla();
        configurarComboBox();
        cargarDatos();
        mostrarInformacionUsuario();

        // Actualizar tabla cada 30 segundos
        iniciarActualizacionAutomatica();
    }

    private void configurarTabla() {
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colTipo.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getTipoVehiculo().getNombre()
                )
        );
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colPropietario.setCellValueFactory(new PropertyValueFactory<>("nombrePropietario"));
        colHoraEntrada.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getFechaHoraEntrada().format(formatter)
                )
        );
        colTiempoTranscurrido.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        CalculadoraTarifa.formatearTiempo(cellData.getValue().calcularTiempoTranscurrido())
                )
        );

        tableVehiculosDentro.setItems(listaVehiculos);
    }

    private void configurarComboBox() {
        cmbTipoVehiculo.setItems(FXCollections.observableArrayList(TipoVehiculo.values()));
    }

    private void mostrarInformacionUsuario() {
        SessionManager session = SessionManager.getInstance();
        lblUsuario.setText("Usuario: " + session.getNombreUsuario() + " (" +
                session.getUsuarioActual().getRol() + ")");
    }

    @FXML
    private void handleRegistrarEntrada() {
        try {
            // Obtener datos del formulario
            String placa = txtPlaca.getText().trim().toUpperCase();
            TipoVehiculo tipo = cmbTipoVehiculo.getValue();
            String marca = txtMarca.getText().trim();
            String propietario = txtPropietario.getText().trim();
            Long usuarioId = SessionManager.getInstance().getUsuarioId();

            // Registrar entrada
            Registro registro = registroService.registrarEntrada(placa, tipo, marca, propietario, usuarioId);

            mostrarExito("✓ Vehículo registrado exitosamente. Placa: " + registro.getPlaca());
            limpiarFormulario();
            cargarDatos();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al registrar entrada: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegistrarSalida() {
        Registro registroSeleccionado = tableVehiculosDentro.getSelectionModel().getSelectedItem();

        if (registroSeleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla");
            return;
        }

        try {
            Long usuarioId = SessionManager.getInstance().getUsuarioId();
            Registro registroActualizado = registroService.registrarSalida(
                    registroSeleccionado.getPlaca(),
                    usuarioId
            );

            // Mostrar diálogo de cobro
            mostrarDialogoCobro(registroActualizado);

            cargarDatos();

        } catch (Exception e) {
            mostrarError("Error al registrar salida: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarDialogoCobro(Registro registro) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resumen de Cobro");
        alert.setHeaderText("Vehículo: " + registro.getPlaca());

        String contenido = String.format(
                "Tipo: %s\n" +
                        "Propietario: %s\n\n" +
                        "Hora de Entrada: %s\n" +
                        "Hora de Salida: %s\n\n" +
                        "Tiempo de Permanencia: %s\n" +
                        "Tarifa por Hora: %s\n\n" +
                        "═══════════════════════════\n" +
                        "TOTAL A COBRAR: %s\n" +
                        "═══════════════════════════",
                registro.getTipoVehiculo().getNombre(),
                registro.getNombrePropietario(),
                registro.getFechaHoraEntrada().format(formatter),
                registro.getFechaHoraSalida().format(formatter),
                CalculadoraTarifa.formatearTiempo(registro.getTiempoPermanenciaMinutos()),
                CalculadoraTarifa.formatearDinero(registro.getTarifaPorHora()),
                CalculadoraTarifa.formatearDinero(registro.getMontoCobrado())
        );

        alert.setContentText(contenido);
        alert.showAndWait();
    }

    @FXML
    private void handleAnular() {
        Registro registroSeleccionado = tableVehiculosDentro.getSelectionModel().getSelectedItem();

        if (registroSeleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla");
            return;
        }

        // Confirmación
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Anulación");
        confirmacion.setHeaderText("¿Está seguro de anular el registro?");
        confirmacion.setContentText("Placa: " + registroSeleccionado.getPlaca());

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            // Pedir observación
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Motivo de Anulación");
            dialog.setHeaderText("Ingrese el motivo de la anulación:");
            dialog.setContentText("Motivo:");

            Optional<String> observacion = dialog.showAndWait();

            if (observacion.isPresent()) {
                registroService.anularRegistro(registroSeleccionado.getId(), observacion.get());
                mostrarExito("✓ Registro anulado exitosamente");
                cargarDatos();
            }
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void handleRefrescar() {
        cargarDatos();
        mostrarInfo("Datos actualizados");
    }

    @FXML
    private void handleCerrarSesion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cerrar Sesión");
        confirmacion.setHeaderText("¿Está seguro de cerrar sesión?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            SessionManager.getInstance().cerrarSesion();
            Stage stage = (Stage) lblUsuario.getScene().getWindow();
            stage.close();
            System.exit(0);
        }
    }

    private void cargarDatos() {
        listaVehiculos.clear();
        listaVehiculos.addAll(registroService.obtenerVehiculosDentro());

        // Actualizar contador
        long ocupados = registroService.contarEspaciosOcupados();
        int capacidad = registroService.getCapacidadMaxima();
        lblEspaciosOcupados.setText(String.format("%d / %d espacios ocupados", ocupados, capacidad));
    }

    private void limpiarFormulario() {
        txtPlaca.clear();
        cmbTipoVehiculo.setValue(null);
        txtMarca.clear();
        txtPropietario.clear();
        txtPlaca.requestFocus();
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
    }

    private void iniciarActualizacionAutomatica() {
        // Actualizar tabla cada 30 segundos
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000); // 30 segundos
                    javafx.application.Platform.runLater(this::cargarDatos);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}