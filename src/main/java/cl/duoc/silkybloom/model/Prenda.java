package cl.duoc.silkybloom.model;

public abstract class Prenda implements Confeccionable {

    private final String codigo;
    private String rutCliente;
    private String estilo;
    private String tipoTela;
    private String color;
    private double cantidadTela;
    private boolean accesorios;
    private String estado;

    public Prenda(String codigo, String rutCliente, String estilo,
                  String tipoTela, String color, double cantidadTela,
                  boolean accesorios) {

        if (codigo == null || !codigo.matches("PRE-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato PRE-0001.");
        }

        this.codigo = codigo;
        setRutCliente(rutCliente);
        setEstilo(estilo);
        setTipoTela(tipoTela);
        setColor(color);
        setCantidadTela(cantidadTela);
        setAccesorios(accesorios);
        this.estado = "Solicitado";
    }

    public String getCodigo() {
        return codigo;
    }

    // No existe setCodigo(): el identificador no se puede modificar.

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        if (rutCliente == null || rutCliente.isBlank()) {
            throw new IllegalArgumentException("Debe identificar al cliente.");
        }
        this.rutCliente = rutCliente.trim();
    }

    public String getEstilo() {
        return estilo;
    }

    public void setEstilo(String estilo) {
        if (!"Informal".equals(estilo) && !"Romántico".equals(estilo)
                && !"Elegante".equals(estilo)) {
            throw new IllegalArgumentException("Seleccione Informal, Romántico o Elegante.");
        }
        this.estilo = estilo;
    }

    public String getTipoTela() {
        return tipoTela;
    }

    public void setTipoTela(String tipoTela) {
        if (!"Algodón".equals(tipoTela) && !"Lino".equals(tipoTela)
                && !"Seda".equals(tipoTela)) {
            throw new IllegalArgumentException("Seleccione Algodón, Lino o Seda.");
        }
        this.tipoTela = tipoTela;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color == null || !color.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("El color debe tener el formato #RRGGBB.");
        }
        this.color = color;
    }

    public double getCantidadTela() {
        return cantidadTela;
    }

    public void setCantidadTela(double cantidadTela) {
        if (!Double.isFinite(cantidadTela) || cantidadTela < 0.5 || cantidadTela > 5.0) {
            throw new IllegalArgumentException("La cantidad de tela debe estar entre 0,5 y 5 metros.");
        }
        this.cantidadTela = cantidadTela;
    }

    public boolean isAccesorios() {
        return accesorios;
    }

    public void setAccesorios(boolean accesorios) {
        this.accesorios = accesorios;
    }

    public String getEstado() {
        return estado;
    }

    // Se reutiliza en las tres subclases.
    protected int calcularCostoTela() {
        int precioMetro;
        switch (tipoTela) {
            case "Algodón":
                precioMetro = 4000;
                break;
            case "Lino":
                precioMetro = 6000;
                break;
            case "Seda":
                precioMetro = 12000;
                break;
            default:
                throw new IllegalStateException("Tipo de tela no válido.");
        }
        return (int) Math.round(cantidadTela * precioMetro);
    }

    protected int calcularCostoAccesorios() {
        if (accesorios) {
            return 1500;
        }
        return 0;
    }

    // Cada tipo define su propio precio y su nombre.
    public abstract int calcularPrecio();

    public abstract String getTipo();

    // Implementación del comportamiento de la interfaz.
    @Override
    public void avanzarEstado() {
        switch (estado) {
            case "Solicitado":
                estado = "En confección";
                break;
            case "En confección":
                estado = "Terminado";
                break;
            case "Terminado":
                estado = "Entregado";
                break;
            default:
                throw new IllegalStateException("El pedido ya fue entregado.");
        }
    }
}
