package cl.duoc.silkybloom;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

import cl.duoc.silkybloom.model.Cliente;
import cl.duoc.silkybloom.model.Prenda;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;

import java.util.Locale;

import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TextField;

import javafx.scene.control.ButtonType;
import java.util.Optional;

import cl.duoc.silkybloom.dao.ClienteDAO;
import cl.duoc.silkybloom.dao.ClienteMySQLDAO;
import cl.duoc.silkybloom.dao.PrendaDAO;
import cl.duoc.silkybloom.dao.PrendaMySQLDAO;
import java.sql.SQLException;

public class MainController {

    private final ClienteDAO clienteDAO = new ClienteMySQLDAO();

    private final PrendaDAO prendaDAO = new PrendaMySQLDAO();

    @FXML
    private Button btnNuevo;

    @FXML
    private TableView<Prenda> tblPedidos;

    @FXML
    private TableColumn<Prenda, String> colCodigo;
    @FXML
    private TableColumn<Prenda, String> colCliente;
    @FXML
    private TableColumn<Prenda, String> colPrenda;
    @FXML
    private TableColumn<Prenda, Double> colTela;
    @FXML
    private TableColumn<Prenda, String> colEstado;
    @FXML
    private TableColumn<Prenda, String> colPrecio;

    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;

    @FXML
    private Label lblMensaje;

    private ObservableList<Prenda> pedidos =
            FXCollections.observableArrayList();

    private ObservableList<Cliente> clientes =
            FXCollections.observableArrayList();


    @FXML private TextField txtBuscar;

    private FilteredList<Prenda> pedidosFiltrados;

