package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.RecetaDAO;
import com.example.chefmasterdb.model.Categoria;
import com.example.chefmasterdb.model.Ingrediente;
import com.example.chefmasterdb.model.Receta;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EditarRecetaController {

    @FXML
    private TextField txtNombre;

    @FXML
    private ComboBox<String> comboCategoria;

    @FXML
    private ComboBox<String> comboDificultad;

    @FXML
    private Slider sliderDuracion;

    @FXML
    private Label lblDuracion;

    @FXML
    private TextArea txtInstrucciones;

    @FXML
    private ListView<String> listaIngredientes;

    @FXML
    private TextField txtNuevoIngrediente;

    private Receta receta;
    private RecetaDAO recetaDAO = new RecetaDAO();

    /** ============================
     *  ABRIR VENTANA MODAL
     *  ============================ */
    public static void show(Receta receta) {
        try {
            FXMLLoader loader = new FXMLLoader(EditarRecetaController.class.getResource("/com/example/chefmasterdb/views/editar_receta.fxml"));
            VBox root = loader.load();

            EditarRecetaController controller = loader.getController();
            controller.setReceta(receta);

            Stage stage = new Stage();
            stage.setTitle("Editar Receta");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** ============================
     *  SETEAR RECETA
     *  ============================ */
    public void setReceta(Receta receta) {
        this.receta = receta;

        try {
            List<String> categorias = recetaDAO.listarNombresCategorias();
            comboCategoria.setItems(FXCollections.observableArrayList(categorias));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        comboDificultad.setItems(FXCollections.observableArrayList("Fácil", "Media", "Difícil"));

        // Cargar datos si ya existe la receta
        if (receta.getId() != 0) {
            txtNombre.setText(receta.getNombre());
            txtInstrucciones.setText(receta.getInstrucciones());
            sliderDuracion.setValue(receta.getDuracion());
            lblDuracion.setText("Duración: " + receta.getDuracion() + " min");
            comboDificultad.getSelectionModel().select(receta.getDificultad());

            if (receta.getCategoria() != null)
                comboCategoria.getSelectionModel().select(receta.getCategoria().getNombre());

            List<String> ingNombres = new ArrayList<>();
            if (receta.getIngredientes() != null) {
                for (Ingrediente ing : receta.getIngredientes()) {
                    ingNombres.add(ing.getNombre());
                }
            }
            listaIngredientes.setItems(FXCollections.observableArrayList(ingNombres));
        }

        // Listener slider
        sliderDuracion.valueProperty().addListener((obs, oldVal, newVal) ->
                lblDuracion.setText("Duración: " + newVal.intValue() + " min")
        );
    }

    /** ============================
     *  AGREGAR INGREDIENTE
     *  ============================ */
    @FXML
    private void agregarIngrediente() {
        String nombre = txtNuevoIngrediente.getText().trim();
        if (!nombre.isEmpty()) {
            listaIngredientes.getItems().add(nombre);
            txtNuevoIngrediente.clear();
        }
    }

    /** ============================
     *  QUITAR INGREDIENTE
     *  ============================ */
    @FXML
    private void quitarIngrediente() {
        int index = listaIngredientes.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            listaIngredientes.getItems().remove(index);
        }
    }

    /** ============================
     *  GUARDAR RECETA
     *  ============================ */
    @FXML
    private void guardarReceta() {
        receta.setNombre(txtNombre.getText());
        receta.setInstrucciones(txtInstrucciones.getText());
        receta.setDuracion((int) sliderDuracion.getValue());
        receta.setDificultad(comboDificultad.getSelectionModel().getSelectedItem());

        String catNombre = comboCategoria.getSelectionModel().getSelectedItem();
        if (catNombre != null) {
            try {
                List<String> nombresCat = recetaDAO.listarNombresCategorias();
                if (nombresCat.contains(catNombre)) {
                    receta.setCategoria(new Categoria(nombresCat.indexOf(catNombre)+1, catNombre, ""));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        List<Ingrediente> ingredientes = new ArrayList<>();
        for (String nombreIng : listaIngredientes.getItems()) {
            ingredientes.add(new Ingrediente(0, nombreIng, false));
        }
        receta.setIngredientes(ingredientes);

        try {
            if (receta.getId() == 0) {
                recetaDAO.insertar(receta, receta.getIngredientes()); // Inserta nueva receta
            } else {
                recetaDAO.actualizar(receta); // Actualiza receta existente
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Cerrar ventana
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }

    /** ============================
     *  CANCELAR EDICIÓN
     *  ============================ */
    @FXML
    private void cancelar() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
