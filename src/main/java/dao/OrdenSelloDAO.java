package dao;

import model.OrdenSello;
import java.util.List;

public interface OrdenSelloDAO {

    List<OrdenSello> listar();

    void guardar(OrdenSello orden);

    void actualizar(OrdenSello orden);

    void eliminar(String codigo);
}