    @FXML
    private void initialize() {

        colCodigo.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getCodigo()));

        colCliente.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getCliente().getNombreCompleto()));

        colPrenda.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getTipo()));

        colTela.setCellValueFactory(dato ->
                new ReadOnlyObjectWrapper<>(
                        dato.getValue().getCantidadTela()));

        colEstado.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getEstado()));

        colPrecio.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        String.format(
                                Locale.forLanguageTag("es-CL"),
                                "$%,d",
                                dato.getValue().calcularPrecio())));

        configurarBuscador();

        btnEliminar.disableProperty().bind(
                tblPedidos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        btnEditar.disableProperty().bind(
                tblPedidos.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        tblPedidos.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    actualizarBotonEstado();

                });

        actualizarBotonEstado();
        recargarDatos();

    }

    private boolean recargarDatos() {

        try {

            clientes.setAll(clienteDAO.listar());
            pedidos.setAll(prendaDAO.listar());

            btnNuevo.setDisable(false);

            return true;

        } catch (SQLException | IllegalArgumentException e) {

            clientes.clear();
            pedidos.clear();

            btnNuevo.setDisable(true);

            lblMensaje.setText(
                    "Error al cargar los datos: " + e.getMessage()
            );

            return false;
        }
    }

    private int calcularSiguienteCodigo() {

        int mayorCodigo = 0;

        for (Prenda pedido : pedidos) {

            int numero = Integer.parseInt(
                    pedido.getCodigo().substring(4)
            );

            if (numero > mayorCodigo) {
                mayorCodigo = numero;
            }
        }

        return mayorCodigo + 1;
    }

    private void configurarBuscador() {

        pedidosFiltrados = new FilteredList<>(pedidos, pedido -> true);

        txtBuscar.textProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> {

                    String busqueda = valorNuevo.trim()
                            .toLowerCase(Locale.ROOT);

                    pedidosFiltrados.setPredicate(pedido -> {

                        if (busqueda.isEmpty()) {
                            return true;
                        }

                        return pedido.getCodigo().toLowerCase(Locale.ROOT)
                                .contains(busqueda)

                                || pedido.getCliente().getNombreCompleto()
                                .toLowerCase(Locale.ROOT).contains(busqueda)

                                || pedido.getCliente().getRut()
                                .toLowerCase(Locale.ROOT).contains(busqueda);
                    });
                });

        SortedList<Prenda> pedidosOrdenados =
                new SortedList<>(pedidosFiltrados);

        pedidosOrdenados.comparatorProperty()
                .bind(tblPedidos.comparatorProperty());

        tblPedidos.setItems(pedidosOrdenados);
    }

    @FXML
    private void abrirPedido() {

        if (!recargarDatos()) {
            return;
        }

        int siguienteCodigo = calcularSiguienteCodigo();

        if (siguienteCodigo > 9999) {
            new Alert(Alert.AlertType.WARNING,
                    "Se alcanzó el límite de códigos disponibles.")
                    .showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(SilkAndBloomApplication.class.getResource("pedido-view.fxml"));
            Stage ventana = new Stage();
            ventana.initOwner(btnNuevo.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle("Silk & Bloom | Nuevo pedido");
            ventana.setScene(new Scene(loader.load()));
            PedidoController controlador = loader.getController();

            String codigo = String.format("PRE-%04d", siguienteCodigo);

            controlador.prepararFormulario(
                    clientes,
                    codigo
            );

            ventana.setMinWidth(800);
            ventana.setMinHeight(540);
            ventana.showAndWait();

            Prenda pedido = controlador.getPedidoRegistrado();

            if (recargarDatos() && pedido != null) {

                lblMensaje.setText(
                        "Pedido registrado correctamente."
                );
            }

        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void eliminarPedido() {

        Prenda pedidoSeleccionado =
                tblPedidos.getSelectionModel().getSelectedItem();

        if (pedidoSeleccionado == null) {

            lblMensaje.setText("Debe seleccionar un pedido.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Eliminar pedido");
        alerta.setHeaderText("¿Desea eliminar este pedido?");

        alerta.setContentText(
                "Código: " + pedidoSeleccionado.getCodigo()
                        + "\nCliente: "
                        + pedidoSeleccionado.getCliente().getNombreCompleto()
        );

        Optional<ButtonType> respuesta = alerta.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            try {

                if (prendaDAO.eliminar(pedidoSeleccionado.getCodigo())) {

                    if (recargarDatos()) {
                        lblMensaje.setText(
                                "Pedido eliminado correctamente."
                        );
                    }

                } else {

                    lblMensaje.setText(
                            "No se pudo eliminar el pedido."
                    );
                }

            } catch (SQLException e) {

                lblMensaje.setText(
                        "Error al eliminar: " + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void editarPedido() {

        Prenda pedidoSeleccionado =
                tblPedidos.getSelectionModel().getSelectedItem();

        if (pedidoSeleccionado == null) {
            lblMensaje.setText("Debe seleccionar un pedido.");
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    SilkAndBloomApplication.class
                            .getResource("pedido-view.fxml")
            );

            Stage ventana = new Stage();

            ventana.initOwner(btnEditar.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle("Silk & Bloom | Editar pedido");
            ventana.setScene(new Scene(loader.load()));
            ventana.setMinWidth(800);
            ventana.setMinHeight(540);

            PedidoController controlador = loader.getController();

            controlador.prepararEdicion(
                    clientes,
                    pedidoSeleccionado
            );

            ventana.showAndWait();

            Prenda pedidoEditado = controlador.getPedidoRegistrado();

            if (recargarDatos() && pedidoEditado != null) {

                lblMensaje.setText(
                        "Pedido actualizado correctamente."
                );
            }

        } catch (IOException e) {

            new Alert(Alert.AlertType.ERROR,
                    "No se pudo abrir el formulario: " + e.getMessage())
                    .showAndWait();
        }
    }

    @FXML
    private void avanzarEstado() {

        Prenda pedidoSeleccionado =
                tblPedidos.getSelectionModel().getSelectedItem();

        if (pedidoSeleccionado == null) {

            lblMensaje.setText("Debe seleccionar un pedido.");
            return;
        }

        try {

            pedidoSeleccionado.avanzarEstado();

            if (prendaDAO.actualizarEstado(pedidoSeleccionado)) {

                if (recargarDatos()) {

                    lblMensaje.setText(
                            "Estado actualizado: "
                                    + pedidoSeleccionado.getEstado()
                    );
                }

            } else {

                recargarDatos();

                lblMensaje.setText(
                        "No se pudo actualizar el estado."
                );
            }

        } catch (SQLException e) {

            recargarDatos();

            lblMensaje.setText(
                    "Error al actualizar: " + e.getMessage()
            );

        } catch (IllegalStateException e) {

            lblMensaje.setText(e.getMessage());
        }
    }

    private void actualizarBotonEstado() {

        Prenda pedidoSeleccionado =
                tblPedidos.getSelectionModel().getSelectedItem();

        if (pedidoSeleccionado == null) {

            btnAvanzarEstado.setDisable(true);

        } else {

            btnAvanzarEstado.setDisable(
                    pedidoSeleccionado.getEstado().equals("Entregado")
            );
        }
    }
}
