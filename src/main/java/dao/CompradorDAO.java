package dao;

import model.Comprador;
import java.util.List;

public interface CompradorDAO {

    void guardar(Comprador comprador);

    Comprador buscarPorCodigo(String codigo);

    List<Comprador> listar();
}