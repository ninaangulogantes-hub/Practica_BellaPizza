package com.example.bellapizza.BD;

import com.example.bellapizza.entities.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ClienteDAO {

    public static boolean actualizarCliente(Cliente c) throws SQLException {

        String sql = "insert into usuarios (nombre, usuario, email, password,tipo,activo) values (?,?,?,?,?,?)";

        Connection con = ConexionBD.abrirConexion();

//      Quedaste aqui, error en el id? revisar bd. 
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, c.getNombre());
        ps.setString(2, c.getUsuario());
        ps.setString(3, c.getCorreo());
        ps.setString(4, c.getContrasena());
        ps.setString(5, "cliente");
        ps.setBoolean(6, true);

        int res = ps.executeUpdate();

        ps.close();

        return res > 0;
    }

    public static boolean iniciarSesion(String nombre, String contrasena) throws SQLException {
        String sql = "select * from usuarios where  usuario = ? and password = ?";

        Connection con = ConexionBD.abrirConexion();

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, nombre);
        ps.setString(2,contrasena);

        if (ps.executeQuery().next()) {
            return true;
        }
        return false;
    }
}
