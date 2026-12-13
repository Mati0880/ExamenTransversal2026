package com.empresaduoc.smartphonestore.model;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.util.Validaciones;

public class GamaBaja extends Smartphone {

    public static final int BATERIA_MIN = 3000;
    public static final int BATERIA_MAX = 6000;
    public static final double PANTALLA_MIN = 5.0;
    public static final double PANTALLA_MAX = 6.8;

    private static final int RECARGO_PORCENTAJE = 10;

    private int bateriaMah;
    private double pantallaPulgadas;

    public GamaBaja(String codigo, String modelo, int precioBase, int almacenamientoGb,
                    EstadoSmartphone estado, Marca marca,
                    int bateriaMah, double pantallaPulgadas) throws ValidacionException {
        super(codigo, modelo, precioBase, almacenamientoGb, estado, marca);
        setBateriaMah(bateriaMah);
        setPantallaPulgadas(pantallaPulgadas);
    }

    @Override
    public TipoGama getGama() {
        return TipoGama.BAJA;
    }

    @Override
    public int calcularPrecioVenta() {
        return getPrecioBase() + getPrecioBase() * RECARGO_PORCENTAJE / 100;
    }

    public int getBateriaMah() {
        return bateriaMah;
    }

    public final void setBateriaMah(int bateriaMah) throws ValidacionException {
        this.bateriaMah = Validaciones.enRango(bateriaMah, BATERIA_MIN, BATERIA_MAX, "La batería (mAh)");
    }

    public double getPantallaPulgadas() {
        return pantallaPulgadas;
    }

    public final void setPantallaPulgadas(double pantallaPulgadas) throws ValidacionException {
        this.pantallaPulgadas = Validaciones.enRango(pantallaPulgadas, PANTALLA_MIN, PANTALLA_MAX, "La pantalla (pulgadas)");
    }
}
