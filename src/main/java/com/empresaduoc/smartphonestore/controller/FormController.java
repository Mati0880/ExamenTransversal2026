package com.empresaduoc.smartphonestore.controller;

import com.empresaduoc.smartphonestore.app.AppNavigator;
import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.EstadoSmartphone;
import com.empresaduoc.smartphonestore.model.GamaAlta;
import com.empresaduoc.smartphonestore.model.GamaBaja;
import com.empresaduoc.smartphonestore.model.GamaMedia;
import com.empresaduoc.smartphonestore.model.Marca;
import com.empresaduoc.smartphonestore.model.Smartphone;
import com.empresaduoc.smartphonestore.model.TipoGama;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class FormController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Integer> cmbAlmacenamiento;
    @FXML private ComboBox<TipoGama> cmbGama;

    @FXML private ComboBox<Marca> cmbMarca;
    @FXML private CheckBox chkNuevaMarca;
    @FXML private GridPane boxNuevaMarca;
    @FXML private TextField txtNuevaMarcaNombre;
    @FXML private TextField txtNuevaMarcaPais;

    @FXML private VBox boxGamaBaja;
    @FXML private TextField txtBateria;
    @FXML private TextField txtPantalla;

    @FXML private VBox boxGamaMedia;
    @FXML private ComboBox<Integer> cmbRamMedia;
    @FXML private TextField txtCamara;

    @FXML private VBox boxGamaAlta;
    @FXML private ComboBox<Integer> cmbRamAlta;
    @FXML private ComboBox<String> cmbTipoPantalla;

    @FXML private Label lblMensaje;
    @FXML private Button btnVolver;
    @FXML private Button btnGuardar;

    private Smartphone smartphoneEnEdicion;

    @FXML
    public void initialize() {
        cmbAlmacenamiento.setItems(FXCollections.observableArrayList(Smartphone.ALMACENAMIENTOS));
        cmbGama.setItems(FXCollections.observableArrayList(TipoGama.values()));

        // TODO: reemplazar DatosTemporales.getMarcas() por el Repository del backend
        cmbMarca.setItems(DatosTemporales.getMarcas());

        cmbRamMedia.setItems(FXCollections.observableArrayList(GamaMedia.RAM_VALIDAS));
        cmbRamAlta.setItems(FXCollections.observableArrayList(GamaAlta.RAM_VALIDAS));
        cmbTipoPantalla.setItems(FXCollections.observableArrayList(GamaAlta.TIPOS_PANTALLA));

        actualizarCamposPorGama(null);
        onToggleNuevaMarca();
    }

    public void cargarParaEdicion(Smartphone equipo) {
        this.smartphoneEnEdicion = equipo;
        lblTituloForm.setText("Editar Smartphone — " + equipo.getCodigo());

        // RF4: el identificador se muestra cargado pero no es editable
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true);
        txtModelo.setText(equipo.getModelo());
        txtPrecioBase.setText(String.valueOf(equipo.getPrecioBase()));
        cmbAlmacenamiento.setValue(equipo.getAlmacenamientoGb());
        cmbMarca.setValue(equipo.getMarca());
        cmbGama.setValue(equipo.getGama());
        actualizarCamposPorGama(equipo.getGama());

        if (equipo instanceof GamaBaja baja) {
            txtBateria.setText(String.valueOf(baja.getBateriaMah()));
            txtPantalla.setText(String.valueOf(baja.getPantallaPulgadas()));
        } else if (equipo instanceof GamaMedia media) {
            cmbRamMedia.setValue(media.getRamGb());
            txtCamara.setText(String.valueOf(media.getCamaraMp()));
        } else if (equipo instanceof GamaAlta alta) {
            cmbRamAlta.setValue(alta.getRamGb());
            cmbTipoPantalla.setValue(alta.getTipoPantalla());
        }
    }

    @FXML
    private void onCambioGama() {
        actualizarCamposPorGama(cmbGama.getValue());
    }

    // RF6: solo quedan habilitados los campos propios de la gama elegida
    private void actualizarCamposPorGama(TipoGama gama) {
        boxGamaBaja.setDisable(gama != TipoGama.BAJA);
        boxGamaMedia.setDisable(gama != TipoGama.MEDIA);
        boxGamaAlta.setDisable(gama != TipoGama.ALTA);
    }

    @FXML
    private void onToggleNuevaMarca() {
        boolean registrarNueva = chkNuevaMarca.isSelected();
        boxNuevaMarca.setDisable(!registrarNueva);
        cmbMarca.setDisable(registrarNueva);
    }

    @FXML
    private void onGuardar() {
        lblMensaje.setText("");

        try {
            TipoGama gama = cmbGama.getValue();
            if (gama == null) {
                throw new ValidacionException("Debe seleccionar una gama.");
            }

            Integer almacenamiento = cmbAlmacenamiento.getValue();
            if (almacenamiento == null) {
                throw new ValidacionException("Debe seleccionar el almacenamiento (GB).");
            }

            int precioBase = parsearEntero(txtPrecioBase.getText(), "El precio base");
            Marca marcaValidada = validarMarca();

            EstadoSmartphone estado = (smartphoneEnEdicion != null)
                    ? smartphoneEnEdicion.getEstado()
                    : EstadoSmartphone.DISPONIBLE;

            Smartphone construido = construirSmartphone(
                    txtCodigo.getText(),
                    txtModelo.getText(),
                    precioBase,
                    almacenamiento,
                    estado,
                    marcaValidada,
                    gama
            );

            // C5: validar que el código no esté repetido al registrar uno nuevo
            if (smartphoneEnEdicion == null && DatosTemporales.existeCodigo(construido.getCodigo())) {
                throw new ValidacionException("Ya existe un smartphone registrado con el código " + construido.getCodigo() + ".");
            }

            // Persistir la marca nueva solo cuando todas las validaciones del formulario pasaron (RF1)
            if (chkNuevaMarca.isSelected()) {
                // TODO: reemplazar por registro de marca mediante el Repository del backend
                Marca marcaGuardada = DatosTemporales.agregarMarca(
                        marcaValidada.getNombre(),
                        marcaValidada.getPaisOrigen()
                );
                construido.setMarca(marcaGuardada);
            }

            // TODO: reemplazar por guardar/actualizar mediante el Repository del backend
            if (smartphoneEnEdicion == null) {
                DatosTemporales.agregarSmartphone(construido);
            } else {
                DatosTemporales.actualizarSmartphone(smartphoneEnEdicion, construido);
            }

            volverAlListado();

        } catch (ValidacionException e) {
            lblMensaje.setText(e.getMessage());
        } catch (IOException e) {
            lblMensaje.setText("Error al volver al listado: " + e.getMessage());
        }
    }

    private Marca validarMarca() throws ValidacionException {
        if (chkNuevaMarca.isSelected()) {
            Marca nueva = new Marca(txtNuevaMarcaNombre.getText(), txtNuevaMarcaPais.getText());
            for (Marca existente : DatosTemporales.getMarcas()) {
                if (existente.getNombre().equalsIgnoreCase(nueva.getNombre())) {
                    throw new ValidacionException("Ya existe una marca registrada con el nombre '" + nueva.getNombre() + "'.");
                }
            }
            return nueva;
        }

        Marca seleccionada = cmbMarca.getValue();
        if (seleccionada == null) {
            throw new ValidacionException("Debe seleccionar una marca o registrar una nueva.");
        }
        return seleccionada;
    }

    private Smartphone construirSmartphone(String codigo, String modelo, int precioBase,
                                           int almacenamiento, EstadoSmartphone estado,
                                           Marca marca, TipoGama gama) throws ValidacionException {
        return switch (gama) {
            case BAJA -> {
                int bateria = parsearEntero(txtBateria.getText(), "La batería (mAh)");
                double pantalla = parsearDecimal(txtPantalla.getText(), "La pantalla (pulgadas)");
                yield new GamaBaja(codigo, modelo, precioBase, almacenamiento, estado, marca, bateria, pantalla);
            }
            case MEDIA -> {
                Integer ram = cmbRamMedia.getValue();
                if (ram == null) {
                    throw new ValidacionException("Debe seleccionar la memoria RAM (GB) para Gama Media.");
                }
                int camara = parsearEntero(txtCamara.getText(), "La cámara (MP)");
                yield new GamaMedia(codigo, modelo, precioBase, almacenamiento, estado, marca, ram, camara);
            }
            case ALTA -> {
                Integer ram = cmbRamAlta.getValue();
                if (ram == null) {
                    throw new ValidacionException("Debe seleccionar la memoria RAM (GB) para Gama Alta.");
                }
                String tipoPantalla = cmbTipoPantalla.getValue();
                if (tipoPantalla == null) {
                    throw new ValidacionException("Debe seleccionar el tipo de pantalla para Gama Alta.");
                }
                yield new GamaAlta(codigo, modelo, precioBase, almacenamiento, estado, marca, ram, tipoPantalla);
            }
        };
    }

    private int parsearEntero(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero válido.");
        }
    }

    private double parsearDecimal(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número decimal válido (ej: 6.5).");
        }
    }

    @FXML
    private void onVolver() {
        try {
            volverAlListado();
        } catch (IOException e) {
            lblMensaje.setText("Error al volver al listado: " + e.getMessage());
        }
    }

    private void volverAlListado() throws IOException {
        AppNavigator.showView("lista-view.fxml", "SmartPhone Store");
    }
}