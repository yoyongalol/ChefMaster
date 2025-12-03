package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.RecetaDAO;
import com.example.chefmasterdb.dao.RecetaIngredienteDAO;
import com.example.chefmasterdb.model.Categoria;
import com.example.chefmasterdb.model.Ingrediente;
import com.example.chefmasterdb.model.Receta;
import com.example.chefmasterdb.model.RecetaIngrediente;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.image.Image;
import java.awt.*;
import javafx.scene.image.ImageView;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> comboCategoria;
    @FXML private ComboBox<String> comboDificultad;
    @FXML private Slider sliderDuracion;
    @FXML private Label lblDuracion;
    @FXML private FlowPane contenedorRecetas;

    private RecetaDAO recetaDAO = new RecetaDAO();

    @FXML
    public void initialize() {
        contenedorRecetas.getChildren().clear();

        // Cargar filtros y recetas
        cargarFiltros();
        cargarTodasLasRecetas();

        // Actualizar label del slider al moverlo
        sliderDuracion.valueProperty().addListener((obs, oldVal, newVal) ->
                lblDuracion.setText("Duración máx: " + newVal.intValue() + " min")
        );

        // Animación inicial de las tarjetas al cargarse
        animarTarjetas(contenedorRecetas.getChildren());

        // Animación hover para botones laterales
//        agregarHoverBoton(btnBuscar);
//        agregarHoverBoton(btnPerfil);
//        agregarHoverBoton(btnMisRecetas);
//        agregarHoverBoton(btnCrearReceta);
    }

    // ---------------- Animaciones ----------------

    private void animarTarjetas(List<Node> tarjetas) {
        for (Node node : tarjetas) {
            node.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(400), node);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

            node.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
                st.setToX(1.05);
                st.setToY(1.05);
                st.play();
            });
            node.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            });
        }
    }

    private void agregarHoverBoton(Button btn) {
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "; -fx-background-color: #2ecc71;"));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle() + "; -fx-background-color: #27ae60;"));
    }

    /**
     * Aplica animación de filtrado: desaparecen las tarjetas actuales y aparecen las filtradas
     */
    private void aplicarFiltrosAnimados(List<Node> nuevasTarjetas) {
        for (Node node : contenedorRecetas.getChildren()) {
            FadeTransition ft = new FadeTransition(Duration.millis(200), node);
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.play();
        }

        PauseTransition pause = new PauseTransition(Duration.millis(210));
        pause.setOnFinished(e -> {
            contenedorRecetas.getChildren().clear();
            contenedorRecetas.getChildren().addAll(nuevasTarjetas);
            animarTarjetas(nuevasTarjetas);
        });
        pause.play();
    }

    private void cargarFiltros() {
        try {
            List<String> categorias = recetaDAO.listarNombresCategorias();
            categorias.add(0, "Todas");
            comboCategoria.setItems(FXCollections.observableArrayList(categorias));
            comboCategoria.getSelectionModel().selectFirst();

            comboDificultad.setItems(FXCollections.observableArrayList("Todas", "Fácil", "Media", "Difícil"));
            comboDificultad.getSelectionModel().selectFirst();

            sliderDuracion.setMin(0);
            sliderDuracion.setMax(120);
            sliderDuracion.setValue(120);
            lblDuracion.setText("Duración máx: 120 min");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void buscarRecetas() {
        contenedorRecetas.getChildren().clear();

        String texto = txtBuscar.getText().trim();
        String categoria = comboCategoria.getSelectionModel().getSelectedItem();
        String dificultad = comboDificultad.getSelectionModel().getSelectedItem();
        int duracionMax = (int) sliderDuracion.getValue();

        try {
            List<Receta> recetas = recetaDAO.buscarFiltrando(texto, categoria, dificultad, duracionMax);
            //recetas.forEach(this::agregarTarjetaReceta);

            for (Receta receta : recetas) {
                agregarTarjetaReceta(receta);
                System.out.printf(receta.getNombre());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarTodasLasRecetas() {
        contenedorRecetas.getChildren().clear();
        try {
            List<Receta> recetas = recetaDAO.listarTodas();
            for (Receta receta : recetas) {
                agregarTarjetaReceta(receta);
                System.out.printf(receta.getNombre());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void agregarTarjetaReceta(Receta receta) {
        VBox tarjeta = new VBox();
        tarjeta.setSpacing(8);
        tarjeta.setPrefSize(250, 280); // un poco más alto para la imagen
        tarjeta.setStyle("-fx-background-color: #eafaf1; -fx-padding: 15; -fx-background-radius: 10; "
                + "-fx-border-radius: 10; -fx-border-color: #27ae60; -fx-border-width: 1;");

        // ---------------- Imagen ----------------
        ImageView imagenView;
        try {
            // Usamos la URL de la receta si existe, sino la imagen por defecto
            String rutaImagen = (receta.getImageUrl() != null && !receta.getImageUrl().isEmpty())
                    ? receta.getImageUrl()
                    : "/com/example/chefmasterdb/images/default.png";

            Image imagen = new Image(rutaImagen, true);
            imagenView = new ImageView(imagen);
            imagenView.setFitWidth(220);   // ancho uniforme
            imagenView.setFitHeight(120);  // alto uniforme
            imagenView.setPreserveRatio(true); // mantiene proporción original
            imagenView.setSmooth(true);
        } catch (Exception e) {
            e.printStackTrace();
            imagenView = new ImageView(); // imagen vacía si falla
        }

        // ---------------- Texto ----------------
        Label nombre = new Label(receta.getNombre());
        nombre.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        Label dificultad = new Label("Dificultad: " + receta.getDificultad());
        Label tiempo = new Label("Duración: " + receta.getDuracion() + " min");

        String categoriaTexto = (receta.getCategoria() != null) ? receta.getCategoria().getNombre() : "Sin categoría";
        Label categoria = new Label("Categoría: " + categoriaTexto);

        StringBuilder ingredientesTexto = new StringBuilder();
        if (receta.getIngredientes() != null && !receta.getIngredientes().isEmpty()) {
            for (Ingrediente ing : receta.getIngredientes()) {
                ingredientesTexto.append(ing.getNombre()).append(", ");
            }
            ingredientesTexto.setLength(ingredientesTexto.length() - 2); // quitar última coma
        } else {
            ingredientesTexto.append("Sin ingredientes");
        }
        Label ingredientes = new Label("Ingredientes: " + ingredientesTexto);

        // ---------------- Agregar todo a la tarjeta ----------------
        tarjeta.getChildren().addAll(imagenView, nombre, dificultad, tiempo, categoria, ingredientes);

        // ---------------- Click para detalle ----------------
        tarjeta.setOnMouseClicked(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/detalle_receta.fxml"));
                Stage stage = new Stage();
                stage.setScene(new Scene(loader.load()));
                DetalleRecetaController controller = loader.getController();
                controller.setReceta(receta);
                controller.setStage(stage);
                stage.setTitle("Detalle de " + receta.getNombre());
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        contenedorRecetas.getChildren().add(tarjeta);
    }


    // Botones laterales
    @FXML
    public void abrirPerfil() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/confUsuario.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Mi perfil");

            // Pasar usuario al controlador
            ConfUsuarioController controller = loader.getController();
            controller.cargarUsuario();

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void crearReceta() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/crearReceta.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Mis Recetas");
        stage.show();
    }

    @FXML
    private void abrirMisRecetas() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/mis_recetas.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Mis Recetas");
        stage.show();
    }

}
