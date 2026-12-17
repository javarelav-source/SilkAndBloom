package cl.duoc.silkybloom.model;

public class Cliente {

    private final int id;
    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private double busto;
    private double cintura;
    private double cadera;

    public Cliente(int id, String rut, String nombreCompleto,
                   String telefono, double busto,
                   double cintura, double cadera) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del cliente debe ser mayor a cero.");
        }

        this.id = id;
        this.rut = validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setBusto(busto);
        setCintura(cintura);
        setCadera(cadera);
    }

    public int getId() {
        return id;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingrese el nombre completo del cliente.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public double getBusto() {
        return busto;
    }

    public void setBusto(double busto) {
        validarMedida(busto, "Busto");
        this.busto = busto;
    }

    public double getCintura() {
        return cintura;
    }

    public void setCintura(double cintura) {
        validarMedida(cintura, "Cintura");
        this.cintura = cintura;
    }

    public double getCadera() {
        return cadera;
    }

    public void setCadera(double cadera) {
        validarMedida(cadera, "Cadera");
        this.cadera = cadera;
    }

    private String validarRut(String rut) {
        if (rut == null || !rut.trim().matches(
                "([0-9]{7,8}-?[0-9Kk]|[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9Kk])")) {
            throw new IllegalArgumentException(
                    "Ingrese un RUT con formato 12.345.678-5.");
        }

        String limpio = rut.trim()
                .replace(".", "")
                .replace("-", "")
                .toUpperCase();

        return limpio.substring(0, limpio.length() - 1)
                + "-" + limpio.charAt(limpio.length() - 1);
    }

    private void validarMedida(double medida, String nombre) {
        if (!Double.isFinite(medida) || medida < 30 || medida > 250) {
            throw new IllegalArgumentException(
                    nombre + ": la medida debe estar entre 30 y 250 cm.");
        }
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}