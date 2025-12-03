package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.UsuarioDAO;
import com.example.chefmasterdb.model.Usuario;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;

public class RegistroController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPass1;
    @FXML private PasswordField txtPass2;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML private StackPane panelRegistro;
    @FXML private Button btnRegistrar;

    @FXML
    public void initialize() {
        // 1️⃣ Animación de entrada del panel
        FadeTransition fade = new FadeTransition(Duration.millis(1000), panelRegistro);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(1000), panelRegistro);
        slide.setFromY(-50);
        slide.setToY(0);
        ParallelTransition entrada = new ParallelTransition(fade, slide);
        entrada.play();

        // 2️⃣ Hover y efecto click del botón
        btnRegistrar.setOnMouseEntered(e -> btnRegistrar.setStyle("-fx-background-color: #66bb6a; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;"));
        btnRegistrar.setOnMouseExited(e -> btnRegistrar.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;"));
        btnRegistrar.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btnRegistrar);
            st.setToX(0.95);
            st.setToY(0.95);
            st.play();
        });
        btnRegistrar.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btnRegistrar);
            st.setToX(1);
            st.setToY(1);
            st.play();
        });

        // 3️⃣ Animación al enfocar los campos
        addFocusAnimation(txtNombre);
        addFocusAnimation(txtEmail);
        addFocusAnimation(txtPass1);
        addFocusAnimation(txtPass2);
    }

    private void addFocusAnimation(TextField field) {
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), field);
            st.setToX(newVal ? 1.02 : 1);
            st.setToY(newVal ? 1.02 : 1);
            st.play();
        });
    }

    @FXML
    private void registrarUsuario() throws SQLException {
        String nombre = txtNombre.getText();
        String email = txtEmail.getText();
        String p1 = txtPass1.getText();
        String p2 = txtPass2.getText();

        if (nombre.isEmpty() || email.isEmpty() || p1.isEmpty() || p2.isEmpty()) {
            alerta("Error", "Rellena todos los campos", Alert.AlertType.ERROR);
            return;
        }

        if (!p1.equals(p2)) {
            alerta("Error", "Las contraseñas no coinciden", Alert.AlertType.ERROR);
            return;
        }

        Usuario u = new Usuario(nombre, email, p1);

        if (usuarioDAO.registrar(u)) {
            alerta("Éxito", "Usuario registrado correctamente", Alert.AlertType.INFORMATION);
            volverLogin();
        } else {
            alerta("Error", "No se pudo registrar el usuario", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void volverLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/login.fxml"));
            Stage stage = (Stage) txtNombre.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void alerta(String titulo, String msg, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
