package repository;

import dao.CompradorDAO;
import model.Comprador;
import java.util.List;

public class CompradorRepository {

    private CompradorDAO compradorDAO;

    public CompradorRepository(CompradorDAO compradorDAO) {
        this.compradorDAO = compradorDAO;
    }

    public List<Comprador> listar() {
        return compradorDAO.listar();
    }

    public Comprador buscarPorCodigo(String codigo) {
        return compradorDAO.buscarPorCodigo(codigo);
    }

    public void guardar(Comprador comprador) {
        validar(comprador);

        if (buscarPorCodigo(comprador.getCodigo()) != null) {
            throw new IllegalArgumentException("El comprador ya existe");
        }

        compradorDAO.guardar(comprador);
    }

    private void validar(Comprador comprador) {

        String codigo = comprador.getCodigo();

        if (codigo == null || codigo.length() != 8 ||
                !codigo.startsWith("ENT-")) {
            throw new IllegalArgumentException("El codigo debe tener el formato ENT-0001");
        }

        for (int i = 4; i < codigo.length(); i++) {
            if (codigo.charAt(i) < '0' || codigo.charAt(i) > '9') {
                throw new IllegalArgumentException("El codigo debe terminar en cuatro numeros");
            }
        }

        if (comprador.getNombre() == null ||
                comprador.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un nombre");
        }

        if (comprador.getCorreo() == null ||
                !comprador.getCorreo().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Debe ingresar un correo valido");
        }
    }
}