package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class TopController {
    @FXML
    public TableView tvTop;
    @FXML
    public TableColumn colPosicion;
    @FXML
    public TableColumn colCliente;
    @FXML
    public TableColumn colPedidos;

    @FXML
    public void initialize() {
        configurarColumna(colPosicion, 0);
        configurarColumna(colCliente, 1);
        configurarColumna(colPedidos, 2);

        tvTop.setPlaceholder(new Label("Sin pedidos registrados todavía"));

        cargarRanking();
    }
    private void configurarColumna(TableColumn<String[], String> col, int indice) {
        col.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue() != null && cell.getValue().length > indice
                                ? cell.getValue()[indice]
                                : ""
                )
        );
    }
//   Funcion que carga la tabla
    private void cargarRanking() {
        ArrayList<String[]> lista = UsuarioDAO.crearTop();
        System.out.println("Top filas: " + lista.size());
        tvTop.setItems(FXCollections.observableArrayList(lista));
    }

    public void volver(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("/com/example/bellapizza/propietario/drawer.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Pedidos");
        stage.setScene(scene);
        stage.show();
    }
}
