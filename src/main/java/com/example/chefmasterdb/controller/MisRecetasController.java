package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.RecetaDAO;
import com.example.chefmasterdb.model.Receta;
import com.example.chefmasterdb.sesion.UsuarioSesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class MisRecetasController {

    public Button btnAgregar;
    @FXML
    private FlowPane contenedorRecetas;

    private RecetaDAO recetaDAO = new RecetaDAO();

    @FXML
    public void initialize() {
        cargarRecetasDelUsuario();
    }

    private void cargarRecetasDelUsuario() {
        contenedorRecetas.getChildren().clear();

        if (UsuarioSesion.getUsuarioActual() == null) {
            // No hay usuario logueado, no mostramos recetas
            return;
        }

        int usuarioId = UsuarioSesion.getUsuarioActual().getIdUsuario();

        try {
            // Este método debe devolver solo las recetas del usuario
            List<Receta> recetas = recetaDAO.listarPorUsuario(usuarioId);

            for (Receta r : recetas) {
                contenedorRecetas.getChildren().add(crearTarjeta(r));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private VBox crearTarjeta(Receta r) {
        VBox tarjeta = new VBox();
        tarjeta.setSpacing(5);
        tarjeta.setStyle("-fx-background-color: #ffffff; -fx-padding: 15; -fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-radius: 8;");
        tarjeta.setPrefWidth(240);

        Label lblNombre = new Label(r.getNombre());
        lblNombre.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label lblDificultad = new Label("Dificultad: " + r.getDificultad());
        Label lblTiempo = new Label("Tiempo: " + r.getTiempoMinutos() + " min");

        Button btnEditar = new Button("Editar");
        btnEditar.setOnAction(e -> abrirEditarReceta(r));

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #ff6e6e; -fx-text-fill: white;");
        btnEliminar.setOnAction(e -> eliminarReceta(r));

        tarjeta.getChildren().addAll(lblNombre, lblDificultad, lblTiempo, btnEditar, btnEliminar);

        return tarjeta;
    }

    private void eliminarReceta(Receta r) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar receta");
        alert.setHeaderText("¿Seguro que deseas eliminar esta receta?");
        alert.setContentText(r.getNombre());

        alert.showAndWait().ifPresent(res -> {
            if (res.getText().equals("Aceptar")) {
                try {
                    recetaDAO.eliminar(r.getId());
                    cargarRecetasDelUsuario();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void abrirCrearReceta() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/crearReceta.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Nueva receta");
            stage.showAndWait();

            cargarRecetasDelUsuario();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirEditarReceta(Receta receta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/editar_receta.fxml"));
            Parent root = loader.load();

            EditarRecetaController controller = loader.getController();
            controller.setReceta(receta);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Editar receta");
            stage.showAndWait();

            cargarRecetasDelUsuario();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
