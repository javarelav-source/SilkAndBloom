package cl.duoc.silkybloom.model;

public class Falda extends Prenda {

    private String corte;
    private boolean bajoRodilla;

    public Falda(String codigo, String rutCliente, String estilo,
                 String tipoTela, String color, double cantidadTela,
                 boolean accesorios, String corte, boolean bajoRodilla) {

        super(codigo, rutCliente, estilo, tipoTela, color, cantidadTela, accesorios);
        setCorte(corte);
        setBajoRodilla(bajoRodilla);
    }

    public String getCorte() {
        return corte;
    }

    public void setCorte(String corte) {
        if (!"Recto".equals(corte) && !"Acampanado".equals(corte)) {
            throw new IllegalArgumentException("Seleccione corte Recto o Acampanado.");
        }
        this.corte = corte;
    }

    public boolean isBajoRodilla() {
        return bajoRodilla;
    }

    public void setBajoRodilla(boolean bajoRodilla) {
        this.bajoRodilla = bajoRodilla;
    }

    @Override
    public int calcularPrecio() {
        int precio = calcularCostoTela() + 12000 + calcularCostoAccesorios();

        if (bajoRodilla) {
            precio += 3000;
        }

        return precio;
    }

    @Override
    public String getTipo() {
        return "Falda";
    }
}
