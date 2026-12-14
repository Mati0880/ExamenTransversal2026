package com.empresaduoc.smartphonestore.dao;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.Marca;
import com.empresaduoc.smartphonestore.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implementacion JDBC del DAO de marcas (la entidad relacionada). */
public class MarcaDAOImpl implements MarcaDAO {

    private static final String SQL_LISTAR =
            "SELECT id_marca, nombre, pais_origen FROM marca ORDER BY nombre";

    private static final String SQL_INSERTAR =
            "INSERT INTO marca (nombre, pais_origen) VALUES (?, ?)";

    @Override
    public List<Marca> listarTodas() throws SQLException {
        List<Marca> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    lista.add(new Marca(rs.getInt("id_marca"), rs.getString("nombre"), rs.getString("pais_origen")));
                } catch (ValidacionException e) {
                    throw new SQLException("Dato inconsistente en la tabla marca: " + e.getMessage(), e);
                }
            }
        }
        return lista;
    }

    /** RETURN_GENERATED_KEYS permite leer el id que MySQL asigno (AUTO_INCREMENT). */
    @Override
    public Marca insertar(Marca marca) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, marca.getNombre());
            ps.setString(2, marca.getPaisOrigen());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    marca.setId(claves.getInt(1));
                }
            }
        }
        return marca;
    }
}
