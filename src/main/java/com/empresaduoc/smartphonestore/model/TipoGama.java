package com.empresaduoc.smartphonestore.model;

/** Gama del smartphone: define de que subclase es el objeto. */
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

    /** Convierte el texto guardado en la base de datos al enum. */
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
