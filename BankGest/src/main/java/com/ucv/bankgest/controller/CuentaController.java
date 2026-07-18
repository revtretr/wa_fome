package com.ucv.bankgest.controller;

import com.ucv.bankgest.model.Cliente;
import com.ucv.bankgest.model.Cuenta;
import com.ucv.bankgest.service.ClienteRepositorio;
import com.ucv.bankgest.service.CuentaRepositorio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

// controlador para apertura y consulta de cuentas bancarias
public class CuentaController {

    @FXML private ComboBox<String> cmbCliente;
    @FXML private ComboBox<Cuenta.TipoCuenta> cmbTipo;
    @FXML private TextField txtSaldoInicial;
    @FXML private ListView<String> listaCuentas;
    @FXML private Label lblDetalleTitular;
    @FXML private Label lblDetalleTipo;
    @FXML private Label lblDetalleSaldo;
    @FXML private Label lblMensaje;

    // INYECCION DE DEPENDENCIAS: mismos repositorios que usan los otros modulos,
    // por eso lo que se crea aqui tambien aparece alla y viceversa
    private final CuentaRepositorio cuentaRepo;
    private final ClienteRepositorio clienteRepo;

    public CuentaController(CuentaRepositorio cuentaRepo, ClienteRepositorio clienteRepo) {
        this.cuentaRepo = cuentaRepo;
        this.clienteRepo = clienteRepo;
    }

    @FXML
    public void initialize() {
        ObservableList<String> nombres = FXCollections.observableArrayList();
        for (Cliente c : clienteRepo.getClientes()) nombres.add(c.getNombre());
        cmbCliente.setItems(nombres);
        if (!nombres.isEmpty()) cmbCliente.setValue(nombres.get(0));

        cmbTipo.setItems(FXCollections.observableArrayList(Cuenta.TipoCuenta.values()));
        cmbTipo.setValue(Cuenta.TipoCuenta.AHORROS);

        listaCuentas.getSelectionModel().selectedIndexProperty().addListener(
                (obs, viejo, nuevo) -> mostrarDetalle(nuevo.intValue())
        );

        actualizarLista();
        limpiarDetalle();
    }

    @FXML
    private void onAbrirCuenta() {
        String nombreCliente = cmbCliente.getValue();
        if (nombreCliente == null) {
            lblMensaje.setText("Selecciona un cliente.");
            return;
        }

        double saldoInicial;
        try {
            saldoInicial = Double.parseDouble(txtSaldoInicial.getText());
        } catch (NumberFormatException e) {
            lblMensaje.setText("El saldo inicial debe ser un numero.");
            return;
        }
        if (saldoInicial < 0) {
            lblMensaje.setText("El saldo inicial no puede ser negativo.");
            return;
        }

        Cliente cliente = clienteRepo.buscarPorNombre(nombreCliente);
        Cuenta nueva = new Cuenta(cuentaRepo.siguienteNumero(), cliente, cmbTipo.getValue(), saldoInicial);
        if (!cuentaRepo.agregar(nueva)) {
            lblMensaje.setText("Error: la base de datos rechazo la apertura. Revisa la consola.");
            return;
        }
        actualizarLista();
        txtSaldoInicial.clear();
        lblMensaje.setText("Cuenta " + nueva.getNumero() + " abierta para " + nombreCliente + ".");
    }

    private void mostrarDetalle(int idx) {
        if (idx < 0 || idx >= cuentaRepo.getCuentas().size()) {
            limpiarDetalle();
            return;
        }
        Cuenta c = cuentaRepo.getCuentas().get(idx);
        lblDetalleTitular.setText(c.getTitular().toString());
        lblDetalleTipo.setText(c.getTipo().toString());
        lblDetalleSaldo.setText(String.format("S/ %.2f", c.getSaldo()));
    }

    private void actualizarLista() {
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Cuenta c : cuentaRepo.getCuentas()) items.add(c.toString());
        listaCuentas.setItems(items);
    }

    private void limpiarDetalle() {
        lblDetalleTitular.setText("-");
        lblDetalleTipo.setText("-");
        lblDetalleSaldo.setText("S/ 0.00");
    }
}
