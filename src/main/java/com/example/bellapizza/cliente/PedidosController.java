package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Pedidos;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;

public class PedidosController {

    private TableView<Pedidos> tvPedidos;
    @FXML
    private TableView<Pedidos> tablaPedidos;
    @FXML
    private TableColumn<Pedidos, String> colFecha;
    @FXML
    private TableColumn<Pedidos, String> colPizza;
    @FXML
    private TableColumn<Pedidos, Double> colPrecio; // o String si lo formateas con " €"
    @FXML
    private TableColumn<Pedidos, String> colEstado;
// hi
    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colPizza.setCellValueFactory(new PropertyValueFactory<>("nombrePizza"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("importe"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        String userActual = "";
        if (com.example.bellapizza.InicioController.usuarioLog != null) {
            userActual = com.example.bellapizza.InicioController.usuarioLog.getUsuario();
        }

        if (!userActual.isEmpty()) {
            ArrayList<Pedidos> lista = UsuarioDAO.obtenerPedidosCliente(userActual);
            tablaPedidos.setItems(FXCollections.observableArrayList(lista));
        }
    }

}
