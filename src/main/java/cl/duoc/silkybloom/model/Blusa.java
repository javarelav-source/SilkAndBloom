package cl.duoc.silkybloom.model;

public class Blusa extends Prenda {

    private String tipoManga;
    private boolean cuello;

    public Blusa(String codigo, Cliente cliente, String estilo,
                 String tipoTela, String color, double cantidadTela,
                 boolean accesorios, String tipoManga, boolean cuello) {

        super(codigo, cliente, estilo, tipoTela, color, cantidadTela, accesorios);
        setTipoManga(tipoManga);
        setCuello(cuello);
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

    @Override
    public int calcularPrecio() {
        int precio = calcularCostoTela() + 10000 + calcularCostoAccesorios();

        if ("Larga".equals(tipoManga)) {
            precio += 2000;
        }
        if (cuello) {
            precio += 1500;
        }

        return precio;
    }

    @Override
    public String getTipo() {
        return "Blusa";
    }
}
