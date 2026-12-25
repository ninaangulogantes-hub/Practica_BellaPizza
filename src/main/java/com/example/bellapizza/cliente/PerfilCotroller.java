package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class PerfilCotroller {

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

    private Usuario clienteActual;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    @FXML
    public void initialize() {
        var usuario = com.example.bellapizza.InicioController.usuarioLog;
        if (usuario != null && usuario.getUsuario() != null && !usuario.getUsuario().isBlank()) {
            cargarUsuario(usuario.getUsuario());
        }
    }
    public void setUsuario(Usuario usuario) {
        if (usuario == null || usuario.getUsuario() == null || usuario.getUsuario().isBlank()) {
            return;
        }
        cargarUsuario(usuario.getUsuario());
    }

    public void cargarUsuario(String nombreUsuario) {
        Usuario bd = UsuarioDAO.recogerUsuario(nombreUsuario.trim());
        if (bd.getId() == 0 || bd.getUsuario() == null) {
            return;
        }

        Usuario nuevo = new Usuario();
        nuevo.setId(bd.getId());
        nuevo.setNombre(bd.getNombre());
        nuevo.setUsuario(bd.getUsuario());
        nuevo.setEmail(bd.getEmail());
        nuevo.setPassword(bd.getPassword());
        nuevo.setTipo(bd.getTipo());

        this.clienteActual = nuevo;

        txtNombre.setText(nuevo.getNombre());
        txtUsuario.setText(nuevo.getUsuario());
        txtEmail.setText(nuevo.getEmail());
        txtPassword.setText(nuevo.getPassword());
    }

    @FXML
    private void guardarCambios() {
        if (clienteActual == null || clienteActual.getId() == 0) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin sesión", "No hay cliente cargado.");
            return;
        }

        clienteActual.setNombre(txtNombre.getText().trim());
        clienteActual.setUsuario(txtUsuario.getText().trim());
        clienteActual.setEmail(txtEmail.getText().trim());
        clienteActual.setPassword(txtPassword.getText().trim());

        boolean ok = usuarioDAO.actualizarUsuario(clienteActual);
        if (ok) {
            cargarUsuario(clienteActual.getUsuario());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Perfil actualizado", "Datos guardados.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar.");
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
    }
}