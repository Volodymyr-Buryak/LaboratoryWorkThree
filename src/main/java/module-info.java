module com.evilcorp.laboratoryworkthree {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.graphics;


    opens com.evilcorp.laboratoryworkthree to javafx.fxml;
    exports com.evilcorp.laboratoryworkthree;
}