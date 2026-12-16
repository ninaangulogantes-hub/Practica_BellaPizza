package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Pedidos;
import com.example.bellapizza.entities.Pizza;
import com.example.bellapizza.entities.Usuario;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;

public class GestionController {

    public TableView tvPizzas;
    public TableColumn colNombre;
    public TableColumn colPrecio;
    public TableColumn colStock;
    public TableColumn colAcciones;

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colAcciones.setCellValueFactory(new PropertyValueFactory<>("acciones"));

        String userActual = "";
        if (com.example.bellapizza.InicioController.usuarioLog != null) {
            userActual = com.example.bellapizza.InicioController.usuarioLog.getUsuario();
        }

        if (!userActual.isEmpty()) {
            ArrayList<Pizza> pizzas = UsuarioDAO.rellenarGestion();
            tvPizzas.setItems(FXCollections.observableArrayList(pizzas));
        }
    }
    public void anadirPizza(ActionEvent actionEvent) {

    }
}
