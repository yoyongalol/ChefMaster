package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.UsuarioDAO;
import com.example.chefmasterdb.model.Usuario;
import com.example.chefmasterdb.sesion.UsuarioSesion;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.sql.SQLException;

public class ConfUsuarioController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public void cargarUsuario() {
        Usuario u = UsuarioSesion.getUsuarioActual();
        if (u != null) {
            txtNombre.setText(u.getNombre());
            txtEmail.setText(u.getEmail());
        }
    }

    @FXML
    private void guardarCambios() throws SQLException {
        Usuario usuario = UsuarioSesion.getUsuarioActual();
        if (usuario == null) return;

        usuario.setNombre(txtNombre.getText());
        usuario.setEmail(txtEmail.getText());

        // Si escribió nueva contraseña, se cambia
        if (!txtPassword.getText().isEmpty()) {
            usuario.setPassword(txtPassword.getText());
        }

        boolean actualizado = usuarioDAO.actualizar(usuario);

        if (actualizado) {
            mostrarAlerta("Éxito", "Datos actualizados correctamente", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta("Error", "No se pudieron guardar los cambios", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cerrarSesion() {
        try {
            UsuarioSesion.cerrarSesion();

            // Cerrar todas las ventanas abiertas
            for (Stage stage : Stage.getWindows().stream().filter(w -> w instanceof Stage).map(w -> (Stage) w).toList()) {
                stage.close();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/login.fxml"));
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(loader.load()));
            loginStage.setTitle("Iniciar Sesión");
            loginStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(String titulo, String msg, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
