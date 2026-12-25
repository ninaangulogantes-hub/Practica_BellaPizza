package com.example.bellapizza.cliente;

import com.example.bellapizza.InicioController;
import com.example.bellapizza.entities.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class DrawerController {
    @FXML
    private StackPane contenedorContenido;

    @FXML
    public void initialize() {
        cargarVista("/com/example/bellapizza/cliente/inicio.fxml");
    }

    @FXML
    public void cargarVista(String rutaFxml) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
            contenedorContenido.getChildren().clear();
            contenedorContenido.getChildren().add(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void abrirInicio(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/cliente/inicio.fxml");
    }

    public void abrirCarta(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/cliente/carta.fxml");
    }

    public void abrirPedidos(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/cliente/pedidos.fxml");
    }

    public void abrirPerfil(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/bellapizza/cliente/perfil.fxml")
            );
            Parent root = loader.load();

            PerfilCotroller controller = loader.getController();
            controller.cargarUsuario(InicioController.usuarioLog.getUsuario());


            contenedorContenido.getChildren().setAll(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cerrarSesion(ActionEvent actionEvent) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();
        stage.setTitle("Inicio");
        stage.setScene(scene);
        stage.show();

    }
}
