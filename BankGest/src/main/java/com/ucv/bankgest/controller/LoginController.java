package com.ucv.bankgest.controller;

import com.ucv.bankgest.config.AppContext;
import com.ucv.bankgest.service.Navegador;
import com.ucv.bankgest.service.SesionService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

// pantalla de inicio de sesion.
// usuarios de prueba:  admin / admin123   y   cajero / caja123
public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;

    // INYECCION DE DEPENDENCIAS: el AppContext se pasa al navegador
    // para que la siguiente pantalla tambien reciba sus dependencias
    private final AppContext contexto;

    public LoginController(AppContext contexto) {
        this.contexto = contexto;
    }

    @FXML
    private void onIngresar() throws Exception {
        String user = txtUsuario.getText().trim();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Completa usuario y contrasena.");
            return;
        }

        boolean ok = SesionService.getInstancia().iniciarSesion(user, pass);
        if (!ok) {
            lblMensaje.setText("Usuario o contrasena incorrectos.");
            return;
        }

        Stage stage = (Stage) txtUsuario.getScene().getWindow();
        Navegador.irA(stage, "/com/ucv/bankgest/shell-view.fxml",
                "BankGest - Sistema de Gestion Bancaria", contexto);
    }
}
