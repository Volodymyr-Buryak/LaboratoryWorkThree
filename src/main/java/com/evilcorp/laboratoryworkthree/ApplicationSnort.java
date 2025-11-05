package com.evilcorp.laboratoryworkthree;

import java.util.Objects;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import javafx.application.Application;

public class ApplicationSnort extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        VBox vBox = FXMLLoader.load(Objects.requireNonNull(ApplicationSnort.class.getResource("guiSnort.fxml")));
        stage.setTitle("Snort");
        stage.setScene(new Scene(vBox));
        stage.setResizable(false);
        stage.show();
    }
}
