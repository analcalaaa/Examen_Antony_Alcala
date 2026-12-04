module cl.duoc.sellocraft.sellocraft {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.sellocraft.sellocraft to javafx.fxml;
    exports cl.duoc.sellocraft.sellocraft;
}