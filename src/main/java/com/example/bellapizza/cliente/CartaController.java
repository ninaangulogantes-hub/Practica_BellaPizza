package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.ClienteDAO;
import com.example.bellapizza.entities.Cliente;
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
            ArrayList<String> carta = ClienteDAO.obtenerCarta();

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

    public void comprarQueso(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar pedido");
        alert.setHeaderText("¿Confirmas tu pedido?");
        alert.setContentText("Se realizará el pedido de la pizza 4 queixos.");
        // Crear el círculo verde
        Circle circulo = new Circle(24, Color.web("#28a745"));

//      Dibujar el check blanco dentro
        SVGPath check = new SVGPath();
        check.setContent("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z");
        check.setFill(Color.WHITE);
        check.setScaleX(1.3);
        check.setScaleY(1.3);

// Juntarlos y asignarlos como icono de la alerta
        StackPane iconoCheck = new StackPane(circulo, check);
        alert.setGraphic(iconoCheck);

        // Muestra la alerta y espera a que el usuario pulse un botón
        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String pizza = "4 quesos";
            ClienteDAO.realizarPedido(pizza);
        }

    }
    public void enviarDatos(String text) {
        this.usuario = text;
        labelUsuario.setText(usuario);
    }
    public void comprarAtun(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar pedido");
        alert.setHeaderText("¿Confirmas tu pedido?");
        alert.setContentText("Se realizará el pedido de la pizza de atún.");
        // Crear el círculo verde
        Circle circulo = new Circle(24, Color.web("#28a745"));

// Dibujar el check blanco dentro
        SVGPath check = new SVGPath();
        check.setContent("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z");
        check.setFill(Color.WHITE);
        check.setScaleX(1.3);
        check.setScaleY(1.3);

// Juntarlos y asignarlos como icono de la alerta
        StackPane iconoCheck = new StackPane(circulo, check);
        alert.setGraphic(iconoCheck);

        // Muestra la alerta y espera a que el usuario pulse un botón
        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String pizza = "atun";
            ClienteDAO.realizarPedido(pizza);
        }
    }

    public void comprarPepperoni(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar pedido");
        alert.setHeaderText("¿Confirmas tu pedido?");
        alert.setContentText("Se realizará el pedido de la pizza pepperoni.");
        // Crear el círculo verde
        Circle circulo = new Circle(24, Color.web("#28a745"));

// Dibujar el check blanco dentro
        SVGPath check = new SVGPath();
        check.setContent("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z");
        check.setFill(Color.WHITE);
        check.setScaleX(1.3);
        check.setScaleY(1.3);

// Juntarlos y asignarlos como icono de la alerta
        StackPane iconoCheck = new StackPane(circulo, check);
        alert.setGraphic(iconoCheck);

        // Muestra la alerta y espera a que el usuario pulse un botón
        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String pizza = "pepperoni";
            ClienteDAO.realizarPedido(pizza);
        }
    }
}
