package com.empresaduoc.smartphonestore.app;

import com.empresaduoc.smartphonestore.dao.MarcaDAOImpl;
import com.empresaduoc.smartphonestore.dao.SmartphoneDAOImpl;
import com.empresaduoc.smartphonestore.exception.AccesoDatosException;
import com.empresaduoc.smartphonestore.repository.SmartphoneRepository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de arranque. Ciclo de vida de JavaFX: init() -> start() -> stop().
 * Es el UNICO lugar donde se conocen los DAO concretos: aqui se arma el Repository
 * y desde aqui nadie mas necesita saber que existe JDBC.
 */
public class MainApp extends Application {

    @Override
    public void init() {
        System.out.println("Iniciando SmartPhone Store...");
    }

    @Override
    public void start(Stage stage) throws IOException {
        try {
            // Inyeccion de dependencias: el Repository recibe los DAO ya creados
            SmartphoneRepository repositorio =
                    new SmartphoneRepository(new SmartphoneDAOImpl(), new MarcaDAOImpl());
            AppContext.setRepositorio(repositorio);
            System.out.println("Smartphones cargados: " + repositorio.getSmartphones().size());
            System.out.println("Marcas cargadas: " + repositorio.getMarcas().size());
        } catch (AccesoDatosException e) {
            mostrarErrorYSalir(e);
            return;
        }

        AppNavigator.setStage(stage);
        AppNavigator.showView("lista-view.fxml", "SmartPhone Store");
        stage.show();
    }

    @Override
    public void stop() {
        System.out.println("Aplicacion cerrada");
    }

    private void mostrarErrorYSalir(AccesoDatosException e) {
        System.err.println("Error de base de datos: " + e.getCause());
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("SmartPhone Store");
        alerta.setHeaderText("No se pudo iniciar la aplicación");
        alerta.setContentText(e.getMessage());
        alerta.showAndWait();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
