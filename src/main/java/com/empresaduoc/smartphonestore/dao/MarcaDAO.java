package com.empresaduoc.smartphonestore.dao;

import com.empresaduoc.smartphonestore.model.Marca;

import java.sql.SQLException;
import java.util.List;

public interface MarcaDAO {
    List<Marca> listarTodas() throws SQLException;
    Marca insertar(Marca marca) throws SQLException;
}
