package com.empresaduoc.smartphonestore.model;

public enum EstadoSmartphone {
    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido");

    private final String etiqueta;

    EstadoSmartphone(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimo() {
        return this == values()[values().length - 1];
    }

    public EstadoSmartphone siguiente() {
        return esUltimo() ? this : values()[ordinal() + 1];
    }

    public static EstadoSmartphone desdeEtiqueta(String etiqueta) {
        for (EstadoSmartphone estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(etiqueta)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
