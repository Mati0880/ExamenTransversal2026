package com.empresaduoc.smartphonestore.model;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.util.Validaciones;

import java.util.List;

public class GamaAlta extends Smartphone implements Garantizable {

    public static final List<Integer> RAM_VALIDAS = List.of(8, 12, 16);
    public static final List<String> TIPOS_PANTALLA = List.of("OLED", "AMOLED", "LTPO");

    private static final int RECARGO_PORCENTAJE = 20;
    private static final int RAM_PREMIUM_GB = 16;
    private static final int EXTRA_RAM = 30_000;
    private static final int MESES_GARANTIA = 24;

    private int ramGb;
    private String tipoPantalla;

    public GamaAlta(String codigo, String modelo, int precioBase, int almacenamientoGb,
                    EstadoSmartphone estado, Marca marca,
                    int ramGb, String tipoPantalla) throws ValidacionException {
        super(codigo, modelo, precioBase, almacenamientoGb, estado, marca);
        setRamGb(ramGb);
        setTipoPantalla(tipoPantalla);
    }

    @Override
    public TipoGama getGama() {
        return TipoGama.ALTA;
    }

    @Override
    public int calcularPrecioVenta() {
        int precio = getPrecioBase() + getPrecioBase() * RECARGO_PORCENTAJE / 100;
        if (ramGb == RAM_PREMIUM_GB) {
            precio += EXTRA_RAM;
        }
        return precio;
    }

    @Override
    public int calcularMesesGarantia() {
        return MESES_GARANTIA;
    }

    public int getRamGb() {
        return ramGb;
    }

    public final void setRamGb(int ramGb) throws ValidacionException {
        this.ramGb = Validaciones.enLista(ramGb, RAM_VALIDAS, "La memoria RAM (GB)");
    }

    public String getTipoPantalla() {
        return tipoPantalla;
    }

    public final void setTipoPantalla(String tipoPantalla) throws ValidacionException {
        this.tipoPantalla = Validaciones.enLista(tipoPantalla, TIPOS_PANTALLA, "El tipo de pantalla");
    }
}
