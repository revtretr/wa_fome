package com.ucv.bankgest;

import com.ucv.bankgest.config.AppContext;
import com.ucv.bankgest.config.DataBaseConfig;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // 1. Antes de cargar cualquier pantalla, se verifica la conexion a la BD.
        //    Si falla, se muestra una alerta con los pasos a revisar y la app se cierra
        //    de forma ordenada (en vez de reventar con NullPointerException).
        try {
            DataBaseConfig.verificarConexion();
        } catch (RuntimeException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de conexion");
            alerta.setHeaderText("BankGest no pudo conectarse a SQL Server");
            alerta.setContentText(e.getMessage());
            alerta.setResizable(true);
            alerta.showAndWait();
            Platform.exit();
            return;
        }

        // 2. El AppContext es el contenedor de inyeccion de dependencias de toda la app
        AppContext contexto = new AppContext();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ucv/bankgest/login-view.fxml"));
        loader.setControllerFactory(contexto);

        Scene escena = new Scene(loader.load());

        stage.setTitle("BankGest - Sistema de Gestion Bancaria");
        stage.setScene(escena);
        stage.setMinWidth(780);
        stage.setMinHeight(520);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
