package com.empresaduoc.smartphonestore.model;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.util.Validaciones;

import java.util.List;

public class GamaMedia extends Smartphone implements Garantizable {

    public static final List<Integer> RAM_VALIDAS = List.of(4, 6, 8);
    public static final int CAMARA_MIN = 12;
    public static final int CAMARA_MAX = 108;

    private static final int RECARGO_PORCENTAJE = 15;
    private static final int UMBRAL_CAMARA_MP = 64;
    private static final int EXTRA_CAMARA = 10_000;
    private static final int MESES_GARANTIA = 12;

    private int ramGb;
    private int camaraMp;

    public GamaMedia(String codigo, String modelo, int precioBase, int almacenamientoGb,
                     EstadoSmartphone estado, Marca marca,
                     int ramGb, int camaraMp) throws ValidacionException {
        super(codigo, modelo, precioBase, almacenamientoGb, estado, marca);
        setRamGb(ramGb);
        setCamaraMp(camaraMp);
    }

    @Override
    public TipoGama getGama() {
        return TipoGama.MEDIA;
    }

    @Override
    public int calcularPrecioVenta() {
        int precio = getPrecioBase() + getPrecioBase() * RECARGO_PORCENTAJE / 100;
        if (camaraMp > UMBRAL_CAMARA_MP) {
            precio += EXTRA_CAMARA;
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

    public int getCamaraMp() {
        return camaraMp;
    }

    public final void setCamaraMp(int camaraMp) throws ValidacionException {
        this.camaraMp = Validaciones.enRango(camaraMp, CAMARA_MIN, CAMARA_MAX, "La cámara (MP)");
    }
}
