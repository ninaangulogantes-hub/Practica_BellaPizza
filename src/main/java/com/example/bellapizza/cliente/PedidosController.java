package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Pedidos;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class PedidosController {

    @FXML
    private TableView<Pedidos> tablaPedidos;
    @FXML
    private TableColumn<Pedidos, String> colFecha;
    @FXML
    private TableColumn<Pedidos, String> colPizza;
    @FXML
    private TableColumn<Pedidos, Double> colPrecio;
    @FXML
    private TableColumn<Pedidos, String> colEstado;
// hi
    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colPizza.setCellValueFactory(new PropertyValueFactory<>("pizza"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        int idUsuario = 0;

        if (com.example.bellapizza.InicioController.usuarioLog != null) {
            idUsuario = com.example.bellapizza.InicioController.usuarioLog.getId();
//            System.out.println("id usuario loggeado  " + idUsuario);
        }

        if (idUsuario != 0) {
            ArrayList<Pedidos> lista = UsuarioDAO.obtenerPedidosCliente(idUsuario);
            tablaPedidos.setItems(FXCollections.observableArrayList(lista));
        }
    }

    public void volver(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/cliente/drawer.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Pedidos");
        stage.setScene(scene);
        stage.show();
    }
}
