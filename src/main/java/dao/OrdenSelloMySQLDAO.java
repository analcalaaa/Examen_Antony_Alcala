
package dao;

import conexion.ConexionBD;
import model.Comprador;
import model.OrdenSello;
import model.SelloManual;
import model.SelloAutomatico;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class OrdenSelloMySQLDAO implements OrdenSelloDAO {

    @Override
    public List<OrdenSello> listar() {
        List<OrdenSello> lista = new ArrayList<>();

        String query = "SELECT o.*, c.nombre, c.correo, " +
                "m.caracteres, m.material, a.tamaño, a.tinta " +
                "FROM orden_sello o " +
                "JOIN comprador c ON o.codigo_comprador = c.codigo_comprador " +
                "LEFT JOIN sello_manual m ON o.codigo = m.codigo " +
                "LEFT JOIN sello_automatico a ON o.codigo = a.codigo " +
                "ORDER BY o.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement bus = conexion.prepareStatement(query);
             ResultSet rs = bus.executeQuery()) {

            while (rs.next()) {

                Comprador comprador = new Comprador(
                        rs.getString("codigo_comprador"),
                        rs.getString("nombre"),
                        rs.getString("correo"));

                String tipo = rs.getString("tipo");
                OrdenSello orden;

                if ("SelloManual".equals(tipo)) {

                    orden = new SelloManual(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_unidades"),
                            rs.getString("estado"),
                            comprador,
                            rs.getInt("caracteres"),
                            rs.getString("material"));

                } else if ("SelloAutomatico".equals(tipo)) {

                    orden = new SelloAutomatico(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_unidades"),
                            rs.getString("estado"),
                            comprador,
                            rs.getString("tamaño"),
                            rs.getString("tinta"));

                } else {
                    throw new PersistenciaException("Tipo de sello desconocido");
                }

                lista.add(orden);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar ordenes", e);
        }

        return lista;
    }

    @Override
    public void guardar(OrdenSello orden) {

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                String tipo;

                if (orden instanceof SelloManual) {
                    tipo = "SelloManual";
                } else if (orden instanceof SelloAutomatico) {
                    tipo = "SelloAutomatico";
                } else {
                    throw new PersistenciaException("Tipo de sello desconocido");
                }

                String query = "INSERT INTO orden_sello(codigo,descripcion," +
                        "cantidad_unidades,estado,tipo,codigo_comprador) " +
                        "VALUES(?,?,?,?,?,?)";

                try (PreparedStatement ins = conexion.prepareStatement(query)) {

                    ins.setString(1, orden.getCodigo());
                    ins.setString(2, orden.getDescripcion());
                    ins.setInt(3, orden.getCantidadUnidades());
                    ins.setString(4, orden.getEstado());
                    ins.setString(5, tipo);
                    ins.setString(6, orden.getComprador().getCodigo());

                    int filas = ins.executeUpdate();

                    if (filas == 0) {
                        throw new PersistenciaException("No se pudo guardar la orden");
                    }
                }

                if (orden instanceof SelloManual) {

                    SelloManual manual = (SelloManual) orden;

                    query = "INSERT INTO sello_manual(codigo,caracteres,material) VALUES(?,?,?)";

                    try (PreparedStatement ins = conexion.prepareStatement(query)) {

                        ins.setString(1, manual.getCodigo());
                        ins.setInt(2, manual.getCaracteres());
                        ins.setString(3, manual.getMaterial());

                        int filas = ins.executeUpdate();

                        if (filas == 0) {
                            throw new PersistenciaException("No se pudo guardar el sello manual");
                        }
                    }

                } else {

                    SelloAutomatico automatico = (SelloAutomatico) orden;

                    query = "INSERT INTO sello_automatico(codigo,tamaño,tinta) VALUES(?,?,?)";

                    try (PreparedStatement ins = conexion.prepareStatement(query)) {

                        ins.setString(1, automatico.getCodigo());
                        ins.setString(2, automatico.getTamaño());
                        ins.setString(3, automatico.getTinta());

                        int filas = ins.executeUpdate();

                        if (filas == 0) {
                            throw new PersistenciaException("No se pudo guardar el sello automatico");
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw new PersistenciaException("Error al guardar orden", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error de base de datos al guardar orden", e);
        }
    }

    @Override
    public void actualizar(OrdenSello orden) {

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {

                String query = "UPDATE orden_sello SET descripcion=?, " +
                        "cantidad_unidades=?, estado=?, codigo_comprador=? " +
                        "WHERE codigo=?";

                try (PreparedStatement up = conexion.prepareStatement(query)) {

                    up.setString(1, orden.getDescripcion());
                    up.setInt(2, orden.getCantidadUnidades());
                    up.setString(3, orden.getEstado());
                    up.setString(4, orden.getComprador().getCodigo());
                    up.setString(5, orden.getCodigo());

                    int filas = up.executeUpdate();

                    if (filas == 0) {
                        throw new PersistenciaException("No se pudo actualizar la orden");
                    }
                }

                if (orden instanceof SelloManual) {

                    SelloManual manual = (SelloManual) orden;

                    query = "UPDATE sello_manual SET caracteres=?, material=? WHERE codigo=?";

                    try (PreparedStatement up = conexion.prepareStatement(query)) {

                        up.setInt(1, manual.getCaracteres());
                        up.setString(2, manual.getMaterial());
                        up.setString(3, manual.getCodigo());

                        int filas = up.executeUpdate();

                        if (filas == 0) {
                            throw new PersistenciaException("No se pudo actualizar el sello manual");
                        }
                    }

                } else if (orden instanceof SelloAutomatico) {

                    SelloAutomatico automatico = (SelloAutomatico) orden;

                    query = "UPDATE sello_automatico SET tamaño=?, tinta=? WHERE codigo=?";

                    try (PreparedStatement up = conexion.prepareStatement(query)) {

                        up.setString(1, automatico.getTamaño());
                        up.setString(2, automatico.getTinta());
                        up.setString(3, automatico.getCodigo());

                        int filas = up.executeUpdate();

                        if (filas == 0) {
                            throw new PersistenciaException("No se pudo actualizar el sello automatico");
                        }
                    }

                } else {
                    throw new PersistenciaException("Tipo de sello desconocido");
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw new PersistenciaException("Error al actualizar orden", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error de base de datos al actualizar orden", e);
        }
    }

    @Override
    public void eliminar(String codigo) {

        String query = "DELETE FROM orden_sello WHERE codigo=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement del = conexion.prepareStatement(query)) {

            del.setString(1, codigo);

            int filas = del.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar la orden");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar orden", e);
        }
    }
}
