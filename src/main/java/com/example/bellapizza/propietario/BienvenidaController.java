package com.example.bellapizza.propietario;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.entities.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class BienvenidaController {
    public Label nPizzas;
    public Label nClientes;
    public Label nPedidos;
    public Label nDinero;

    @FXML
    public void initialize() {

        int datos[] = UsuarioDAO.actualizarInicioPropietario();

        if (datos != null && datos.length == 4) {
            nPizzas.setText(String.valueOf(datos[0]));
            nClientes.setText(String.valueOf(datos[1]));
            nPedidos.setText(String.valueOf(datos[2]));
            nDinero.setText(datos[3] + " €");
        }
    }


}
