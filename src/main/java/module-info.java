module cl.duoc.silkybloom {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.silkybloom to javafx.fxml;
    exports cl.duoc.silkybloom;
}