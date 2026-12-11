package com.example.bellapizza.BD;

import com.example.bellapizza.entities.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UsuarioDAO {
    //  Funcion que anade a la BD un cliente
    public static boolean actualizarCliente(Usuario c) throws SQLException {

        String sql = "insert into usuarios (nombre, usuario, email, password,tipo,activo) values (?,?,?,?,?,?)";

        Connection con = ConexionBD.abrirConexion();

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, c.getNombre());
        ps.setString(2, c.getUsuario());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getPassword());
        ps.setString(5, "cliente");
        ps.setBoolean(6, true);

        int res = ps.executeUpdate();

        ps.close();

        return res > 0;
    }

    //  Funcion que inicia sesion
    public static boolean iniciarSesion(String nombre, String contrasena) throws SQLException {
        String sql = "select * from usuarios where  usuario = ? and password = ?";

        Connection con = ConexionBD.abrirConexion();

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, nombre);
        ps.setString(2, contrasena);

        if (ps.executeQuery().next()) {
            return true;
        }
        return false;
    }

    //  Funcion que rellena la carta.
    public static ArrayList<String> obtenerCarta() throws SQLException {
        String sql = "SELECT nombre, precio FROM pizzas";
        ArrayList<String> carta = new ArrayList<>();

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");

                // 0, 2, 4
                carta.add(nombre);
                // 1, 3, 5
                carta.add(String.format("%.2f €", precio));
            }
        }
        return carta;
    }

    public static void realizarPedido(String pizza) {

        String sql = "Select * from pedidos where ";
    }
//  Funcion que comprueba el tipo de usuario al acceder al Inicio.
    public static boolean comprobarTipo(String usuario, String contrasena) throws SQLException {
        String sql = "SELECT tipo FROM usuarios WHERE usuario = ? AND password = ? AND activo = TRUE";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "propietario".equalsIgnoreCase(rs.getString("tipo"));
                }
                return false;
            }
        }
    }
}
