package cl.duoc.silkybloom;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SilkAndBloomApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(SilkAndBloomApplication.class.getResource("main-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Silk & Bloom | Pedidos");
        stage.setMinWidth(800);
        stage.setMinHeight(480);
        stage.show();
    }
}
