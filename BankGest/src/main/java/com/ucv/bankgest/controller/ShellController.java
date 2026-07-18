package com.ucv.bankgest.controller;

import com.ucv.bankgest.model.Rol;
import com.ucv.bankgest.model.Usuario;
import com.ucv.bankgest.config.AppContext;
import com.ucv.bankgest.service.Navegador;
import com.ucv.bankgest.service.SesionService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

// controlador "cascaron": la barra de arriba siempre esta visible,
// solo cambia lo de adentro (el centro). El usuario elige un modulo
// y el menu sigue ahi arriba, sin necesidad de darle "Volver".
public class ShellController {

    @FXML private Label lblBienvenida;
    @FXML private Button btnClientes;
    @FXML private Button btnPrestamos;
    @FXML private StackPane contenido;

    // INYECCION DE DEPENDENCIAS: el AppContext llega desde afuera y se reutiliza
    // para cargar cada modulo con sus propias dependencias ya resueltas.
    private final AppContext contexto;

    public ShellController(AppContext contexto) {
        this.contexto = contexto;
    }

    @FXML
    public void initialize() {
        Usuario usuario = SesionService.getInstancia().getUsuarioActual();
        lblBienvenida.setText("Bienvenido");

        // el cajero no gestiona clientes ni prestamos, solo cuentas y operaciones
        boolean esAdmin = usuario.getRol() == Rol.ADMIN;
        btnClientes.setVisible(esAdmin);
        btnClientes.setManaged(esAdmin);
        btnPrestamos.setVisible(esAdmin);
        btnPrestamos.setManaged(esAdmin);

        onCuentas(); // modulo que se muestra apenas se entra
    }

    @FXML
    private void onCuentas() {
        cargarContenido("/com/ucv/bankgest/cuenta-view.fxml");
    }

    @FXML
    private void onClientes() {
        cargarContenido("/com/ucv/bankgest/cliente-view.fxml");
    }

    @FXML
    private void onOperaciones() {
        cargarContenido("/com/ucv/bankgest/transaccion-view.fxml");
    }

    @FXML
    private void onPrestamos() {
        cargarContenido("/com/ucv/bankgest/prestamo-view.fxml");
    }

    @FXML
    private void onCerrarSesion() throws Exception {
        SesionService.getInstancia().cerrarSesion();
        Stage stage = (Stage) lblBienvenida.getScene().getWindow();
        Navegador.irA(stage, "/com/ucv/bankgest/login-view.fxml",
                "BankGest - Sistema de Gestion Bancaria", contexto);
    }

    // carga un modulo dentro del mismo panel, sin abrir una ventana nueva
    private void cargarContenido(String rutaFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            loader.setControllerFactory(contexto);
            Parent vista = loader.load();
            contenido.getChildren().setAll(vista);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
