module cl.duoc.silkybloom {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.silkybloom to javafx.fxml;
    exports cl.duoc.silkybloom;
}