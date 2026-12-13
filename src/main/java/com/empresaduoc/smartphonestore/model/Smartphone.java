package com.empresaduoc.smartphonestore.model;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.util.Validaciones;

import java.util.List;
import java.util.regex.Pattern;

public abstract class Smartphone {

    public static final int PRECIO_MIN = 50_000;
    public static final int PRECIO_MAX = 2_500_000;
    public static final List<Integer> ALMACENAMIENTOS = List.of(64, 128, 256, 512);

    private static final Pattern FORMATO_CODIGO = Pattern.compile("SP-\\d{4}");

    private final String codigo;
    private String modelo;
    private int precioBase;
    private int almacenamientoGb;
    private EstadoSmartphone estado;
    private Marca marca;

    protected Smartphone(String codigo, String modelo, int precioBase, int almacenamientoGb,
                         EstadoSmartphone estado, Marca marca) throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setModelo(modelo);
        setPrecioBase(precioBase);
        setAlmacenamientoGb(almacenamientoGb);
        setMarca(marca);
        this.estado = (estado != null) ? estado : EstadoSmartphone.DISPONIBLE;
    }

    private static String validarCodigo(String codigo) throws ValidacionException {
        String limpio = Validaciones.textoObligatorio(codigo, "El código").toUpperCase();
        if (!FORMATO_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("El código debe tener el formato SP-0000 (por ejemplo, SP-0001).");
        }
        return limpio;
    }

    public abstract TipoGama getGama();

    public abstract int calcularPrecioVenta();


    public String getCodigo() {
        return codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public final void setModelo(String modelo) throws ValidacionException {
        this.modelo = Validaciones.textoObligatorio(modelo, "El modelo", 60);
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public final void setPrecioBase(int precioBase) throws ValidacionException {
        this.precioBase = Validaciones.enRango(precioBase, PRECIO_MIN, PRECIO_MAX, "El precio base");
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public final void setAlmacenamientoGb(int almacenamientoGb) throws ValidacionException {
        this.almacenamientoGb = Validaciones.enLista(almacenamientoGb, ALMACENAMIENTOS, "El almacenamiento (GB)");
    }

    public EstadoSmartphone getEstado() {
        return estado;
    }

    public void setEstado(EstadoSmartphone estado) {
        this.estado = estado;
    }

    public Marca getMarca() {
        return marca;
    }

    public final void setMarca(Marca marca) throws ValidacionException {
        if (marca == null) {
            throw new ValidacionException("Debe seleccionar una marca.");
        }
        this.marca = marca;
    }


    public String getTipo() {
        return getGama().getEtiqueta();
    }

    public String getNombreMarca() {
        return marca.getNombre();
    }

    public int getPrecioVenta() {
        return calcularPrecioVenta();
    }

    @Override
    public String toString() {
        return codigo + " - " + modelo;
    }
}
