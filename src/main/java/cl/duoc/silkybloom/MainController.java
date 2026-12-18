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

public class MainController {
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

    private int siguienteCodigo = 1;
    private int siguienteIdCliente = 1;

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
                    siguienteIdCliente,
                    codigo
            );

            ventana.setMinWidth(800);
            ventana.setMinHeight(540);
            ventana.showAndWait();

            Prenda pedido = controlador.getPedidoRegistrado();

            if (pedido != null) {

                if (!clientes.contains(pedido.getCliente())) {
                    clientes.add(pedido.getCliente());
                    siguienteIdCliente++;
                }

                pedidos.add(pedido);
                siguienteCodigo++;

                lblMensaje.setText("Pedido registrado correctamente.");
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

            pedidos.remove(pedidoSeleccionado);

            lblMensaje.setText("Pedido eliminado correctamente.");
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
                    siguienteIdCliente,
                    pedidoSeleccionado
            );

            ventana.showAndWait();

            Prenda pedidoEditado = controlador.getPedidoRegistrado();

            if (pedidoEditado != null) {

                if (!clientes.contains(pedidoEditado.getCliente())) {
                    clientes.add(pedidoEditado.getCliente());
                    siguienteIdCliente++;
                }

                int posicion = pedidos.indexOf(pedidoSeleccionado);

                pedidos.set(posicion, pedidoEditado);

                lblMensaje.setText(
                        "Pedido actualizado correctamente.");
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

            tblPedidos.refresh();

            actualizarBotonEstado();

            lblMensaje.setText(
                    "Estado actualizado: "
                            + pedidoSeleccionado.getEstado()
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
