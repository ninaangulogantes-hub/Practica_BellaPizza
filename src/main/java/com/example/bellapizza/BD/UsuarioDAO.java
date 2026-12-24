package com.example.bellapizza.BD;

import com.example.bellapizza.entities.Pedidos;
import com.example.bellapizza.entities.Pizza;
import com.example.bellapizza.entities.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

//  Funcion que realiza el pedido.
    public static boolean realizarPedido(int idUsuario, int idPizza, int cantidad, double precioUnitario) {
        String sql = "INSERT INTO pedidos (id_usuario, id_pizza, fecha, cantidad, precio, importe, estado) " +
                "VALUES (?, ?, NOW(), ?, ?, ?, 'Pendiente')";

        double importe = cantidad * precioUnitario;

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idPizza);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precioUnitario);
            ps.setDouble(5, importe);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al realizar el pedido: " + e.getMessage());
            return false;
        }
    }

//  Metodo que permite al propietario gestionar las pizzas.
    public static ArrayList<Pizza> rellenarGestion() {

        ArrayList<Pizza> pizzas = new ArrayList<>();

        String sql = "SELECT id, nombre, descripcion, precio, imagen, activa " +
                "FROM pizzas WHERE activa = TRUE ORDER BY nombre";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pizza pizza = new Pizza();
                pizza.setId(rs.getInt("id"));
                pizza.setNombre(rs.getString("nombre"));
                pizza.setDescripcion(rs.getString("descripcion"));
                pizza.setPrecio(rs.getDouble("precio"));
                pizza.setImagen(rs.getString("imagen"));
                pizza.setActiva(rs.getBoolean("activa"));
                pizzas.add(pizza);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener pizzas: " + e.getMessage());
        }

        return pizzas;
    }

//  Funcion que da de baja una pizza
    public static boolean darDeBajaPizza(int idPizza) {
        String sql = "UPDATE pizzas SET activa = FALSE WHERE id = ?";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPizza);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al dar de baja la pizza: " + e.getMessage());
            return false;
        }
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

        String sql = "SELECT id, nombre, usuario, email, password, tipo FROM usuarios WHERE usuario = ?";

        Usuario u = new Usuario();

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setNombre(rs.getString("nombre"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setTipo(rs.getString("tipo"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al recoger el usuario: " + e.getMessage());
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

    // Funcion que devuelve los pedidos de un cliente en concreto.
    public static ArrayList<Pedidos> obtenerPedidosCliente(int idUsuario) {

        ArrayList<Pedidos> lista = new ArrayList<>();

        String sql = "SELECT p.fecha, pz.nombre AS pizza, p.importe AS precio, p.estado " +
                "FROM pedidos p " +
                "INNER JOIN pizzas pz ON p.id_pizza = pz.id " +
                "WHERE p.id_usuario = ? " +
                "ORDER BY p.fecha DESC";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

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

    //  Funcion que actualiza los datos de bienvenida del propietario.
    public static int[] actualizarInicioPropietario() {

        int datos[] = new int[4];

        String sql = "select\n" +
                "    (select count(*) from pizzas where activa = true) as totalPizzas,\n" +
                "    (select count(*) from usuarios where tipo = 'cliente' and activo = true) as totalClientes,\n" +
                "    (select count(*) from pedidos) as totalPedidos,\n" +
                "    (select coalesce(sum(importe), 0) from pedidos) as dineroDisponible\n";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    datos[0] = rs.getInt("totalPizzas");
                    datos[1] = rs.getInt("totalClientes");
                    datos[2] = rs.getInt("totalPedidos");
                    datos[3] = (int) rs.getDouble("dineroDisponible");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener los datos: " + e.getMessage());
            e.printStackTrace();
        }
        return datos;
    }

    //  Metodo que busca por clientes y devuelve un arraylist.
    public static List<Usuario> buscarClientes(String texto) {

        List<Usuario> lista = new ArrayList<>();

        String sql = "SELECT id, nombre, usuario, email, activo FROM usuarios WHERE tipo = 'cliente' AND (nombre LIKE ? OR usuario LIKE ? OR email LIKE ?) AND activo = true ORDER BY nombre";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

//          Si no escribe nada devuelve todos los clientes si no solo los que coincidan con el texto.
            String busqueda = "%" + (texto == null ? "" : texto.trim()) + "%";
//
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setString(3, busqueda);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Usuario(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("usuario"),
                            rs.getString("email"),
                            rs.getBoolean("activo")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar clientes: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    //  Metodo que actualiza el estado de un cliente.
    public static boolean darDeBajaCliente(int id) {

        String sql = "UPDATE usuarios SET activo = FALSE WHERE id = ? AND tipo = 'cliente'";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            System.out.println("cliente con id "+id+" borrado");
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al dar de baja al cliente" + e.getMessage());
            return false;
        }
    }

// Metodo que hace top 5 clientes segun numero de pedidos.
    public static ArrayList<String[]> crearTop() {
        ArrayList<String[]> ranking = new ArrayList<>();

        String sql = "SELECT u.nombre, COUNT(*) AS totalPedidos " +
                "FROM pedidos p " +
                "INNER JOIN usuarios u ON p.id_usuario = u.id " +
                "GROUP BY u.id, u.nombre " +
                "ORDER BY totalPedidos DESC, u.nombre ASC " +
                "LIMIT 5";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int posicion = 1;
            while (rs.next()) {
                ranking.add(new String[]{
                        String.valueOf(posicion++),
                        rs.getString("nombre"),
                        String.valueOf(rs.getInt("totalPedidos"))
                });
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener el top 5 de clientes: " + e.getMessage());
            e.printStackTrace();
        }

        return ranking;
    }

    public static boolean insertarPizza(Pizza pizza) {
        String sql = "INSERT INTO pizzas (nombre, descripcion, precio, imagen, activa) " +
                "VALUES (?, ?, ?, ?, TRUE)";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pizza.getNombre());
            ps.setString(2, pizza.getDescripcion());
            ps.setDouble(3, pizza.getPrecio());
            ps.setString(4, pizza.getImagen());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar la pizza: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean actualizarPizza(Pizza pizza) {
        String sql = "UPDATE pizzas SET nombre = ?, descripcion = ?, precio = ?, imagen = ? " +
                "WHERE id = ?";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pizza.getNombre());
            ps.setString(2, pizza.getDescripcion());
            ps.setDouble(3, pizza.getPrecio());
            ps.setString(4, pizza.getImagen());
            ps.setInt(5, pizza.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar la pizza: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
