package gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("=== Sistema de Parqueadero ===");
            System.out.println("Iniciando aplicación...");

            // Cargar vista de login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/views/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 550, 650);

            primaryStage.setTitle("Sistema de Parqueadero - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            System.out.println("✓ Aplicación iniciada correctamente");

        } catch (Exception e) {
            System.err.println("✗ Error al iniciar la aplicación");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}