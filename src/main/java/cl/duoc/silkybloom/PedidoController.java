package cl.duoc.silkybloom;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import cl.duoc.silkybloom.model.Cliente;
import cl.duoc.silkybloom.model.Prenda;
import cl.duoc.silkybloom.model.Blusa;
import cl.duoc.silkybloom.model.Falda;
import cl.duoc.silkybloom.model.Vestido;

import javafx.scene.control.TextField;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.beans.Observable;

import java.util.List;
import java.util.Locale;

import cl.duoc.silkybloom.dao.ClienteDAO;
import cl.duoc.silkybloom.dao.ClienteMySQLDAO;
import cl.duoc.silkybloom.dao.PrendaDAO;
import cl.duoc.silkybloom.dao.PrendaMySQLDAO;
import java.sql.SQLException;

public class PedidoController {

    private final ClienteDAO clienteDAO = new ClienteMySQLDAO();
    private final PrendaDAO prendaDAO = new PrendaMySQLDAO();

    @FXML private ComboBox<String> cmbPrenda, cmbEstilo, cmbTela;
    @FXML private ComboBox<String> cmbMangaBlusa, cmbCorteFalda, cmbMangaVestido;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TitledPane paneBlusa, paneFalda, paneVestido;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private VBox datosCliente;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtBusto;
    @FXML private TextField txtCintura;
    @FXML private TextField txtCadera;
    @FXML private TextField txtCantidadTela;

    @FXML private ColorPicker colorPrenda;

    @FXML private CheckBox chkCuelloBlusa;
    @FXML private CheckBox chkAccesoriosBlusa;

    @FXML private CheckBox chkLargoFalda;
    @FXML private CheckBox chkAccesoriosFalda;

    @FXML private CheckBox chkCuelloVestido;
    @FXML private CheckBox chkLargoVestido;
    @FXML private CheckBox chkAccesoriosVestido;

    @FXML private Label lblPrecio;

    @FXML private Label lblTitulo;
    @FXML private Label lblEstado;

    private Prenda pedidoRegistrado;
    private Prenda pedidoOriginal;


    @FXML
    private void initialize() {
        cmbPrenda.getItems().addAll("Blusa", "Falda", "Vestido");
        cmbEstilo.getItems().addAll("Informal", "Romántico", "Elegante");
        cmbTela.getItems().addAll("Algodón", "Lino", "Seda");
        cmbMangaBlusa.getItems().addAll("Corta", "Larga");
        cmbCorteFalda.getItems().addAll("Recto", "Acampanado");
        cmbMangaVestido.getItems().addAll("Corta", "Larga");
        cambiarPrenda();
        cambiarCliente();

        escucharCambios(
                txtNombre.textProperty(),
                txtRut.textProperty(),
                txtTelefono.textProperty(),
                txtBusto.textProperty(),
                txtCintura.textProperty(),
                txtCadera.textProperty(),
                txtCantidadTela.textProperty(),
                cmbCliente.valueProperty(),
                cmbPrenda.valueProperty(),
                cmbEstilo.valueProperty(),
                cmbTela.valueProperty(),
                cmbMangaBlusa.valueProperty(),
                cmbCorteFalda.valueProperty(),
                cmbMangaVestido.valueProperty(),
                colorPrenda.valueProperty(),
                chkNuevoCliente.selectedProperty(),
                chkCuelloBlusa.selectedProperty(),
                chkAccesoriosBlusa.selectedProperty(),
                chkLargoFalda.selectedProperty(),
                chkAccesoriosFalda.selectedProperty(),
                chkCuelloVestido.selectedProperty(),
                chkLargoVestido.selectedProperty(),
                chkAccesoriosVestido.selectedProperty()
        );

        cmbCliente.valueProperty().addListener(
                (observable, anterior, seleccionado) -> {

                    if (!chkNuevoCliente.isSelected()) {
                        mostrarCliente(seleccionado);
                    }
                }
        );
    }

