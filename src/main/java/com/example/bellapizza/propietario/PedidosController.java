package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Pedidos;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.util.ArrayList;

public class PedidosController {

    private static final String[] estados = {"Pendiente", "En proceso", "A recoger"};

    @FXML private TableView<Pedidos> tvPedidos;
    @FXML private TableColumn<Pedidos, String> colCliente;
    @FXML private TableColumn<Pedidos, String> colFecha;
    @FXML private TableColumn<Pedidos, String> colPizzas;
    @FXML private TableColumn<Pedidos, String> colEstado;
    @FXML private TableColumn<Pedidos, Void> colAcciones;

    private ArrayList<Pedidos> pedidos = new ArrayList<>();

    @FXML
    public void initialize() {

        colCliente.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colPizzas.setCellValueFactory(new PropertyValueFactory<>("pizza"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colEstado.setCellFactory(new Callback<TableColumn<Pedidos, String>, TableCell<Pedidos, String>>() {
            @Override
            public TableCell<Pedidos, String> call(TableColumn<Pedidos, String> param) {
                return new CeldaEstadoPedido();
            }
        });

        colAcciones.setCellFactory(new Callback<TableColumn<Pedidos, Void>, TableCell<Pedidos, Void>>() {
            @Override
            public TableCell<Pedidos, Void> call(TableColumn<Pedidos, Void> param) {
                return new CeldaGuardarPedido();
            }
        });

        tvPedidos.setEditable(true);
        colEstado.setEditable(true);
        cargarPedidos();
    }

    private void cargarPedidos() {

        pedidos = UsuarioDAO.listarPedidosPropietario();
        tvPedidos.getItems().clear();

        for (int i = 0; i < pedidos.size(); i++) {
            Pedidos p = pedidos.get(i);
            tvPedidos.getItems().add(i, p);
        }
    }

    private Pedidos obtenerPedidoDeCelda(TableCell<?, ?> celda) {
        int id = celda.getIndex();

        if (id < 0 || id >= tvPedidos.getItems().size()) {
            return null;
        }
        return tvPedidos.getItems().get(id);
    }

    private class CeldaEstadoPedido extends TableCell<Pedidos, String> {

        private final ComboBox<String> comboEstado = new ComboBox<>(FXCollections.observableArrayList(estados));
        private boolean actualizandoCombo = false;

        public CeldaEstadoPedido() {
            comboEstado.setMaxWidth(Double.MAX_VALUE);

            comboEstado.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    if (actualizandoCombo) {
                        return;
                    }

                    Pedidos pedido = obtenerPedidoDeCelda(CeldaEstadoPedido.this);
                    String nuevoEstado = comboEstado.getValue();

                    if (pedido != null && nuevoEstado != null) {
                        pedido.setEstado(nuevoEstado);
                    }
                }
            });
        }
//        Otroi metodo del scene para actualixar el scroll
        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);

            Pedidos pedido = empty ? null : obtenerPedidoDeCelda(this);

            if (pedido == null) {
                setGraphic(null);
            } else {
                actualizandoCombo = true;
                comboEstado.setValue(pedido.getEstado());
                actualizandoCombo = false;
                setGraphic(comboEstado);
            }
        }
    }

    private class CeldaGuardarPedido extends TableCell<Pedidos, Void> {

        private final Button btnGuardar = new Button("Guardar");

        public CeldaGuardarPedido() {
            btnGuardar.setOnAction(new EventHandler<ActionEvent>() {

                @Override
                public void handle(ActionEvent event) {

                    Pedidos pedido = obtenerPedidoDeCelda(CeldaGuardarPedido.this);

                    if (pedido == null) {
                        return;
                    }

                    Alert alert;
                    if (UsuarioDAO.actualizarEstadoPedido(pedido.getId(), pedido.getEstado())) {
                        alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setContentText("Estado actualizado a " + pedido.getEstado() + ".");
                    } else {
                        alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText("Error al actualizar el estado.");
                    }

                    alert.showAndWait();
                }
            });
        }

//       Metodo propio del scene que permite que se vayan actualizando las filas con el scroll
        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            Pedidos pedido;

            if (empty) {
                pedido = null;
            } else {
                pedido = obtenerPedidoDeCelda(this);
            }

            if (pedido == null) {
                setGraphic(null);
            } else {
                setGraphic(btnGuardar);
            }
        }

    }
}