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

    public static ArrayList<Pizza> rellenarGestion() {
        ArrayList<Pizza> pizzas = new ArrayList<>();
        java.util.Random random = new java.util.Random();

        String sql = "select id, nombre, descripcion, precio, imagen from pizzas where activa = true order by nombre";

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
//              Genera stock alearorio, no estaba especificado en el enunciado no sabia como gestionarlo sin un atributo en el objeto
                pizza.setStock((random.nextInt(4) + 3) * 10);
                pizzas.add(pizza);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener pizzas: " + e.getMessage());
        }

        return pizzas;
    }

    //  Funcion que da de baja una pizza
    public static boolean darDeBajaPizza(int idPizza) {
        String sql = "update pizzas set activa = false where id = ?";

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
        String sql = "select tipo from usuarios where usuario = ? and password = ? and activo = true";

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

        String sql = "select id, nombre, usuario, email, password, tipo from usuarios where usuario = ?";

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

    // Funcion que realiza un pedido
    public static boolean realizarPedido(String nombreUsuario, String nombrePizza, int cantidad) {
        if (cantidad <= 0) {
            return false;
        }

        String sqlPizza = "select id, precio from pizzas where nombre = ? and activa = true";
        String sqlUsuario = "select id from usuarios where usuario = ? and activo = true";
        String sqlInsert = "INSERT INTO pedidos (id_usuario, id_pizza, fecha, cantidad, precio, importe, estado) " +
                "values(?, ?, NOW(), ?, ?, ?, 'Pendiente')";

        try (Connection con = ConexionBD.abrirConexion()) {
//          Para que se manden juntas las sentencias sql no tener que hacer varias
            con.setAutoCommit(false);

            try {
                int idPizza;
                double precioUnitario;

                try (PreparedStatement psPizza = con.prepareStatement(sqlPizza)) {
                    psPizza.setString(1, nombrePizza);
                    try (ResultSet rs = psPizza.executeQuery()) {
                        if (!rs.next()) {
//                          rollback mysql igual al de emilio
                            con.rollback();
                            return false;
                        }
                        idPizza = rs.getInt("id");
                        precioUnitario = rs.getDouble("precio");
                    }
                }

                int idUsuario;
                try (PreparedStatement psUser = con.prepareStatement(sqlUsuario)) {
                    psUser.setString(1, nombreUsuario);
                    try (ResultSet rs = psUser.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        idUsuario = rs.getInt("id");
                    }
                }

                double importeTotal = precioUnitario * cantidad;
                boolean insertado;
                try (PreparedStatement psInsert = con.prepareStatement(sqlInsert)) {
                    psInsert.setInt(1, idUsuario);
                    psInsert.setInt(2, idPizza);
                    psInsert.setInt(3, cantidad);
                    psInsert.setDouble(4, precioUnitario);
                    psInsert.setDouble(5, importeTotal);

                    insertado = psInsert.executeUpdate() > 0;
                }

                if (!insertado) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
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

        String sql = "select p.fecha, pz.nombre as pizza, p.importe as precio, p.estado from pedidos p inner join pizzas pz on p.id_pizza = pz.id where p.id_usuario = ? order by p.fecha desc";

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

        String sql = "select id, nombre, usuario, email, activo from usuarios where tipo = 'cliente' and (nombre like ? OR usuario like ? OR email like ?) and activo = true order by nombre";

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

        String sql = "update usuarios set activo = false where id = ? and tipo = 'cliente'";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            System.out.println("cliente con id " + id + " borrado");
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al dar de baja al cliente" + e.getMessage());
            return false;
        }
    }

    //  Metodo que hace top 5 clientes segun numero de pedidos.
    public static ArrayList<String[]> crearTop() {
        ArrayList<String[]> ranking = new ArrayList<>();

        String sql = "select u.nombre, count(*) as totalPedidos from pedidos p inner join usuarios u on p.id_usuario = u.id group by u.id, u.nombre order by totalPedidos desc, u.nombre asc LIMIT 5";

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

    //  Funcion que inserta las pizzas
    public static boolean insertarPizza(Pizza pizza) {
        String sql = "insert into pizzas (nombre, descripcion, precio, imagen, activa) values (?, ?, ?, ?, true)";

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

    //  Funcion que actualiza las pizzas
    public static boolean actualizarPizza(Pizza pizza) {
        String sql = "update pizzas set nombre = ?, descripcion = ?, precio = ?, imagen = ? where id = ?";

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

    public static ArrayList<Pedidos> listarPedidosPropietario() {
        ArrayList<Pedidos> lista = new ArrayList<>();

        String sql = "select p.id, p.fecha, pz.nombre as pizza, p.importe as precio, p.estado from pedidos p, pizzas pz where p.id_pizza = pz.id order by p.fecha DESC";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pedidos pedido = new Pedidos();
                pedido.setId(rs.getInt("id"));
                pedido.setFecha(rs.getString("fecha"));
                pedido.setPizza(rs.getString("pizza"));
                pedido.setPrecio(rs.getString("precio"));
                pedido.setEstado(rs.getString("estado"));
                lista.add(pedido);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public static boolean actualizarEstadoPedido(int idPedido, String nuevoEstado) {
        String sql = "update pedidos set estado = ? where id = ?";

        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPedido);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean actualizarUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }

        String sql = "update usuarios set nombre = ?, usuario = ?, email = ?, password = ? where id = ?";
        try (Connection con = ConexionBD.abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getUsuario());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getPassword());
            ps.setInt(5, usuario.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
