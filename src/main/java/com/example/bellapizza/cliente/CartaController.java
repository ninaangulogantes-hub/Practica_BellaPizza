package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

public class CartaController {
    @FXML
    public Label labelQueso;
    @FXML
    public Label precioQueso;
    @FXML
    public Label labelAtun;
    @FXML
    public Label precioAtun;
    @FXML
    public Label labelPepperoni;
    @FXML
    public Label precioPepperoni;
    @FXML
    public Label labelUsuario;

    String usuario = "";

    @FXML
    public void initialize() {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error al cargar la carta");

        try {
            ArrayList<String> carta = UsuarioDAO.obtenerCarta();

            if (!carta.isEmpty()) {
                labelQueso.setText(carta.get(0));
                precioQueso.setText(carta.get(1));
                labelAtun.setText(carta.get(2));
                precioAtun.setText(carta.get(3));
                labelPepperoni.setText(carta.get(4));
                precioPepperoni.setText(carta.get(5));
            }
        } catch (SQLException e) {
            alert.setContentText("!");
            alert.showAndWait();
            return;
        }
    }

    // Funcion que procesa la compra.
    private void procesarCompra(String nombrePizza) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirmar pedido");
        alert.setContentText("Se realizará el pedido de la pizza " + nombrePizza + ".");

//      Circulo de confirmacion
        Circle circulo = new Circle(24, Color.web("#28a745"));
        SVGPath check = new SVGPath();
        check.setContent("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z");
        check.setFill(Color.WHITE);
        check.setScaleX(1.3);
        check.setScaleY(1.3);
        alert.setGraphic(new StackPane(circulo, check));

//        Boton de seleccion
        Optional<ButtonType> resultado = alert.showAndWait();

//      Si presiona confirmar
        if (resultado.get() == ButtonType.OK) {

            String userActual = " ";

            if (com.example.bellapizza.InicioController.usuarioLog != null) {
                userActual = com.example.bellapizza.InicioController.usuarioLog.getUsuario();
            } else {
                userActual = this.usuario;
            }
            boolean estaBien = UsuarioDAO.realizarPedido(userActual, nombrePizza, 1);

//          Alerta según tipo
            Alert info = new Alert(estaBien ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);

            if (estaBien) {
                info.setTitle("Pedido realizado");
                info.setContentText("Tu pedido se ha registrado correctamente.");
            } else {
                info.setTitle("Error");
                info.setContentText("No se ha podido registrar el pedido.");
            }
            info.showAndWait();
        }
    }

    public void comprarQueso(ActionEvent actionEvent) {
        procesarCompra(labelQueso.getText());
    }

    public void comprarAtun(ActionEvent actionEvent) {
        procesarCompra(labelAtun.getText());
    }

    public void comprarPepperoni(ActionEvent actionEvent) {
        procesarCompra(labelPepperoni.getText());
    }
}
