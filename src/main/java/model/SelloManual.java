package model;

public class SelloManual extends OrdenSello implements Resumible {

    private int caracteres;
    private String material;

    public SelloManual(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador, int caracteres, String material) {
        super(codigo, descripcion, cantidadUnidades, estado, comprador);
        this.caracteres = caracteres;
        this.material = material;
    }

    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) {
        this.caracteres = caracteres;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public double calcularValor() {
        if (material.equals("goma")) {
            return getCantidadUnidades() * caracteres * 50;
        } else {
            return getCantidadUnidades() * caracteres * 150;
        }
    }

    @Override
    public String obtenerResumen() {
        return "Sello manual - Caracteres: " + caracteres
                + " - Material: " + material;
    }
}