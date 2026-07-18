package com.ucv.bankgest.controller;

import com.ucv.bankgest.model.Cuenta;
import com.ucv.bankgest.model.Transaccion;
import com.ucv.bankgest.service.CalculadoraBancaria;
import com.ucv.bankgest.service.CuentaRepositorio;
import com.ucv.bankgest.service.TransaccionRepositorio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

// aqui la comision y el ITF son AUTOMATICOS: el cajero solo elige la cuenta,
// el tipo de operacion y el monto; el sistema calcula la comision (segun el
// tipo de cuenta) y el ITF (0.005% del monto, segun la ley peruana)
public class TransaccionController {

    @FXML private ComboBox<String> cmbCuenta;
    @FXML private ComboBox<Transaccion.TipoOperacion> cmbTipo;
    @FXML private TextField txtMonto;
    @FXML private TextField txtDescripcion;
    @FXML private Label lblComision;
    @FXML private Label lblItf;
    @FXML private Label lblTotalDescontar;
    @FXML private ListView<String> listaTransacciones;
    @FXML private Label lblMensaje;

    // INYECCION DE DEPENDENCIAS
    private final TransaccionRepositorio transaccionRepo;
    private final CuentaRepositorio cuentaRepo;
    private final CalculadoraBancaria calculadora;

    public TransaccionController(TransaccionRepositorio transaccionRepo,
                                 CuentaRepositorio cuentaRepo,
                                 CalculadoraBancaria calculadora) {
        this.transaccionRepo = transaccionRepo;
        this.cuentaRepo = cuentaRepo;
        this.calculadora = calculadora;
    }

    @FXML
    public void initialize() {
        ObservableList<String> numeros = FXCollections.observableArrayList();
        for (Cuenta c : cuentaRepo.getCuentas()) numeros.add(c.getNumero());
        cmbCuenta.setItems(numeros);
        if (!numeros.isEmpty()) cmbCuenta.setValue(numeros.get(0));

        cmbTipo.setItems(FXCollections.observableArrayList(Transaccion.TipoOperacion.values()));
        cmbTipo.setValue(Transaccion.TipoOperacion.DEPOSITO);

        cmbCuenta.valueProperty().addListener((obs, viejo, nuevo) -> actualizarEstimado());
        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> actualizarEstimado());
        txtMonto.textProperty().addListener((obs, viejo, nuevo) -> actualizarEstimado());

        actualizarLista();
        actualizarEstimado();
    }

    private void actualizarEstimado() {
        Cuenta cuenta = cuentaRepo.buscarPorNumero(cmbCuenta.getValue());
        if (cuenta == null) {
            lblComision.setText("S/ 0.00");
            lblItf.setText("S/ 0.00");
            lblTotalDescontar.setText("S/ 0.00");
            return;
        }

        double comision = calculadora.calcularComision(cmbTipo.getValue(), cuenta);
        lblComision.setText(String.format("S/ %.2f", comision));

        try {
            double monto = Double.parseDouble(txtMonto.getText());
            Transaccion simulada = new Transaccion("", cuenta, cmbTipo.getValue(), monto, LocalDate.now(), "");
            lblItf.setText(String.format("S/ %.4f", simulada.calcularItf()));
            lblTotalDescontar.setText(String.format("S/ %.2f",
                    calculadora.calcularCostoTotal(cmbTipo.getValue(), cuenta, monto)));
        } catch (NumberFormatException e) {
            lblItf.setText("S/ 0.00");
            lblTotalDescontar.setText("S/ 0.00");
        }
    }

    @FXML
    private void onRegistrar() {
        Cuenta cuenta = cuentaRepo.buscarPorNumero(cmbCuenta.getValue());
        if (cuenta == null) {
            lblMensaje.setText("Selecciona una cuenta.");
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(txtMonto.getText());
        } catch (NumberFormatException e) {
            lblMensaje.setText("El monto debe ser un numero.");
            return;
        }
        if (monto <= 0) {
            lblMensaje.setText("El monto debe ser mayor a cero.");
            return;
        }

        Transaccion.TipoOperacion tipo = cmbTipo.getValue();

        // logica segun el tipo de operacion
        if (tipo == Transaccion.TipoOperacion.DEPOSITO) {
            cuenta.depositar(monto);
        } else {
            // retiros y transferencias descuentan monto + comision + ITF
            if (!calculadora.saldoSuficiente(tipo, cuenta, monto)) {
                lblMensaje.setText("Saldo insuficiente (recuerda la comision y el ITF).");
                return;
            }
            cuenta.retirar(calculadora.calcularCostoTotal(tipo, cuenta, monto));
        }
        cuentaRepo.actualizarSaldo(cuenta); // guarda el nuevo saldo en SQL Server

        Transaccion nueva = new Transaccion(transaccionRepo.siguienteId(), cuenta, tipo,
                monto, LocalDate.now(), txtDescripcion.getText());
        if (!transaccionRepo.agregar(nueva)) {
            lblMensaje.setText("Error: la operacion no se pudo guardar en la base de datos.");
            return;
        }

        actualizarLista();
        limpiarCampos();
        lblMensaje.setText("Operacion registrada. Nuevo saldo: S/ " + String.format("%.2f", cuenta.getSaldo()));
    }

    private void actualizarLista() {
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Transaccion t : transaccionRepo.getTransacciones()) items.add(t.toString());
        listaTransacciones.setItems(items);
    }

    private void limpiarCampos() {
        txtMonto.clear();
        txtDescripcion.clear();
        actualizarEstimado();
    }
}
