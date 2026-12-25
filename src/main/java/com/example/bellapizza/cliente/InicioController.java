package com.example.bellapizza.cliente;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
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
            labelBienvenida.setText("¡Hola, " + com.example.bellapizza.InicioController.usuarioLog.getNombre() + "!");
        }
    }

    @FXML
    public void abrirCarta(ActionEvent actionEvent) throws IOException {
        abrirDrawer(actionEvent, "/com/example/bellapizza/cliente/carta.fxml");
    }

    @FXML
    public void abrirPerfil(ActionEvent actionEvent) throws IOException {
        abrirDrawer(actionEvent, "/com/example/bellapizza/cliente/perfil.fxml");
    }

    @FXML
    public void abrirPedidos(ActionEvent actionEvent) throws IOException {
        abrirDrawer(actionEvent, "/com/example/bellapizza/cliente/pedidos.fxml");
    }

    public void abrirDrawer(ActionEvent actionEvent, String fxmlVista) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/cliente/drawer.fxml")
        );
        Parent root = fxmlLoader.load();

        // Obtenemos el controlador del drawer y le decimos qué vista cargar dentro
        DrawerController drawerController = fxmlLoader.getController();
        drawerController.cargarVista(fxmlVista);

        Scene scene = new Scene(root, 600, 400);
        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Inicio-Cliente");
        stage.setScene(scene);
        stage.show();
    }
}