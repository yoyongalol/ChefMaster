package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.RecetaDAO;
import com.example.chefmasterdb.model.Categoria;
import com.example.chefmasterdb.model.Receta;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class DetalleRecetaController {

    @FXML private Label lblNombre;
    @FXML private Label lblCategoria;
    @FXML private Label lblDificultad;
    @FXML private Label lblDuracion;

    @FXML private TextArea txtIngredientes;
    @FXML private TextArea txtInstrucciones;

    private Receta receta;
    private final RecetaDAO recetaDAO = new RecetaDAO();
    private Stage stage;

    // ===========================================================
    // SETTERS
    // ===========================================================
    public void setReceta(Receta receta) {
        this.receta = receta;

        lblNombre.setText(receta.getNombre());

        if (receta.getCategoria() != null)
            lblCategoria.setText("Categoría: " + receta.getCategoria().getNombre());
        else
            lblCategoria.setText("Categoría: Sin asignar");

        lblDificultad.setText("Dificultad: " + receta.getDificultad());
        lblDuracion.setText("Duración: " + receta.getDuracion() + " min");

        // Lista de ingredientes en texto
        StringBuilder ing = new StringBuilder();
        receta.getIngredientes().forEach(i -> ing.append("- ").append(i.getNombre()).append("\n"));
        txtIngredientes.setText(ing.toString());

        txtInstrucciones.setText(receta.getInstrucciones());
    }

    // ===========================================================
    // CERRAR VENTANA
    // ===========================================================
    @FXML
    private void cerrar() {
        Stage stage = (Stage) lblNombre.getScene().getWindow();
        stage.close();
    }

    // ===========================================================
    // EDITAR RECETA
    // ===========================================================
    @FXML
    private void editarReceta() {

        TextInputDialog dialog = new TextInputDialog(receta.getNombre());
        dialog.setTitle("Editar nombre");
        dialog.setHeaderText("Editar nombre de la receta");
        dialog.setContentText("Nuevo nombre:");
        Optional<String> nuevoNombre = dialog.showAndWait();
        nuevoNombre.ifPresent(receta::setNombre);

        // Editar instrucciones
        TextArea areaInstrucciones = new TextArea(receta.getInstrucciones());
        areaInstrucciones.setPrefRowCount(10);

        Dialog<ButtonType> dialog2 = new Dialog<>();
        dialog2.setTitle("Editar instrucciones");
        dialog2.setHeaderText("Modifica las instrucciones");
        dialog2.getDialogPane().setContent(areaInstrucciones);
        dialog2.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> res2 = dialog2.showAndWait();
        if (res2.isPresent() && res2.get() == ButtonType.OK) {
            receta.setInstrucciones(areaInstrucciones.getText());
        }

        // Editar duración
        TextInputDialog dialog3 = new TextInputDialog(String.valueOf(receta.getDuracion()));
        dialog3.setTitle("Editar duración");
        dialog3.setHeaderText("Duración en minutos");
        dialog3.setContentText("Duración:");
        Optional<String> nuevaDuracion = dialog3.showAndWait();
        nuevaDuracion.ifPresent(d -> receta.setDuracion(Integer.parseInt(d)));

        // Confirmación de guardado
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setHeaderText("¿Guardar los cambios?");
        Optional<ButtonType> confirm = alerta.showAndWait();

        if (confirm.isEmpty() || confirm.get() != ButtonType.OK) return;

        recetaDAO.actualizar(receta);

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setHeaderText("Receta actualizada correctamente");
        ok.show();

        cerrar();

    }

    // ===========================================================
    // ELIMINAR RECETA
    // ===========================================================
    @FXML
    private void eliminarReceta() {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Eliminar receta");
        alerta.setHeaderText("¿Seguro que quieres eliminar esta receta?");
        alerta.setContentText("Esta acción es irreversible.");

        Optional<ButtonType> result = alerta.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        try {
            recetaDAO.eliminar(receta.getId());

            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setHeaderText("Receta eliminada correctamente.");
            ok.show();

            cerrar();

        } catch (SQLException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Error al eliminar receta");
            error.setContentText(e.getMessage());
            error.show();
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
