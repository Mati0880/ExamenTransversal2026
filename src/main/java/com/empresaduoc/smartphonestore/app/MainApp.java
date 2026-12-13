package com.empresaduoc.smartphonestore.app;

import com.empresaduoc.smartphonestore.util.ConexionBD;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class MainApp extends Application {

    @Override
    public void init() {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conexion a la base de datos: OK");
        } catch (SQLException e) {
            System.err.println("No se pudo conectar a la base de datos: " + e.getMessage());
        }
    }
    @Override
    public void start(Stage stage) throws IOException {
        AppNavigator.setStage(stage);
        AppNavigator.showView("lista-view.fxml", "SmartPhone Store");
        stage.show();
    }
    @Override
    public void stop() {
        System.out.println("Aplicacion cerrada");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
