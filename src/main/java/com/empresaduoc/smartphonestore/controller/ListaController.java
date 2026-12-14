package com.empresaduoc.smartphonestore.controller;

import com.empresaduoc.smartphonestore.app.AppContext;
import com.empresaduoc.smartphonestore.app.AppNavigator;
import com.empresaduoc.smartphonestore.exception.AccesoDatosException;
import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.EstadoSmartphone;
import com.empresaduoc.smartphonestore.model.Smartphone;
import com.empresaduoc.smartphonestore.model.TipoGama;
import com.empresaduoc.smartphonestore.repository.SmartphoneRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class ListaController {

    private static final String FILTRO_TODOS = "Todos";
    private static final NumberFormat FORMATO_PESOS = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroGama;
    @FXML private Button btnLimpiarFiltros;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminar;

    @FXML private TableView<Smartphone> tblSmartphones;
    @FXML private TableColumn<Smartphone, String> colCodigo;
    @FXML private TableColumn<Smartphone, String> colMarca;
    @FXML private TableColumn<Smartphone, String> colModelo;
    @FXML private TableColumn<Smartphone, String> colGama;
    @FXML private TableColumn<Smartphone, String> colEstado;
    @FXML private TableColumn<Smartphone, String> colPrecioVenta;

    @FXML private Label lblTotalRegistros;
    @FXML private Label lblSumaValores;
    @FXML private Label lblMensajeEstado;

    private final SmartphoneRepository repositorio = AppContext.getRepositorio();
    private FilteredList<Smartphone> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        actualizarIndicadores();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colMarca.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreMarca()));
        colModelo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getModelo()));
        colGama.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado().getEtiqueta()));
        colPrecioVenta.setCellValueFactory(dato ->
                new SimpleStringProperty(formatearMoneda(dato.getValue().getPrecioVenta())));
    }

    private void configurarFiltros() {
        cmbFiltroGama.setItems(FXCollections.observableArrayList(
                FILTRO_TODOS,
                TipoGama.BAJA.getEtiqueta(),
                TipoGama.MEDIA.getEtiqueta(),
                TipoGama.ALTA.getEtiqueta()
        ));
        cmbFiltroGama.setValue(FILTRO_TODOS);

        listaFiltrada = new FilteredList<>(repositorio.getSmartphones(), p -> true);
        tblSmartphones.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroGama.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String gamaSeleccionada = cmbFiltroGama.getValue();

        listaFiltrada.setPredicate(equipo -> {
            boolean coincideTexto = texto.isEmpty()
                    || equipo.getCodigo().toLowerCase().contains(texto)
                    || equipo.getNombreMarca().toLowerCase().contains(texto);

            boolean coincideGama = gamaSeleccionada == null
                    || FILTRO_TODOS.equals(gamaSeleccionada)
                    || equipo.getTipo().equalsIgnoreCase(gamaSeleccionada);

            return coincideTexto && coincideGama;
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int total = listaFiltrada.size();
        int suma = listaFiltrada.stream()
                .mapToInt(Smartphone::getPrecioVenta)
                .sum();

        lblTotalRegistros.setText(String.valueOf(total));
        lblSumaValores.setText(formatearMoneda(suma));
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroGama.setValue(FILTRO_TODOS);
        lblMensajeEstado.setText("Filtros limpiados.");
    }

    @FXML
    private void onNuevo() {
        try {
            AppNavigator.showView("form-view.fxml", "SmartPhone Store — Nuevo Smartphone");
        } catch (IOException e) {
            lblMensajeEstado.setText("Error al abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Smartphone seleccionado = tblSmartphones.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensajeEstado.setText("Seleccione un smartphone de la tabla para editar.");
            return;
        }

        // Regla R1: un elemento en el último estado no puede editarse
        if (seleccionado.getEstado().esUltimo()) {
            lblMensajeEstado.setText("No se puede editar " + seleccionado.getCodigo()
                    + " porque ya se encuentra en estado " + seleccionado.getEstado().getEtiqueta() + ".");
            return;
        }

        try {
            FormController controlador = AppNavigator.showView("form-view.fxml", "SmartPhone Store — Editar Smartphone");
            controlador.cargarParaEdicion(seleccionado);
        } catch (IOException e) {
            lblMensajeEstado.setText("Error al abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Smartphone seleccionado = tblSmartphones.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensajeEstado.setText("Seleccione un smartphone para avanzar su estado.");
            return;
        }

        // Regla R1: solo avanza al siguiente estado en el orden definido
        if (seleccionado.getEstado().esUltimo()) {
            lblMensajeEstado.setText("El equipo " + seleccionado.getCodigo()
                    + " ya está en el último estado (" + seleccionado.getEstado().getEtiqueta() + ").");
            return;
        }

        EstadoSmartphone estadoAnterior = seleccionado.getEstado();
        try {
            // El Repository cambia el estado y lo guarda en la base de datos
            repositorio.avanzarEstado(seleccionado);
        } catch (ValidacionException | AccesoDatosException e) {
            lblMensajeEstado.setText(e.getMessage());
            return;
        }

        tblSmartphones.refresh();
        actualizarIndicadores();
        lblMensajeEstado.setText("Estado de " + seleccionado.getCodigo() + " actualizado: "
                + estadoAnterior.getEtiqueta() + " -> " + seleccionado.getEstado().getEtiqueta());
    }

    @FXML
    private void onEliminar() {
        Smartphone seleccionado = tblSmartphones.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensajeEstado.setText("Seleccione un smartphone de la tabla para eliminar.");
            return;
        }

        // Regla R1: un elemento en el último estado no puede eliminarse
        if (seleccionado.getEstado().esUltimo()) {
            lblMensajeEstado.setText("No se puede eliminar " + seleccionado.getCodigo()
                    + " porque ya se encuentra en estado " + seleccionado.getEstado().getEtiqueta() + ".");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar el smartphone seleccionado?");
        confirmacion.setContentText(seleccionado.getCodigo() + " — "
                + seleccionado.getNombreMarca() + " " + seleccionado.getModelo());

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionado);
                actualizarIndicadores();
                lblMensajeEstado.setText("Smartphone " + seleccionado.getCodigo() + " eliminado.");
            } catch (ValidacionException | AccesoDatosException e) {
                lblMensajeEstado.setText(e.getMessage());
            }
        }
    }

    private String formatearMoneda(int monto) {
        return "$ " + FORMATO_PESOS.format(monto);
    }
}
