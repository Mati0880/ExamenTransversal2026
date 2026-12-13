package com.empresaduoc.smartphonestore.model;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.util.Validaciones;

/**
 * Entidad relacionada (C4): una marca tiene muchos smartphones,
 * y cada smartphone pertenece a una sola marca.
 */
public class Marca {

    private int id;                 // lo asigna la base de datos (AUTO_INCREMENT)
    private String nombre;
    private String paisOrigen;

    /** Marca ya existente (por ejemplo, leida desde la base de datos). */
    public Marca(int id, String nombre, String paisOrigen) throws ValidacionException {
        this.id = id;
        setNombre(nombre);
        setPaisOrigen(paisOrigen);
    }

    /** Sobrecarga del constructor: marca nueva, aun sin id. */
    public Marca(String nombre, String paisOrigen) throws ValidacionException {
        this(0, nombre, paisOrigen);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validaciones.textoObligatorio(nombre, "El nombre de la marca", 40);
    }

    public String getPaisOrigen() {
        return paisOrigen;
    }

    public final void setPaisOrigen(String paisOrigen) throws ValidacionException {
        this.paisOrigen = Validaciones.textoObligatorio(paisOrigen, "El país de origen", 40);
    }

    /** Lo usan los ComboBox para mostrar la marca. */
    @Override
    public String toString() {
        return nombre;
    }
}
