package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.InicioController;
import com.example.bellapizza.entities.Pizza;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class GestionController {

    @FXML public TableView<Pizza> tvPizzas;
    @FXML public TableColumn<Pizza, String> colNombre;
    @FXML public TableColumn<Pizza, Double> colPrecio;
    @FXML public TableColumn<Pizza, Integer> colStock;
    @FXML public TableColumn<Pizza, Void> colAcciones;

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        configurarColumnaAcciones();

        if (InicioController.usuarioLog != null && !InicioController.usuarioLog.getUsuario().isEmpty()) {
            cargarPizzas();
        }
    }

    private void configurarColumnaAcciones() {
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = crearBotonIcono("/com/example/bellapizza/images/propietario/gestion/editar.png", "Editar");
            private final Button btnBaja = crearBotonIcono("/com/example/bellapizza/images/propietario/gestion/papelera.png", "Baja");
            private final HBox box = new HBox(6, btnEditar, btnBaja);

            {
                box.setAlignment(Pos.CENTER);

                btnEditar.getStyleClass().add("btn-accion-editar");
                btnBaja.getStyleClass().add("btn-accion-eliminar");

                btnEditar.setOnAction(e -> abrirEditarPizza(getTableView().getItems().get(getIndex())));
                btnBaja.setOnAction(e -> {
                    Pizza pizza = getTableView().getItems().get(getIndex());
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Dar de baja " + pizza.getNombre() + "?", ButtonType.OK, ButtonType.CANCEL);
                    alert.showAndWait().ifPresent(resp -> {
                        if (resp == ButtonType.OK && UsuarioDAO.darDeBajaPizza(pizza.getId())) {
                            cargarPizzas();
                        }
                    });
                });
            }

            private Button crearBotonIcono(String rutaRecurso, String textoFallback) {
                Button boton = new Button();
                java.io.InputStream is = getClass().getResourceAsStream(rutaRecurso);
                if (is != null) {
                    javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(new javafx.scene.image.Image(is));
                    iv.setFitWidth(16);
                    iv.setFitHeight(16);
                    iv.setPreserveRatio(true);
                    boton.setGraphic(iv);
                    boton.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
                } else {
                    boton.setText(textoFallback);
                }
                return boton;
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    @FXML
    public void anadirPizza(ActionEvent actionEvent) {
        abrirFormularioPizza(null);
    }

    private void abrirEditarPizza(Pizza pizza) {
        abrirFormularioPizza(pizza);
    }

    private void abrirFormularioPizza(Pizza pizzaEditar) {
        try {
            String fxml = (pizzaEditar == null)
                    ? "/com/example/bellapizza/propietario/anadirPizza.fxml"
                    : "/com/example/bellapizza/propietario/modificarPizza.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            if (pizzaEditar != null) {
                ModificarPizzaController controller = loader.getController();
                controller.setPizza(pizzaEditar);
            }

            Stage stage = (Stage) tvPizzas.getScene().getWindow();
            stage.setTitle(pizzaEditar == null ? "Nueva pizza" : "Editar pizza");
            stage.getScene().setRoot(root); // o: stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cargarPizzas() {
        ArrayList<Pizza> pizzas = UsuarioDAO.rellenarGestion();
        tvPizzas.setItems(FXCollections.observableArrayList(pizzas));
    }
}