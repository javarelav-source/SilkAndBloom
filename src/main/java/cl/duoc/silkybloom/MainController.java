package cl.duoc.silkybloom;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class MainController  {
    @FXML private Button btnNuevo;

    // Solo navegación; el registro de pedidos se implementará después.
    @FXML
    private void abrirPedido() {
        try {
            FXMLLoader loader = new FXMLLoader(SilkAndBloomApplication.class.getResource("pedido-view.fxml"));
            Stage ventana = new Stage();
            ventana.initOwner(btnNuevo.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle("Silk & Bloom | Nuevo pedido");
            ventana.setScene(new Scene(loader.load()));
            ventana.setMinWidth(800);
            ventana.setMinHeight(540);
            ventana.showAndWait();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage()).showAndWait();
        }
    }
}
