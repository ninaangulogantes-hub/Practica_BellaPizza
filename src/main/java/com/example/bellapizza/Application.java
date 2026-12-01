package com.example.bellapizza;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Image icono = new Image(getClass().getResourceAsStream("/com/example/bellapizza/images/iconoApp.png"));

// Ponérselo a la ventana principal
        stage.getIcons().add(icono);

        stage.setTitle("Bella Pizza");
        stage.setScene(scene);
        stage.show();
    }
}
