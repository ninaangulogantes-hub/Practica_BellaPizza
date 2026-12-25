package com.example.bellapizza.cliente;

import com.example.bellapizza.BD.UsuarioDAO;
import com.example.bellapizza.InicioController;
import com.example.bellapizza.entities.Pizza;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Optional;

public class CartaController {

    @FXML
    public TilePane contenedorPizzas;
    @FXML
    public Label labelUsuario;

    @FXML
    public void initialize() {
        if (InicioController.usuarioLog != null && labelUsuario != null) {
            labelUsuario.setText(InicioController.usuarioLog.getUsuario());
        }

        if (contenedorPizzas == null) {
            return;
        }

        ArrayList<Pizza> pizzas = UsuarioDAO.rellenarGestion();
        configurarYrellenar(contenedorPizzas, pizzas);

        if (!(contenedorPizzas.getParent() instanceof ScrollPane)) {
            Pane padre = (Pane) contenedorPizzas.getParent();
            if (padre != null) {
                int id = padre.getChildren().indexOf(contenedorPizzas);
                ScrollPane scroll = new ScrollPane(contenedorPizzas);
                scroll.setFitToWidth(true);
                scroll.setFitToHeight(true);

                if (padre instanceof AnchorPane) {
                    AnchorPane.setTopAnchor(scroll, 0.0);
                    AnchorPane.setBottomAnchor(scroll, 0.0);
                    AnchorPane.setLeftAnchor(scroll, 0.0);
                    AnchorPane.setRightAnchor(scroll, 0.0);
                } else if (padre instanceof VBox) {
                    VBox.setVgrow(scroll, Priority.ALWAYS);
                }

                if (id >= 0) {
                    padre.getChildren().set(id, scroll);
                }
            }
        } else {
            ScrollPane scroll = (ScrollPane) contenedorPizzas.getParent();
            scroll.setFitToWidth(true);
        }
    }
//rellena las tarjetas segun la infro
    private void configurarYrellenar(TilePane tilePane, ArrayList<Pizza> pizzas) {
        tilePane.getChildren().clear();
        if (!tilePane.getStyleClass().contains("carta-tilepane")) {
            tilePane.getStyleClass().add("carta-tilepane");
        }

        tilePane.setHgap(15);
        tilePane.setVgap(15);
        tilePane.setPrefColumns(2);
        tilePane.setPrefTileWidth(210);
        tilePane.setTileAlignment(Pos.TOP_CENTER);

        if (pizzas == null || pizzas.isEmpty()) {
            tilePane.getChildren().add(new Label("No hay pizzas disponibles en este momento."));
            return;
        }

        for (Pizza pizza : pizzas) {
            tilePane.getChildren().add(crearTarjetaPizza(pizza));
        }
    }

    private VBox crearTarjetaPizza(Pizza pizza) {
        VBox card = new VBox();
        card.getStyleClass().add("tarjeta-pizza");

        ImageView imagenView = new ImageView();
        imagenView.setPreserveRatio(true);
        imagenView.getStyleClass().add("imagen-pizza");

        Image img = cargarImagenPizza(pizza.getImagen());
        if (img != null) {
            imagenView.setImage(img);
        } else {
            imagenView.setManaged(false);
            imagenView.setVisible(false);
        }

        String nombre = (pizza.getNombre() == null || pizza.getNombre().isBlank())
                ? "Sin nombre"
                : pizza.getNombre();
        Label lblNombre = new Label(nombre);
        lblNombre.setWrapText(true);
        lblNombre.getStyleClass().add("pizza-nombre");

        String desc = (pizza.getDescripcion() == null) ? "" : pizza.getDescripcion();
        Label lblDesc = new Label(desc);
        lblDesc.setWrapText(true);
        lblDesc.getStyleClass().add("pizza-desc");

        Label lblPrecio = new Label(String.format("%.2f €", pizza.getPrecio()));
        lblPrecio.getStyleClass().add("pizza-precio");

        Button btnComprar = new Button("Comprar");
        btnComprar.getStyleClass().add("btn-comprar");
        btnComprar.setOnAction(e -> procesarCompra(pizza));

        card.getChildren().addAll(imagenView, lblNombre, lblDesc, lblPrecio, btnComprar);
        return card;
    }

    private Image cargarImagenPizza(String imagen) {
        if (imagen == null || imagen.isBlank()) {
            return null;
        }

        String limpia = imagen.trim().replace("\\", "/");

        String prefijo = "src/main/resources";
        if (limpia.startsWith(prefijo)) {
            limpia = limpia.substring(prefijo.length());
        }
        if (!limpia.startsWith("/")) {
            limpia = "/" + limpia;
        }

        InputStream is = getClass().getResourceAsStream(limpia);
        if (is != null) {
            return new Image(is);
        }

        int ultimaBarra = limpia.lastIndexOf('/');
        if (ultimaBarra >= 0) {
            String soloArchivo = limpia.substring(ultimaBarra + 1);
            InputStream isCarta = getClass().getResourceAsStream(
                    "/com/example/bellapizza/images/cliente/carta/" + soloArchivo
            );
            if (isCarta != null) {
                return new Image(isCarta);
            }
        }

        java.io.File archivo = new java.io.File(imagen.trim());
        if (archivo.exists()) {
            return new Image(archivo.toURI().toString());
        }

        System.out.println("No se encontró imagen para: " + imagen);
        return null;
    }

    private void procesarCompra(Pizza pizza) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar pedido");
        alert.setContentText("¿Quieres pedir la pizza " + pizza.getNombre() + "?");

        Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String userActual = (InicioController.usuarioLog != null)
                    ? InicioController.usuarioLog.getUsuario()
                    : "";

            boolean ok = UsuarioDAO.realizarPedido(userActual, pizza.getNombre(), 1);
            Alert info = new Alert(ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            info.setTitle(ok ? "Pedido realizado" : "Error");
            info.setContentText(ok
                    ? "Tu pedido se ha registrado correctamente."
                    : "No se ha podido registrar el pedido.");
            info.showAndWait();
        }
    }
}