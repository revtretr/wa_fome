package com.ucv.bankgest.controller;

import com.ucv.bankgest.model.Cliente;
import com.ucv.bankgest.service.ClienteRepositorio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

// controlador de la pantalla de clientes (solo ADMIN)
public class ClienteController {

    @FXML private TextField txtDni;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private ListView<String> listaClientes;
    @FXML private Label lblMensaje;

    // INYECCION DE DEPENDENCIAS: el repositorio llega armado desde el AppContext,
    // este controlador no lo crea por su cuenta
    private final ClienteRepositorio repositorio;

    public ClienteController(ClienteRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    public void initialize() {
        actualizarLista();
    }

    @FXML
    private void onRegistrar() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (dni.isEmpty() || nombre.isEmpty()) {
            lblMensaje.setText("El DNI y el nombre son obligatorios.");
            return;
        }
        if (dni.length() != 8 || !dni.matches("\\d+")) {
            lblMensaje.setText("El DNI debe tener 8 digitos.");
            return;
        }
        if (repositorio.buscarPorDni(dni) != null) {
            lblMensaje.setText("Ya existe un cliente con ese DNI.");
            return;
        }

        Cliente nuevo = new Cliente(dni, nombre, telefono);
        if (!repositorio.agregar(nuevo)) {
            lblMensaje.setText("Error: la base de datos rechazo el registro. Revisa la consola.");
            return;
        }
        actualizarLista();
        limpiarCampos();
        lblMensaje.setText("Cliente registrado correctamente.");
    }

    private void actualizarLista() {
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Cliente c : repositorio.getClientes()) {
            items.add(c.toString() + "  |  Tel: " + c.getTelefono());
        }
        listaClientes.setItems(items);
    }

    private void limpiarCampos() {
        txtDni.clear();
        txtNombre.clear();
        txtTelefono.clear();
    }
}
