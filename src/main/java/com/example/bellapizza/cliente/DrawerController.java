package com.example.bellapizza.cliente;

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
    private Usuario usuarioActual;

    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        cargarVista("/com/example/bellapizza/cliente/inicio.fxml");
    }

    @FXML
    public void initialize() {
        cargarVista("/com/example/bellapizza/cliente/inicio.fxml");
    }

    @FXML
    private void cargarVista(String ruta) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent vista = loader.load();
            contenedorContenido.getChildren().clear();
            contenedorContenido.getChildren().add(vista);
        } catch (IOException e) {
            System.out.println("Error al cargar la vista: " + e.getMessage());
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
        cargarVista("/com/example/bellapizza/cliente/perfil.fxml");
    }

    public void cerrarSesion(ActionEvent actionEvent) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();
        stage.setTitle("Registro");
        stage.setScene(scene);
        stage.show();

    }
}
