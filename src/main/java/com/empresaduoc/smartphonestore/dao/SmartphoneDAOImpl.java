package com.empresaduoc.smartphonestore.dao;

import com.empresaduoc.smartphonestore.exception.ValidacionException;
import com.empresaduoc.smartphonestore.model.EstadoSmartphone;
import com.empresaduoc.smartphonestore.model.GamaAlta;
import com.empresaduoc.smartphonestore.model.GamaBaja;
import com.empresaduoc.smartphonestore.model.GamaMedia;
import com.empresaduoc.smartphonestore.model.Marca;
import com.empresaduoc.smartphonestore.model.Smartphone;
import com.empresaduoc.smartphonestore.model.TipoGama;
import com.empresaduoc.smartphonestore.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC del DAO de smartphones.
 * Es la UNICA clase (junto con MarcaDAOImpl) que contiene sentencias SQL.
 * Todas las consultas usan PreparedStatement (con "?") para evitar inyeccion SQL,
 * y try-with-resources para que conexion, sentencia y resultado se cierren solos.
 */
public class SmartphoneDAOImpl implements SmartphoneDAO {

    // Una sola consulta trae todo: LEFT JOIN a las tres tablas de gama (solo una tendra datos por fila)
    private static final String SQL_LISTAR =
            "SELECT s.codigo, s.modelo, s.precio_base, s.almacenamiento_gb, s.gama, s.estado, "
          + "       m.id_marca, m.nombre AS marca_nombre, m.pais_origen, "
          + "       b.bateria_mah, b.pantalla_pulgadas, "
          + "       md.ram_gb AS media_ram, md.camara_mp, "
          + "       a.ram_gb AS alta_ram, a.tipo_pantalla "
          + "FROM smartphone s "
          + "JOIN marca m ON m.id_marca = s.id_marca "
          + "LEFT JOIN gama_baja  b  ON b.codigo  = s.codigo "
          + "LEFT JOIN gama_media md ON md.codigo = s.codigo "
          + "LEFT JOIN gama_alta  a  ON a.codigo  = s.codigo "
          + "ORDER BY s.codigo";

    private static final String SQL_EXISTE =
            "SELECT 1 FROM smartphone WHERE codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO smartphone (codigo, modelo, precio_base, almacenamiento_gb, gama, estado, id_marca) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE smartphone SET modelo = ?, precio_base = ?, almacenamiento_gb = ?, "
          + "gama = ?, estado = ?, id_marca = ? WHERE codigo = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM smartphone WHERE codigo = ?";

    // ------------------------------------------------------------------ lectura

    @Override
    public List<Smartphone> listarTodos() throws SQLException {
        List<Smartphone> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ------------------------------------------------------------------ escritura

    /** Dos INSERT (smartphone + su tabla de gama) dentro de una transaccion: o se guardan ambos o ninguno. */
    @Override
    public void insertar(Smartphone s) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                insertarBase(con, s);
                insertarGama(con, s);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Actualiza la tabla base y rehace la fila de gama. Se borra de las tres tablas de gama
     * y se inserta en la correcta, asi tambien funciona si el usuario cambia la gama.
     */
    @Override
    public void actualizar(Smartphone s) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
                    ps.setString(1, s.getModelo());
                    ps.setInt(2, s.getPrecioBase());
                    ps.setInt(3, s.getAlmacenamientoGb());
                    ps.setString(4, s.getGama().getEtiqueta());
                    ps.setString(5, s.getEstado().getEtiqueta());
                    ps.setInt(6, s.getMarca().getId());
                    ps.setString(7, s.getCodigo());
                    ps.executeUpdate();
                }
                for (String tabla : new String[] {"gama_baja", "gama_media", "gama_alta"}) {
                    try (PreparedStatement ps = con.prepareStatement("DELETE FROM " + tabla + " WHERE codigo = ?")) {
                        ps.setString(1, s.getCodigo());
                        ps.executeUpdate();
                    }
                }
                insertarGama(con, s);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Las filas de gama se borran solas (ON DELETE CASCADE en el script SQL). */
    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ apoyo

    private void insertarBase(Connection con, Smartphone s) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getModelo());
            ps.setInt(3, s.getPrecioBase());
            ps.setInt(4, s.getAlmacenamientoGb());
            ps.setString(5, s.getGama().getEtiqueta());
            ps.setString(6, s.getEstado().getEtiqueta());
            ps.setInt(7, s.getMarca().getId());
            ps.executeUpdate();
        }
    }

    /** Guarda los datos propios de la gama en SU tabla, segun la subclase del objeto. */
    private void insertarGama(Connection con, Smartphone s) throws SQLException {
        if (s instanceof GamaBaja baja) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO gama_baja (codigo, bateria_mah, pantalla_pulgadas) VALUES (?, ?, ?)")) {
                ps.setString(1, baja.getCodigo());
                ps.setInt(2, baja.getBateriaMah());
                ps.setDouble(3, baja.getPantallaPulgadas());
                ps.executeUpdate();
            }
        } else if (s instanceof GamaMedia media) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO gama_media (codigo, ram_gb, camara_mp) VALUES (?, ?, ?)")) {
                ps.setString(1, media.getCodigo());
                ps.setInt(2, media.getRamGb());
                ps.setInt(3, media.getCamaraMp());
                ps.executeUpdate();
            }
        } else if (s instanceof GamaAlta alta) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO gama_alta (codigo, ram_gb, tipo_pantalla) VALUES (?, ?, ?)")) {
                ps.setString(1, alta.getCodigo());
                ps.setInt(2, alta.getRamGb());
                ps.setString(3, alta.getTipoPantalla());
                ps.executeUpdate();
            }
        }
    }

    /** Convierte una fila del resultado en un objeto de la subclase correcta (GamaBaja, GamaMedia o GamaAlta). */
    private Smartphone mapear(ResultSet rs) throws SQLException {
        try {
            Marca marca = new Marca(rs.getInt("id_marca"), rs.getString("marca_nombre"), rs.getString("pais_origen"));
            String codigo = rs.getString("codigo");
            String modelo = rs.getString("modelo");
            int precioBase = rs.getInt("precio_base");
            int almacenamiento = rs.getInt("almacenamiento_gb");
            EstadoSmartphone estado = EstadoSmartphone.desdeEtiqueta(rs.getString("estado"));
            TipoGama gama = TipoGama.desdeEtiqueta(rs.getString("gama"));

            return switch (gama) {
                case BAJA -> new GamaBaja(codigo, modelo, precioBase, almacenamiento, estado, marca,
                        rs.getInt("bateria_mah"), rs.getDouble("pantalla_pulgadas"));
                case MEDIA -> new GamaMedia(codigo, modelo, precioBase, almacenamiento, estado, marca,
                        rs.getInt("media_ram"), rs.getInt("camara_mp"));
                case ALTA -> new GamaAlta(codigo, modelo, precioBase, almacenamiento, estado, marca,
                        rs.getInt("alta_ram"), rs.getString("tipo_pantalla"));
            };
        } catch (ValidacionException | IllegalArgumentException e) {
            // Un dato guardado en la base no cumple las reglas del modelo
            throw new SQLException("Dato inconsistente en la base de datos: " + e.getMessage(), e);
        }
    }
}
