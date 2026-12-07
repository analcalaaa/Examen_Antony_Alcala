
package dao;

import conexion.ConexionBD;
import model.Comprador;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class CompradorMySQLDAO implements CompradorDAO {

    @Override
    public void guardar(Comprador comprador) {
        String query = "INSERT INTO comprador(codigo_comprador,nombre,correo) VALUES(?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ins = conexion.prepareStatement(query)) {

            ins.setString(1, comprador.getCodigo());
            ins.setString(2, comprador.getNombre());
            ins.setString(3, comprador.getCorreo());

            int filas = ins.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se pudo guardar el comprador");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar comprador", e);
        }
    }

    @Override
    public Comprador buscarPorCodigo(String codigo) {
        Comprador comprador = null;
        String query = "SELECT * FROM comprador WHERE codigo_comprador=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement bus = conexion.prepareStatement(query)) {

            bus.setString(1, codigo);

            try (ResultSet rs = bus.executeQuery()) {
                if (rs.next()) {
                    comprador = new Comprador(
                            rs.getString("codigo_comprador"),
                            rs.getString("nombre"),
                            rs.getString("correo"));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar comprador", e);
        }

        return comprador;
    }

    @Override
    public List<Comprador> listar() {
        List<Comprador> lista = new ArrayList<>();
        String query = "SELECT * FROM comprador ORDER BY codigo_comprador";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement bus = conexion.prepareStatement(query);
             ResultSet rs = bus.executeQuery()) {

            while (rs.next()) {
                Comprador comprador = new Comprador(
                        rs.getString("codigo_comprador"),
                        rs.getString("nombre"),
                        rs.getString("correo"));

                lista.add(comprador);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar compradores", e);
        }

        return lista;
    }
}
