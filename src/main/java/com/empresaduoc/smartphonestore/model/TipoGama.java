package com.empresaduoc.smartphonestore.model;

public enum TipoGama {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta");

    private final String etiqueta;

    TipoGama(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoGama desdeEtiqueta(String etiqueta) {
        for (TipoGama gama : values()) {
            if (gama.etiqueta.equalsIgnoreCase(etiqueta)) {
                return gama;
            }
        }
        throw new IllegalArgumentException("Gama desconocida: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
