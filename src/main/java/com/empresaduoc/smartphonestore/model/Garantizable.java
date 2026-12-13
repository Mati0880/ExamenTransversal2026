package com.empresaduoc.smartphonestore.model;

/**
 * Contrato comun (C3): los equipos que lo implementan ofrecen garantia extendida.
 * La interfaz solo dice QUE se calcula; cada gama decide CUANTO.
 */
public interface Garantizable {

    /** Meses de garantia que ofrece el equipo. */
    int calcularMesesGarantia();
}
