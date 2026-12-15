package com.example.bellapizza.cliente;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class InicioController {

    @FXML
    public Label labelBienvenida;


    @FXML
    public void initialize() {
        if (com.example.bellapizza.InicioController.usuarioLog != null) {
            labelBienvenida.setText("¡Bienvenidx, " + com.example.bellapizza.InicioController.usuarioLog.getNombre() + "!");
        }
    }

    @FXML
    public void abrirCarta(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/cliente/carta.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Carta");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void abrirPerfil(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/cliente/perfil.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Pedidos");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void abrirPedidos(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/cliente/pedidos.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Pedidos");
        stage.setScene(scene);
        stage.show();
    }
}
