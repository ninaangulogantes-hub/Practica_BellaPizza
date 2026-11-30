package com.example.bellapizza;

import com.example.bellapizza.BD.ClienteDAO;
import com.example.bellapizza.BD.ConexionBD;
import com.example.bellapizza.entities.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class RegistroController {
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtUsuario;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtContrasena;
    @FXML
    private TextField txtConfirmar;
    @FXML
    private Label labelStatus;

    public void registrar(ActionEvent actionEvent) throws SQLException {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de registro");

        String contrasena = txtContrasena.getText();
        String confirmar = txtConfirmar.getText();

        if (contrasena.isEmpty() || !contrasena.equals(confirmar)) {
            alert.setContentText("Los campos -Contraseña- y \n -Confirmar contraseña- deben coincidir. Vuelva a intentarlo.");
            alert.showAndWait();
            return;
        }
        Cliente c = new Cliente(txtNombre.getText(), txtUsuario.getText(), txtCorreo.getText(), txtConfirmar.getText());
        if (ClienteDAO.actualizarCliente(c)) {
            labelStatus.setText("¡Cliente registrado con éxito!");
        } else {
            alert.setContentText("Error al registrar el cliente. Inténtelo de nuevo.");
            alert.showAndWait();
            return;
        }
    }

    public void atras(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("");
        stage.setScene(scene);
        stage.show();
    }
}
