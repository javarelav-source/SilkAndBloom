package cl.duoc.silkybloom;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PedidoController {
    @FXML private ComboBox<String> cmbPrenda, cmbEstilo, cmbTela;
    @FXML private ComboBox<String> cmbMangaBlusa, cmbCorteFalda, cmbMangaVestido;
    @FXML private ComboBox<String> cmbCliente;
    @FXML private TitledPane paneBlusa, paneFalda, paneVestido;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private VBox datosCliente;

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

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) cmbPrenda.getScene().getWindow();
        ventana.close();
    }
}
