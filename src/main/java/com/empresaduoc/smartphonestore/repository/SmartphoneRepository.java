package com.empresaduoc.smartphonestore.repository;

import com.empresaduoc.smartphonestore.dao.MarcaDAO;
import com.empresaduoc.smartphonestore.dao.SmartphoneDAO;
import com.empresaduoc.smartphonestore.exception.AccesoDatosException;
import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.EstadoSmartphone;
import com.empresaduoc.smartphonestore.model.Marca;
import com.empresaduoc.smartphonestore.model.Smartphone;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.Comparator;

/**
 * Repository: guarda en memoria las colecciones con las que trabaja la aplicacion
 * y las mantiene sincronizadas con la base de datos a traves de los DAO.
 * Aqui viven las reglas de negocio de la variante R1 (avance de estado).
 *
 * Los DAO llegan por el constructor (inyeccion de dependencias): esta clase solo conoce las
 * INTERFACES, nunca las implementaciones con JDBC.
 */
public class SmartphoneRepository {

    private final SmartphoneDAO smartphoneDAO;
    private final MarcaDAO marcaDAO;
    private final ObservableList<Smartphone> smartphones;
    private final ObservableList<Marca> marcas;

    public SmartphoneRepository(SmartphoneDAO smartphoneDAO, MarcaDAO marcaDAO)
            throws AccesoDatosException {
        this.smartphoneDAO = smartphoneDAO;
        this.marcaDAO = marcaDAO;
        try {
            this.smartphones = FXCollections.observableArrayList(smartphoneDAO.listarTodos());
            this.marcas = FXCollections.observableArrayList(marcaDAO.listarTodas());
        } catch (SQLException e) {
            throw new AccesoDatosException(
                    "No se pudieron leer los datos. Verifique que MySQL este encendido en XAMPP "
                            + "y que la base smartphone_store exista.", e);
        }
    }

    // ------------------------------------------------------------------ consultas

    /** Lista de solo lectura: para modificarla hay que usar los metodos del repositorio. */
    public ObservableList<Smartphone> getSmartphones() {
        return FXCollections.unmodifiableObservableList(smartphones);
    }

    public ObservableList<Marca> getMarcas() {
        return FXCollections.unmodifiableObservableList(marcas);
    }

    /** Indica si ya hay un smartphone con ese codigo (C5). Sirve para validar antes de guardar. */
    public boolean existeCodigo(String codigo) {
        return indiceDe(codigo.trim().toUpperCase()) >= 0;
    }

    // ------------------------------------------------------------------ smartphones

    /** Registra un smartphone nuevo (RF1). El codigo no puede repetirse (C5). */
    public void registrar(Smartphone nuevo) throws ValidacionException, AccesoDatosException {
        try {
            if (smartphoneDAO.existeCodigo(nuevo.getCodigo())) {
                throw new ValidacionException("Ya existe un smartphone con el código " + nuevo.getCodigo() + ".");
            }
            smartphoneDAO.insertar(nuevo);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el smartphone en la base de datos.", e);
        }
        smartphones.add(nuevo);
    }

    /**
     * Reemplaza los datos de un smartphone (RF4).
     * R1: un smartphone en el ultimo estado (Vendido) no se puede editar,
     * y el estado NO se cambia desde aqui: solo con avanzarEstado().
     */
    public void actualizar(Smartphone nuevo) throws ValidacionException, AccesoDatosException {
        int posicion = indiceDe(nuevo.getCodigo());
        if (posicion < 0) {
            throw new ValidacionException("El smartphone " + nuevo.getCodigo() + " no existe.");
        }
        Smartphone actual = smartphones.get(posicion);
        if (actual.getEstado().esUltimo()) {
            throw new ValidacionException("Un smartphone vendido no se puede editar.");
        }
        nuevo.setEstado(actual.getEstado());   // el estado se conserva tal cual
        try {
            smartphoneDAO.actualizar(nuevo);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el smartphone en la base de datos.", e);
        }
        smartphones.set(posicion, nuevo);
    }

    /** R1: pasa el smartphone al siguiente estado del orden (Disponible -> Reservado -> Vendido). */
    public void avanzarEstado(Smartphone smartphone) throws ValidacionException, AccesoDatosException {
        EstadoSmartphone anterior = smartphone.getEstado();
        if (anterior.esUltimo()) {
            throw new ValidacionException("El smartphone ya está en el último estado (Vendido).");
        }
        smartphone.setEstado(anterior.siguiente());
        try {
            smartphoneDAO.actualizar(smartphone);
        } catch (SQLException e) {
            smartphone.setEstado(anterior);   // si la base falla, se deshace el cambio en memoria
            throw new AccesoDatosException("No se pudo cambiar el estado en la base de datos.", e);
        }
        int posicion = indiceDe(smartphone.getCodigo());
        if (posicion >= 0) {
            smartphones.set(posicion, smartphone);   // avisa a la tabla que la fila cambio
        }
    }

    /** RF5. R1: un smartphone vendido no se puede eliminar. */
    public void eliminar(Smartphone smartphone) throws ValidacionException, AccesoDatosException {
        if (smartphone.getEstado().esUltimo()) {
            throw new ValidacionException("Un smartphone vendido no se puede eliminar.");
        }
        try {
            smartphoneDAO.eliminar(smartphone.getCodigo());
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el smartphone de la base de datos.", e);
        }
        smartphones.removeIf(s -> s.getCodigo().equals(smartphone.getCodigo()));
    }

    // ------------------------------------------------------------------ marcas

    /** Registra una marca nueva sin salir del formulario (RF1). No se repiten nombres. */
    public Marca registrarMarca(Marca nueva) throws ValidacionException, AccesoDatosException {
        for (Marca existente : marcas) {
            if (existente.getNombre().equalsIgnoreCase(nueva.getNombre())) {
                throw new ValidacionException("La marca " + nueva.getNombre() + " ya está registrada.");
            }
        }
        try {
            Marca guardada = marcaDAO.insertar(nueva);
            marcas.add(guardada);
            marcas.sort(Comparator.comparing(Marca::getNombre, String.CASE_INSENSITIVE_ORDER));
            return guardada;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la marca en la base de datos.", e);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private int indiceDe(String codigo) {
        for (int i = 0; i < smartphones.size(); i++) {
            if (smartphones.get(i).getCodigo().equals(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
