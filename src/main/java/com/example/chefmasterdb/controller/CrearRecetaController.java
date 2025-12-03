package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.RecetaDAO;
import com.example.chefmasterdb.model.Categoria;
import com.example.chefmasterdb.model.Ingrediente;
import com.example.chefmasterdb.model.Receta;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CrearRecetaController {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextArea txtInstrucciones;

    @FXML
    private TextField txtTiempo;

    @FXML
    private ComboBox<String> cbDificultad;

    @FXML
    private ComboBox<Categoria> comboCategoria;

    @FXML
    private ListView<Ingrediente> listaIngredientes;

    @FXML
    private TextField txtNuevoIngrediente;

    private RecetaDAO recetaDAO;

    private int usuarioId; // <-- variable para el usuario logueado

    public void setUsuarioId(int id) {
        this.usuarioId = id;
    }

    @FXML
    public void initialize() {
        recetaDAO = new RecetaDAO();

        // Inicializar ComboBox de dificultad
        cbDificultad.setItems(FXCollections.observableArrayList("Fácil", "Media", "Difícil"));

        // Inicializar ComboBox de categorías desde la base de datos
        try {
            List<Categoria> categorias = recetaDAO.listarCategorias(); // <-- obtener todas las categorías con id
            comboCategoria.setItems(FXCollections.observableArrayList(categorias));
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "No se pudieron cargar las categorías.");
        }
    }


    @FXML
    public void agregarIngrediente() {
        String nombre = txtNuevoIngrediente.getText().trim();
        if (nombre.isEmpty()) return;

        try {
            Ingrediente ing = recetaDAO.obtenerIngredientePorNombre(nombre); // método DAO que devuelve Ingrediente
            if (ing != null) {
                if (!listaIngredientes.getItems().contains(ing)) {
                    listaIngredientes.getItems().add(ing);
                }
                txtNuevoIngrediente.clear();
            } else {
                showAlert("Ingrediente no existe", "El ingrediente '" + nombre + "' no está registrado en la base de datos.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "No se pudo verificar el ingrediente.");
        }
    }

    @FXML
    public void crearReceta() {
        String nombre = txtNombre.getText().trim();
        String instrucciones = txtInstrucciones.getText().trim();
        String tiempoStr = txtTiempo.getText().trim();
        String dificultad = cbDificultad.getValue();
        Categoria categoria = comboCategoria.getValue();

        if (nombre.isEmpty() || instrucciones.isEmpty() || tiempoStr.isEmpty() || dificultad == null) {
            showAlert("Datos incompletos", "Debes completar todos los campos.");
            return;
        }

        int duracion;
        try {
            duracion = Integer.parseInt(tiempoStr);
        } catch (NumberFormatException e) {
            showAlert("Tiempo inválido", "El tiempo debe ser un número.");
            return;
        }

        Receta receta = new Receta();
        receta.setNombre(nombre);
        receta.setInstrucciones(instrucciones);
        receta.setDuracion(duracion);
        receta.setDificultad(dificultad);
        receta.setCategoria(categoria);
        receta.setIngredientes(new ArrayList<>(listaIngredientes.getItems()));
        receta.setUsuarioId(usuarioId); // <-- aquí usamos la variable del usuario logueado

        try {
            recetaDAO.insertar(receta, receta.getIngredientes());

            // Si llegó hasta aquí, la receta se creó correctamente
            // Cerrar la ventana actual
            Stage stage = (Stage) txtNombre.getScene().getWindow();
            stage.close();

        } catch (SQLException e) {
            e.printStackTrace(); // esto imprimirá el error real en la consola

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error al crear receta");
            alert.setHeaderText("No se pudo crear la receta");
            alert.setContentText(e.getMessage()); // muestra el mensaje real
            alert.showAndWait();
        }
    }

    private void limpiarFormulario() {
        txtNombre.clear();
        txtInstrucciones.clear();
        txtTiempo.clear();
        cbDificultad.getSelectionModel().clearSelection();
        comboCategoria.getSelectionModel().clearSelection();
        listaIngredientes.getItems().clear();
    }

    private void showAlert(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    public void quitarIngrediente() {
        Ingrediente seleccionado = listaIngredientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            listaIngredientes.getItems().remove(seleccionado);
        } else {
            showAlert("Atención", "Debes seleccionar un ingrediente para quitar.");
        }
    }

}
