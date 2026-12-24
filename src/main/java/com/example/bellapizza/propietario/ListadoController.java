package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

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

//  Funcion que carga la tabla
    private void cargarTabla(String texto) {
        List<Usuario> clientes = UsuarioDAO.buscarClientes(texto);
        tvClientes.setItems(FXCollections.observableArrayList(clientes));
    }

//   Funcion que hace que al pulsar un boton de de baja a un cliente (actualice el estado activo)
    private void configurarColumnaAcciones() {
        colAcciones.setCellFactory(col -> new TableCell<>() {
//          Creamos el boton y lo añadimos a la celda por codigo.
            private final Button btBaja = new Button("Dar de baja");

            {
//              Creamos la accion para que al pulsar salga la alerta
                btBaja.setOnAction(event -> {
                    Usuario cliente = getTableView().getItems().get(getIndex());

                    Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                    alerta.setTitle("Confirmar baja");
                    alerta.setHeaderText("¿Dar de baja a este cliente?");
                    alerta.setContentText("¿Estás seguro de que quieres dar de baja a " + cliente.getNombre() + "?");

                    // Espera la respuesta del usuario y llama a la funcion del DAO que actualiza el estado del cliente,.
                    Optional<ButtonType> resultado = alerta.showAndWait();
                    if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                        if (UsuarioDAO.darDeBajaCliente(cliente.getId())) {
                            cargarTabla(txtBusqueda.getText());
                        }
                    }
                });
            }

            /* Esto hace que no salgan botones en filas vacias */
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btBaja);
                }
            }
        });
    }
    }
