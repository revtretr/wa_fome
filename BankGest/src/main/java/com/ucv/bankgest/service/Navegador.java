package com.ucv.bankgest.service;

import com.ucv.bankgest.config.AppContext;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// utilitario para cambiar de pantalla completa (login <-> shell)
public class Navegador {

    public static void irA(Stage stage, String rutaFxml, String titulo, AppContext contexto) throws Exception {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(rutaFxml));
        loader.setControllerFactory(contexto);
        Scene escena = new Scene(loader.load());
        stage.setTitle(titulo);
        stage.setScene(escena);
    }
}
