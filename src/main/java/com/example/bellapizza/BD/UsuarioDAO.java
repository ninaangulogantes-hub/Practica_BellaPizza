package com.example.bellapizza.BD;

import com.example.bellapizza.InicioController;
import com.example.bellapizza.entities.Pedidos;
import com.example.bellapizza.entities.Pizza;
import com.example.bellapizza.entities.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static com.example.bellapizza.InicioController.usuarioLog;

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

        return res > 0;
    }

    //  Funcion que inicia sesion
    public static boolean iniciarSesion(String nombre, String contrasena) throws SQLException {
        String sql = "select * from usuarios where  usuario = ? and password = ? and activo = true";

        Connection con = ConexionBD.abrirConexion();

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, nombre);
        ps.setString(2, contrasena);


        return ps.executeQuery().next();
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
//              Esto convierte el double a String añade literal lo que aparece entre parentesis.
                carta.add(String.format("%.2f €", precio));
            }
        }
        return carta;
    }

    //Funcion que hace los pedidos INCOMPLETA
    public static void realizarPedido(String pizza) {

        String sql = "Select * from pedidos where ";
    }
    public static ArrayList<Pizza> rellenarGestion(){

        ArrayList<Pizza> pizza = new ArrayList<>();

        String sql = "SELECT nombre, precio, COUNT(*) AS cantidad FROM pizzas WHERE activa = true GROUP BY nombre, precio";

        try(Connection con = ConexionBD.abrirConexion();
            PreparedStatement ps = con.prepareStatement(sql)){

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pizza pizza1 = new Pizza();
                    pizza1.setNombre(rs.getString("nombre"));
                    pizza1.setPrecio(Double.valueOf(rs.getDouble("precio")));
                    pizza1.setStock(rs.getInt("cantidad"));
                    pizza.add(pizza1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener pedidos: " + e.getMessage());
            e.printStackTrace();
        }

        return pizza;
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

    //  Funcion que devuelve el objeto Usuario para determinar quien entra en el programa.
    public static Usuario recogerUsuario(String usuario) {
        String sql = "SELECT nombre, usuario, email,password,tipo FROM usuarios WHERE usuario = ?";
        Usuario u = new Usuario();

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setNombre(rs.getString("nombre"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setTipo(rs.getString("tipo"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al recoger el usuario: "+ e.getMessage());
            e.printStackTrace();
        }

        return u;
    }
//    Funcion que realiza un pedido
    public static boolean realizarPedido(String nombreUsuario, String nombrePizza, int cantidad) {
        String sqlPizza = "SELECT id, precio FROM pizzas WHERE nombre = ? AND activa = TRUE";
        String sqlUsuario = "SELECT id FROM usuarios WHERE usuario = ? AND activo = TRUE";
        String sqlInsert = "INSERT INTO pedidos (id_usuario, id_pizza, fecha, cantidad, precio, importe, estado) " +
                "VALUES (?, ?, NOW(), ?, ?, ?, 'Pendiente')";

        try (Connection con = ConexionBD.abrirConexion()) {
            int idPizza = -1;
            double precioUnitario = 0.0;

            try (PreparedStatement psPizza = con.prepareStatement(sqlPizza)) {
                psPizza.setString(1, nombrePizza);
                try (ResultSet rs = psPizza.executeQuery()) {
                    if (rs.next()) {
                        idPizza = rs.getInt("id");
                        precioUnitario = rs.getDouble("precio");
                    } else {
                        return false;
                    }
                }
            }

            int idUsuario = -1;
            try (PreparedStatement psUser = con.prepareStatement(sqlUsuario)) {
                psUser.setString(1, nombreUsuario);
                try (ResultSet rs = psUser.executeQuery()) {
                    if (rs.next()) {
                        idUsuario = rs.getInt("id");
                    } else {
                        return false;
                    }
                }
            }

            double importeTotal = precioUnitario * cantidad;

            try (PreparedStatement psInsert = con.prepareStatement(sqlInsert)) {
                psInsert.setInt(1, idUsuario);
                psInsert.setInt(2, idPizza);
                psInsert.setInt(3, cantidad);
                psInsert.setDouble(4, precioUnitario);
                psInsert.setDouble(5, importeTotal);

                return psInsert.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al realizar el pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Pedidos> obtenerPedidosCliente(String userActual) {
        ArrayList<Pedidos> lista = new ArrayList<>();

        String sql = "SELECT p.fecha, pz.nombre AS pizza, p.importe AS precio, p.estado " +
                "FROM pedidos p " +
                "INNER JOIN pizzas pz ON p.id_pizza = pz.id " +
                "INNER JOIN usuarios u ON p.id_usuario = u.id " +
                "WHERE u.usuario = ? " +
                "ORDER BY p.fecha DESC";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(InicioController.usuarioLog));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedidos pedido = new Pedidos();
                    pedido.setFecha(rs.getString("fecha"));
                    pedido.setPizza(rs.getString("pizza"));
                    pedido.setPrecio(String.valueOf(rs.getDouble("precio")));
                    pedido.setEstado(rs.getString("estado"));
                    lista.add(pedido);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener pedidos: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }
}
