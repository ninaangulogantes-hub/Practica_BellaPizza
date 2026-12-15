package com.example.bellapizza;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.cliente.DrawerController;
import com.example.bellapizza.entities.Usuario;
import com.mysql.cj.result.UuidValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class InicioController {

    @FXML
    private TextField txtUsuario;
    @FXML
    private TextField txtContrasena;

    public static Usuario usuarioLog;

    //  Funcion que registra a los usuarios.
    @FXML
    public void registrarse(ActionEvent actionEvent) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("registro.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

        stage.setTitle("Registro");
        stage.setScene(scene);
        stage.show();

    }

    //  Metodo que gestiona la entrada al sistema
    @FXML
    public void entrar(ActionEvent actionEvent) throws SQLException, IOException {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de inicio de sesión");

        String nombre = txtUsuario.getText(), contrasena = txtContrasena.getText();

        if (UsuarioDAO.iniciarSesion(nombre, contrasena)) {

            usuarioLog = UsuarioDAO.recogerUsuario(nombre);

            if (UsuarioDAO.comprobarTipo(nombre, contrasena)) {

                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/propietario/drawer.fxml"));
                Scene scene = new Scene(fxmlLoader.load(), 600, 400);
                Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();
                stage.setTitle("Inicio");
                stage.setScene(scene);
                stage.show();

            } else {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bellapizza/cliente/drawer.fxml"));
                Scene scene = new Scene(fxmlLoader.load(), 600, 400);
                Stage stage = (Stage) ((Node) (actionEvent.getSource())).getScene().getWindow();

                stage.setTitle("Inicio");
                stage.setScene(scene);
                stage.show();
            }

        } else {
            alert.setContentText("Los campos |Usuario| y |Contraseña| \n no coinciden. Vuelva a intentarlo.");
            alert.showAndWait();
            txtContrasena.setText(" ");
            return;
        }
    }
}