    @FXML
    private void cambiarPrenda() {
        String prenda = cmbPrenda.getValue();
        configurarPanel(paneBlusa, "Blusa".equals(prenda));
        configurarPanel(paneFalda, "Falda".equals(prenda));
        configurarPanel(paneVestido, "Vestido".equals(prenda));
    }

    private void configurarPanel(TitledPane panel, boolean activo) {
        panel.setExpanded(activo);
        panel.setDisable(!activo);
    }

    @FXML
    private void cambiarCliente() {
        boolean nuevo = chkNuevoCliente.isSelected();
        datosCliente.setDisable(!nuevo);
        cmbCliente.setDisable(nuevo);
    }

    public void prepararFormulario(List<Cliente> clientes,
                                   String codigo) {

        cmbCliente.getItems().setAll(clientes);

        txtCodigo.setText(codigo);

        actualizarPrecio();
    }

    public void prepararEdicion(List<Cliente> clientes,
                                Prenda pedido) {

        this.pedidoOriginal = pedido;

        prepararFormulario(
                clientes,
                pedido.getCodigo()
        );

        lblTitulo.setText("Editar pedido");
        lblEstado.setText(pedido.getEstado());

        // Cargar los datos del cliente.

        chkNuevoCliente.setSelected(false);

        for (Cliente cliente : cmbCliente.getItems()) {

            if (cliente.getId() == pedido.getCliente().getId()) {

                cmbCliente.setValue(cliente);
                break;
            }
        }

        mostrarCliente(pedido.getCliente());

        cambiarCliente();

        // Cargar los datos comunes de la prenda.

        cmbPrenda.setValue(pedido.getTipo());
        cmbEstilo.setValue(pedido.getEstilo());
        cmbTela.setValue(pedido.getTipoTela());

        colorPrenda.setValue(Color.web(pedido.getColor()));

        txtCantidadTela.setText(
                String.valueOf(pedido.getCantidadTela())
        );


        if (pedido instanceof Blusa) {

            Blusa blusa = (Blusa) pedido;

            cmbMangaBlusa.setValue(blusa.getTipoManga());
            chkCuelloBlusa.setSelected(blusa.isCuello());
            chkAccesoriosBlusa.setSelected(blusa.isAccesorios());

        } else if (pedido instanceof Falda) {

            Falda falda = (Falda) pedido;

            cmbCorteFalda.setValue(falda.getCorte());
            chkLargoFalda.setSelected(falda.isBajoRodilla());
            chkAccesoriosFalda.setSelected(falda.isAccesorios());

        } else if (pedido instanceof Vestido) {

            Vestido vestido = (Vestido) pedido;

            cmbMangaVestido.setValue(vestido.getTipoManga());
            chkCuelloVestido.setSelected(vestido.isCuello());
            chkLargoVestido.setSelected(vestido.isBajoRodilla());
            chkAccesoriosVestido.setSelected(vestido.isAccesorios());
        }

        cambiarPrenda();

        actualizarPrecio();
    }

    public Prenda getPedidoRegistrado() {
        return pedidoRegistrado;
    }

