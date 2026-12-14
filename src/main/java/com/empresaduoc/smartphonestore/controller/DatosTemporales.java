package com.empresaduoc.smartphonestore.controller;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.EstadoSmartphone;
import com.empresaduoc.smartphonestore.model.GamaAlta;
import com.empresaduoc.smartphonestore.model.GamaBaja;
import com.empresaduoc.smartphonestore.model.GamaMedia;
import com.empresaduoc.smartphonestore.model.Marca;
import com.empresaduoc.smartphonestore.model.Smartphone;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public final class DatosTemporales {

    private static final ObservableList<Marca> MARCAS = FXCollections.observableArrayList();
    private static final ObservableList<Smartphone> SMARTPHONES = FXCollections.observableArrayList();
    private static int siguienteIdMarca = 1;

    static {
         try {
            Marca samsung = crearMarcaInicial("Samsung", "Corea del Sur");
            Marca apple = crearMarcaInicial("Apple", "Estados Unidos");
            Marca xiaomi = crearMarcaInicial("Xiaomi", "China");

            SMARTPHONES.add(new GamaBaja(
                    "SP-0001", "Redmi A3", 120_000, 64,
                    EstadoSmartphone.DISPONIBLE, xiaomi, 5000, 6.5
            ));
            SMARTPHONES.add(new GamaMedia(
                    "SP-0002", "Galaxy A55", 380_000, 128,
                    EstadoSmartphone.RESERVADO, samsung, 8, 64
            ));
            SMARTPHONES.add(new GamaAlta(
                    "SP-0003", "iPhone 15 Pro", 1_100_000, 256,
                    EstadoSmartphone.DISPONIBLE, apple, 8, "OLED"
            ));
        } catch (ValidacionException e) {
            System.err.println("Error al cargar datos de ejemplo: " + e.getMessage());
        }
    }

    private DatosTemporales() { }

    private static Marca crearMarcaInicial(String nombre, String pais) throws ValidacionException {
        Marca marca = new Marca(siguienteIdMarca++, nombre, pais);
        MARCAS.add(marca);
        return marca;
    }

    public static ObservableList<Marca> getMarcas() {
        return MARCAS;
    }

    public static ObservableList<Smartphone> getSmartphones() {
        return SMARTPHONES;
    }

    public static Marca agregarMarca(String nombre, String paisOrigen) throws ValidacionException {
        Marca nueva = new Marca(siguienteIdMarca, nombre, paisOrigen);
        for (Marca existente : MARCAS) {
            if (existente.getNombre().equalsIgnoreCase(nueva.getNombre())) {
                throw new ValidacionException("Ya existe una marca registrada con el nombre '" + nueva.getNombre() + "'.");
            }
        }
        siguienteIdMarca++;
        MARCAS.add(nueva);
        return nueva;
    }

    public static boolean existeCodigo(String codigo) {
        return SMARTPHONES.stream()
                .anyMatch(s -> s.getCodigo().equalsIgnoreCase(codigo));
    }

    public static void agregarSmartphone(Smartphone smartphone) {
        SMARTPHONES.add(smartphone);
    }

    public static void actualizarSmartphone(Smartphone anterior, Smartphone actualizado) {
        int indice = SMARTPHONES.indexOf(anterior);
        if (indice >= 0) {
            SMARTPHONES.set(indice, actualizado);
        }
    }

    public static void eliminarSmartphone(Smartphone smartphone) {
        SMARTPHONES.remove(smartphone);
    }
}