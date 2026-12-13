package com.empresaduoc.smartphonestore.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class AppNavigator {

    private static Stage stage;

    private AppNavigator() { }

    public static void setStage(Stage ventana) {
        stage = ventana;
    }

    public static <T> T showView(String fxml, String titulo) throws IOException {
        URL ubicacion = AppNavigator.class.getResource("/view/" + fxml);
        if (ubicacion == null) {
            throw new IOException("No se encontro la vista: /view/" + fxml);
        }

        FXMLLoader loader = new FXMLLoader(ubicacion);
        Parent raiz = loader.load();

        Scene escena = new Scene(raiz);
        URL estilos = AppNavigator.class.getResource("/view/styles.css");
        if (estilos != null) {
            escena.getStylesheets().add(estilos.toExternalForm());
        }

        stage.setScene(escena);
        stage.setTitle(titulo);
        return loader.getController();
    }
}
