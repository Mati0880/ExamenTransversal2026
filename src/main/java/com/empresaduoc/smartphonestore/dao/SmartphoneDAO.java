package com.empresaduoc.smartphonestore.dao;

import com.empresaduoc.smartphonestore.model.Smartphone;

import java.sql.SQLException;
import java.util.List;

public interface SmartphoneDAO {
    List<Smartphone> listarTodos() throws SQLException;
    void insertar(Smartphone smartphone) throws SQLException;
    void actualizar(Smartphone smartphone) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
}
