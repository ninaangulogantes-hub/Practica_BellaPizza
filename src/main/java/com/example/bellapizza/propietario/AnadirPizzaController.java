package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Pizza;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class AnadirPizzaController {

    @FXML private TextField txtNombre;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtImagen;

    @FXML
    public void seleccionarImagen(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen de pizza");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) txtImagen.getScene().getWindow();
        File archivo = chooser.showOpenDialog(stage);
        if (archivo != null) {
            txtImagen.setText(archivo.getName());
        }
    }

    @FXML
    public void guardarPizza(ActionEvent event) {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String rutaImagen = txtImagen.getText().trim();

        if (nombre.isEmpty() || txtPrecio.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre y precio son obligatorios.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            if (precio <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "El precio debe ser mayor que 0.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Introduce un precio válido (ej. 9.50).");
            return;
        }

        Pizza nueva = new Pizza();
        nueva.setNombre(nombre);
        nueva.setDescripcion(descripcion);
        nueva.setPrecio(precio);
        nueva.setImagen(rutaImagen);
        nueva.setActiva(true);

        if (UsuarioDAO.insertarPizza(nueva)) {
            mostrarAlerta(Alert.AlertType.ERROR, "Pizza insertada con exito");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar la pizza.");
        }
    }

    @FXML
    public void volver(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/propietario/gestion.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) ((Node) (event.getSource())).getScene().getWindow();
        stage.setTitle("Bienvenido - Propietario");
        stage.setScene(scene);
        stage.show();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}