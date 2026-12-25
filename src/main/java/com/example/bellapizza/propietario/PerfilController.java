package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PerfilController {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtUsuario;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtPassword;

    @FXML
    private Button btnGuardar;

    private Usuario propietarioActual;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void initialize() {
        cargarPorNombreUsuario("atc");
    }

    public void setUsuario(Usuario usuario) {
        if (usuario != null && usuario.getUsuario() != null && !usuario.getUsuario().isBlank()) {
            cargarPorNombreUsuario(usuario.getUsuario());
        } else {
            this.propietarioActual = usuario;
            rellenarCampos();
        }
    }

    public void cargarPorNombreUsuario(String nombreUsuario) {

        try {
            Usuario u = UsuarioDAO.recogerUsuario(nombreUsuario.trim());

            if (u == null || u.getId() == 0 || u.getUsuario() == null) {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Propietario no encontrado",
                        "No se encontró el usuario '" + nombreUsuario + "' en la base de datos."
                );
                return;
            }
            this.propietarioActual = u;
            rellenarCampos();
        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudieron cargar los datos del propietario: " + e.getMessage()
            );
        }
    }

    private void rellenarCampos() {
        if (propietarioActual == null) {
            return;
        }
        txtNombre.setText(propietarioActual.getNombre());
        txtUsuario.setText(propietarioActual.getUsuario());
        txtEmail.setText(propietarioActual.getEmail());
        txtPassword.setText(propietarioActual.getPassword());
    }

    @FXML
    private void guardarCambios() {
        if (propietarioActual == null || propietarioActual.getId() == 0) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin sesión", "No se ha cargado ningún propietario válido.");
            return;
        }

        String nombre = txtNombre.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();

        if (nombre.isEmpty() || usuario.isEmpty() || email.isEmpty() || password.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos vacíos", "Todos los campos son obligatorios.");
            return;
        }
        System.out.println("ncn-<"+propietarioActual);
        propietarioActual.setNombre(nombre);
        propietarioActual.setUsuario(usuario);
        propietarioActual.setEmail(email);
        propietarioActual.setPassword(password);

        try {
            boolean actualizado = usuarioDAO.actualizarUsuario(propietarioActual);
            if (actualizado) {
                cargarPorNombreUsuario(usuario);
                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Perfil actualizado",
                        "Los datos del propietario se han guardado en la base de datos."
                );
            } else {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al guardar",
                        "No se pudieron actualizar los datos en la base de datos."
                );
            }
        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "Fallo al guardar los cambios: " + e.getMessage()
            );
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Runnable show = () -> {
            Alert alert = new Alert(tipo);
            alert.setTitle(titulo);
            alert.setHeaderText(null);
            alert.setContentText(mensaje);
            alert.showAndWait();
        };
        if (Platform.isFxApplicationThread()) {
            show.run();
        } else {
            Platform.runLater(show);
        }
    }
}