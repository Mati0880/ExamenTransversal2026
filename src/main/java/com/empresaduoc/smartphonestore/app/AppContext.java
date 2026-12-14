package com.empresaduoc.smartphonestore.app;

import com.empresaduoc.smartphonestore.repository.SmartphoneRepository;

public final class AppContext {

    private static SmartphoneRepository repositorio;

    private AppContext() { }

    public static void setRepositorio(SmartphoneRepository nuevo) {
        repositorio = nuevo;
    }

    public static SmartphoneRepository getRepositorio() {
        return repositorio;
    }
}
