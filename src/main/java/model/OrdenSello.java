package model;

public abstract class OrdenSello {
    private final String codigo;
    private String descripcion;
    private int cantidadUnidades;
    private String estado;
    private Comprador comprador;

    public OrdenSello(String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadUnidades = cantidadUnidades;
        this.estado = estado;
        this.comprador = comprador;
    }
    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        this.cantidadUnidades = cantidadUnidades;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        this.comprador = comprador;
    }

    public abstract double calcularValor();
    public String getNombreComprador() {
        return comprador.getNombre();
    }

    public String getTipo() {
        if (this instanceof SelloManual) {
            return "Manual";
        } else {
            return "Automatico";
        }
    }

    public double getValor() {
        return calcularValor();
    }
}