    @FXML
    private void guardarPedido() {

        try {

            Prenda nuevoPedido = crearPrenda();

            // Mantener el estado original si estamos editando.
            if (pedidoOriginal != null) {

                while (!nuevoPedido.getEstado()
                        .equals(pedidoOriginal.getEstado())) {

                    nuevoPedido.avanzarEstado();
                }
            }

            // Registrar al cliente si todavía no existe.
            if (chkNuevoCliente.isSelected()) {

                Cliente clienteGuardado =
                        clienteDAO.registrar(nuevoPedido.getCliente());

                nuevoPedido.setCliente(clienteGuardado);

                cmbCliente.getItems().add(clienteGuardado);

                chkNuevoCliente.setSelected(false);

                cmbCliente.setValue(clienteGuardado);

                cambiarCliente();
            }

            boolean guardado;

            // Registrar o editar el pedido.
            if (pedidoOriginal == null) {

                guardado = prendaDAO.registrar(nuevoPedido);

            } else {

                guardado = prendaDAO.editar(nuevoPedido);
            }

            if (!guardado) {

                throw new SQLException(
                        "No se pudo guardar el pedido."
                );
            }

            pedidoRegistrado = nuevoPedido;

            cerrar();

        } catch (IllegalArgumentException e) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("Datos incorrectos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());

            alerta.showAndWait();

        } catch (SQLException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Error de base de datos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());

            alerta.showAndWait();
        }
    }

    private void mostrarCliente(Cliente cliente) {

        if (cliente != null) {

            txtNombre.setText(cliente.getNombreCompleto());
            txtRut.setText(cliente.getRut());
            txtTelefono.setText(cliente.getTelefono());

            txtBusto.setText(String.valueOf(cliente.getBusto()));
            txtCintura.setText(String.valueOf(cliente.getCintura()));
            txtCadera.setText(String.valueOf(cliente.getCadera()));
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) cmbPrenda.getScene().getWindow();
        ventana.close();
    }

    private double leerNumero(TextField campo, String nombre) {

        try {
            return Double.parseDouble(
                    campo.getText().trim().replace(",", ".")
            );

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese un número válido en " + nombre + ".");
        }
    }

    private Cliente obtenerCliente() {

        if (chkNuevoCliente.isSelected()) {

            Cliente cliente = new Cliente(
                    0,
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    leerNumero(txtBusto, "busto"),
                    leerNumero(txtCintura, "cintura"),
                    leerNumero(txtCadera, "cadera")
            );

            for (Cliente existente : cmbCliente.getItems()) {

                if (existente.getRut().equals(cliente.getRut())) {
                    throw new IllegalArgumentException(
                            "El cliente ya está registrado. Selecciónelo de la lista.");
                }
            }

            return cliente;

        } else {

            Cliente cliente = cmbCliente.getValue();

            if (cliente == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un cliente.");
            }

            return cliente;
        }
    }

    private String obtenerColor() {

        Color color = colorPrenda.getValue();

        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));
    }

    private Prenda crearPrenda() {

        Cliente cliente = obtenerCliente();

        String codigo = txtCodigo.getText();
        String estilo = cmbEstilo.getValue();
        String tela = cmbTela.getValue();
        String color = obtenerColor();

        double cantidadTela =
                leerNumero(txtCantidadTela, "cantidad de tela");

        String tipo = cmbPrenda.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una prenda.");
        }

        switch (tipo) {

            case "Blusa":
                return new Blusa(
                        codigo, cliente, estilo, tela, color,
                        cantidadTela,
                        chkAccesoriosBlusa.isSelected(),
                        cmbMangaBlusa.getValue(),
                        chkCuelloBlusa.isSelected()
                );

            case "Falda":
                return new Falda(
                        codigo, cliente, estilo, tela, color,
                        cantidadTela,
                        chkAccesoriosFalda.isSelected(),
                        cmbCorteFalda.getValue(),
                        chkLargoFalda.isSelected()
                );

            case "Vestido":
                return new Vestido(
                        codigo, cliente, estilo, tela, color,
                        cantidadTela,
                        chkAccesoriosVestido.isSelected(),
                        cmbMangaVestido.getValue(),
                        chkCuelloVestido.isSelected(),
                        chkLargoVestido.isSelected()
                );

            default:
                throw new IllegalArgumentException(
                        "Tipo de prenda no válido.");
        }
    }

    private void actualizarPrecio() {

        try {
            Prenda prenda = crearPrenda();

            lblPrecio.setText(
                    String.format(
                            Locale.forLanguageTag("es-CL"),
                            "$%,d",
                            prenda.calcularPrecio())
            );

        } catch (IllegalArgumentException e) {
            lblPrecio.setText("—");
        }
    }

    private void escucharCambios(Observable... campos) {

        for (Observable campo : campos) {
            campo.addListener(observable -> actualizarPrecio());
        }
    }
}
