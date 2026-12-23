package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ListadoController<Cliente> {
    @FXML
    public TextField txtBusqueda;
    @FXML
    public TableView <Usuario> tvClientes;
    @FXML
    public TableColumn <Usuario, String> colNombre;
    @FXML
    public TableColumn <Usuario, String> colUsuario;
    @FXML
    public TableColumn <Usuario, String> colCorreo;
    @FXML
    private TableColumn<Usuario, Void> colAcciones;


    @FXML
    public void initialize(){
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("email"));

        cargarTabla("");
        configurarColumnaAcciones();

        // Cada vez que escribe o pulsa enter, consulta a la BD con el DAO.
        txtBusqueda.textProperty().addListener((obs, oldVal, newVal) -> cargarTabla(newVal));
    }

    private void cargarTabla(String texto) {
        List<Usuario> clientes = UsuarioDAO.buscarClientes(texto);
        tvClientes.setItems(FXCollections.observableArrayList(clientes));
    }

    private void configurarColumnaAcciones() {

        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnBaja = new Button("Dar de baja");
            {
                btnBaja.setOnAction(event -> {
                    Usuario cliente = getTableView().getItems().get(getIndex());
                    if (UsuarioDAO.darDeBajaCliente(cliente.getId())) {
                        cargarTabla(txtBusqueda.getText());
                    }
                });
            }
    /*Esto hace que no salgan botones en filas vacias*/
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnBaja);
                }
            }
        });
    }
    }
