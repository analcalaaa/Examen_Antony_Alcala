package repository;

import dao.OrdenSelloDAO;
import model.OrdenSello;
import model.SelloManual;
import model.SelloAutomatico;
import java.util.List;
import java.util.ArrayList;

public class OrdenSelloRepository {

    private OrdenSelloDAO ordenSelloDAO;

    public OrdenSelloRepository(OrdenSelloDAO ordenSelloDAO) {
        this.ordenSelloDAO = ordenSelloDAO;
    }

    public List<OrdenSello> listar() {
        return ordenSelloDAO.listar();
    }

    public List<OrdenSello> listar(String busqueda) {
        List<OrdenSello> resultado = new ArrayList<>();

        busqueda = busqueda.toLowerCase().trim();

        for (OrdenSello orden : listar()) {
            if (orden.getCodigo().toLowerCase().contains(busqueda) ||
                    orden.getComprador().getNombre().toLowerCase().contains(busqueda)) {
                resultado.add(orden);
            }
        }

        return resultado;
    }

    public OrdenSello buscarPorCodigo(String codigo) {
        for (OrdenSello orden : listar()) {
            if (orden.getCodigo().equalsIgnoreCase(codigo)) {
                return orden;
            }
        }

        return null;
    }

    public void guardar(OrdenSello orden) {
        validar(orden);

        if (buscarPorCodigo(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("El codigo ya existe");
        }

        validarLimite(orden);
        ordenSelloDAO.guardar(orden);
    }

    public void actualizar(OrdenSello orden) {
        validar(orden);

        OrdenSello anterior = buscarPorCodigo(orden.getCodigo());

        if (anterior == null) {
            throw new IllegalArgumentException("La orden no existe");
        }

        if (anterior instanceof SelloManual && orden instanceof SelloAutomatico) {
            throw new IllegalArgumentException("No puede cambiar el tipo de sello");
        }

        if (anterior instanceof SelloAutomatico && orden instanceof SelloManual) {
            throw new IllegalArgumentException("No puede cambiar el tipo de sello");
        }

        validarLimite(orden);
        ordenSelloDAO.actualizar(orden);
    }

    public void eliminar(String codigo) {
        ordenSelloDAO.eliminar(codigo);
    }

    private void validar(OrdenSello orden) {

        if (orden.getCodigo() == null ||
                !orden.getCodigo().matches("SEL-[0-9]{4}")) {
            throw new IllegalArgumentException("El codigo debe tener el formato SEL-0001");
        }

        if (orden.getDescripcion() == null ||
                orden.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar una descripcion");
        }

        if (orden.getCantidadUnidades() < 1 ||
                orden.getCantidadUnidades() > 100) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 100");
        }

        if (!"Pendiente".equals(orden.getEstado()) &&
                !"En proceso".equals(orden.getEstado()) &&
                !"Finalizada".equals(orden.getEstado())) {
            throw new IllegalArgumentException("Estado no valido");
        }

        if (orden.getComprador() == null) {
            throw new IllegalArgumentException("Debe ingresar un comprador");
        }

        if (orden instanceof SelloManual) {

            SelloManual manual = (SelloManual) orden;

            if (manual.getCaracteres() < 1 ||
                    manual.getCaracteres() > 500) {
                throw new IllegalArgumentException("Los caracteres deben estar entre 1 y 500");
            }

            if (!"goma".equals(manual.getMaterial()) &&
                    !"polimero".equals(manual.getMaterial())) {
                throw new IllegalArgumentException("Material no valido");
            }

        } else if (orden instanceof SelloAutomatico) {

            SelloAutomatico automatico = (SelloAutomatico) orden;

            if (!"pequeño".equals(automatico.getTamaño()) &&
                    !"grande".equals(automatico.getTamaño())) {
                throw new IllegalArgumentException("Tamaño no valido");
            }

            if (!"negra".equals(automatico.getTinta()) &&
                    !"color".equals(automatico.getTinta())) {
                throw new IllegalArgumentException("Tinta no valida");
            }

        } else {
            throw new IllegalArgumentException("Tipo de sello no valido");
        }
    }


    private void validarLimite(OrdenSello orden) {

        int manuales = 0;
        int automaticos = 0;

        if ("Finalizada".equals(orden.getEstado())) {
            return;
        }

        for (OrdenSello actual : listar()) {

            if (!"Finalizada".equals(actual.getEstado()) &&
                    !actual.getCodigo().equalsIgnoreCase(orden.getCodigo())) {

                if (actual instanceof SelloManual) {
                    manuales++;
                } else if (actual instanceof SelloAutomatico) {
                    automaticos++;
                }
            }
        }

        if (orden instanceof SelloManual && manuales >= 10) {
            throw new IllegalArgumentException("Maximo 10 sellos manuales activos");
        }

        if (orden instanceof SelloAutomatico && automaticos >= 8) {
            throw new IllegalArgumentException("Maximo 8 sellos automaticos activos");
        }
    }
}