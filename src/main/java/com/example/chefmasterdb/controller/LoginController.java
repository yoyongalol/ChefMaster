package com.example.chefmasterdb.controller;

import com.example.chefmasterdb.dao.UsuarioDAO;
import com.example.chefmasterdb.model.Usuario;
import com.example.chefmasterdb.sesion.UsuarioSesion;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtPassword;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML private StackPane panelLogin;
    @FXML private Button btnLogin;
    @FXML
    public void initialize() {
        // 1️⃣ Animación de entrada del panel
        FadeTransition fade = new FadeTransition(Duration.millis(1000), panelLogin);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(1000), panelLogin);
        slide.setFromY(-50);
        slide.setToY(0);
        ParallelTransition entrada = new ParallelTransition(fade, slide);
        entrada.play();

        // 2️⃣ Hover y efecto de click del botón
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #66bb6a; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;"));
        btnLogin.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btnLogin);
            st.setToX(0.95);
            st.setToY(0.95);
            st.play();
        });
        btnLogin.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btnLogin);
            st.setToX(1);
            st.setToY(1);
            st.play();
        });

        // 3️⃣ Animación al enfocar los campos
        addFocusAnimation(txtEmail);
        addFocusAnimation(txtPassword);
    }

    private void addFocusAnimation(TextField field) {
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                // Expande suavemente al enfocar
                ScaleTransition st = new ScaleTransition(Duration.millis(200), field);
                st.setToX(1.02);
                st.setToY(1.02);
                st.play();
            } else {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), field);
                st.setToX(1);
                st.setToY(1);
                st.play();
            }
        });
    }


    @FXML
    private void abrirRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/registro.fxml"));
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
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

    @FXML
    private void login(ActionEvent actionEvent) throws SQLException {
        String email = txtEmail.getText();
        String password = txtPassword.getText();

        Usuario usuario = usuarioDAO.login(email, password);

        if (usuario != null) {
            UsuarioSesion.iniciarSesion(usuario);
            mostrarAlerta("Bienvenido", "¡Bienvenido " + usuario.getNombre() + "!", Alert.AlertType.INFORMATION);

            // Abrir pantalla principal
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/chefmasterdb/views/principal.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle("ChefMaster - Principal");
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                mostrarAlerta("Error", "No se pudo abrir la pantalla principal", Alert.AlertType.ERROR);
            }

        } else {
            mostrarAlerta("Error", "Usuario o contraseña incorrectos", Alert.AlertType.ERROR);
        }
    }
}
