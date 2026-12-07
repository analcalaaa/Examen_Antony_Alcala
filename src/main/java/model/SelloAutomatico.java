package model;

public class SelloAutomatico extends OrdenSello implements Resumible {

    private String tamaño;
    private String tinta;

    public SelloAutomatico(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador, String tamaño, String tinta) {
        super(codigo, descripcion, cantidadUnidades, estado, comprador);
        this.tamaño = tamaño;
        this.tinta = tinta;
    }

    public String getTamaño() {
        return tamaño;
    }

    public void setTamaño(String tamaño) {
        this.tamaño = tamaño;
    }

    public String getTinta() {
        return tinta;
    }

    public void setTinta(String tinta) {
        this.tinta = tinta;
    }

    @Override
    public double calcularValor() {
        double precio;

        if (tamaño.equals("pequeño")) {
            precio = 2000;
        } else {
            precio = 3500;
        }

        if (tinta.equals("color")) {
            precio = precio + 500;
        }

        return precio * getCantidadUnidades();
    }

    @Override
    public String obtenerResumen() {
        return "Sello automatico - Tamaño: " + tamaño
                + " - Tinta: " + tinta;
    }
}
