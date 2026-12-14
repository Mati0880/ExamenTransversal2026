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

public class MainApp extends Application {

    @Override
    public void init() {
        System.out.println("Iniciando SmartPhone Store...");
    }

    @Override
    public void start(Stage stage) throws IOException {

        try {
            SmartphoneRepository repositorio =
                    new SmartphoneRepository(
                            new SmartphoneDAOImpl(),
                            new MarcaDAOImpl()
                    );

            AppContext.setRepositorio(repositorio);

            System.out.println("Conexion a la base de datos: OK");

            System.out.println("Dispositivos cargados: "
                    + repositorio.getSmartphones().size());

        } catch (AccesoDatosException e) {
            mostrarErrorYSalir(e);
            return;
        }

        AppNavigator.setStage(stage);
        AppNavigator.showView(
                "lista-view.fxml",
                "SmartPhone Store"
        );

        stage.show();
    }

    @Override
    public void stop() {
        System.out.println("Aplicacion cerrada");
    }

    private void mostrarErrorYSalir(AccesoDatosException e) {

        System.err.println("Error de base de datos: "
                + e.getCause());

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("SmartPhone Store");
        alerta.setHeaderText("Error de conexion");
        alerta.setContentText(e.getMessage());
        alerta.showAndWait();

        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}