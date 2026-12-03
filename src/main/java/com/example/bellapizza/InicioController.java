package com.example.bellapizza;

import com.example.bellapizza.BD.ClienteDAO;
import com.example.bellapizza.cliente.DrawerController;
import com.example.bellapizza.entities.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class InicioController {

    @FXML
    private TextField txtUsuario;
    @FXML
    private TextField txtContrasena;

    public static String usuario;

    @FXML
    public void registrarse(ActionEvent actionEvent) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("registro.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Registro");
        stage.setScene(scene);
        stage.show();

    }


    public void entrar(ActionEvent actionEvent) throws SQLException, IOException {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de inicio de sesión");

        String nombre = txtUsuario.getText(), contrasena = txtContrasena.getText();

        if (ClienteDAO.iniciarSesion(nombre, contrasena)) {

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/cliente/drawer.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 400);

            Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();
            
            stage.setTitle("Registro");
            stage.setScene(scene);
            stage.show();

        } else {
            alert.setContentText("Los campos |Usuario| y |Contraseña| \n no coinciden. Vuelva a intentarlo.");
            alert.showAndWait();
            return;
        }
    }
}
