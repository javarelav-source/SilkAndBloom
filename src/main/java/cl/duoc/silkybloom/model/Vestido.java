package cl.duoc.silkybloom.model;

public class Vestido extends Prenda {

    private String tipoManga;
    private boolean cuello;
    private boolean bajoRodilla;

    public Vestido(String codigo, Cliente cliente, String estilo,
                   String tipoTela, String color, double cantidadTela,
                   boolean accesorios, String tipoManga,
                   boolean cuello, boolean bajoRodilla) {

        super(codigo, cliente, estilo, tipoTela, color, cantidadTela, accesorios);
        setTipoManga(tipoManga);
        setCuello(cuello);
        setBajoRodilla(bajoRodilla);
    }

    public String getTipoManga() {
        return tipoManga;
    }

    public void setTipoManga(String tipoManga) {
        if (!"Corta".equals(tipoManga) && !"Larga".equals(tipoManga)) {
            throw new IllegalArgumentException("Seleccione manga Corta o Larga.");
        }
        this.tipoManga = tipoManga;
    }

    public boolean isCuello() {
        return cuello;
    }

    public void setCuello(boolean cuello) {
        this.cuello = cuello;
    }

    public boolean isBajoRodilla() {
        return bajoRodilla;
    }

    public void setBajoRodilla(boolean bajoRodilla) {
        this.bajoRodilla = bajoRodilla;
    }

    @Override
    public int calcularPrecio() {
        int precio = calcularCostoTela() + 20000 + calcularCostoAccesorios();

        if ("Larga".equals(tipoManga)) {
            precio += 2000;
        }

        if (bajoRodilla) {
            precio += 4000;
        }

        if (cuello) {
            precio += 1500;
        }

        return precio;
    }

    @Override
    public String getTipo() {
        return "Vestido";
    }
}
