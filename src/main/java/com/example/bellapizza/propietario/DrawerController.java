package com.example.bellapizza.propietario;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


import java.io.IOException;

public class DrawerController {
    @FXML
    public ImageView top;

    @FXML
    private AnchorPane contenedorContenido;

    @FXML
    public void initialize() {
        cargarVista("/com/example/bellapizza/propietario/bienvenida.fxml");
    }
    @FXML
    private void cargarVista(String ruta) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent vista = loader.load();

            contenedorContenido.getChildren().clear();

            AnchorPane.setTopAnchor(vista, 0.0);
            AnchorPane.setBottomAnchor(vista, 0.0);
            AnchorPane.setLeftAnchor(vista, 0.0);
            AnchorPane.setRightAnchor(vista, 0.0);

            contenedorContenido.getChildren().add(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void abrirInicio(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/propietario/bienvenida.fxml");
    }

    public void abrirPedidos(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/propietario/pedidos.fxml");
    }

    public void cerrarSesion(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Registro");
        stage.setScene(scene);
        stage.show();
    }

    public void mostrarPizzas(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/propietario/gestion.fxml");
    }

    public void mostrarClientes(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/propietario/listado.fxml");
    }

    public void mostrarTop(ActionEvent actionEvent) {
        cargarVista("/com/example/bellapizza/propietario/top.fxml");
    }
    public void abrirPerfil(ActionEvent actionEvent){cargarVista("/com/example/bellapizza/propietario/perfil.fxml");}
}
