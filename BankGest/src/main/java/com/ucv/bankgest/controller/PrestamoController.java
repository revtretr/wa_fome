package com.ucv.bankgest.controller;

import com.ucv.bankgest.model.Cliente;
import com.ucv.bankgest.model.Prestamo;
import com.ucv.bankgest.service.ClienteRepositorio;
import com.ucv.bankgest.service.PrestamoRepositorio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

// modulo de prestamos (solo ADMIN): la cuota mensual es AUTOMATICA,
// el gerente solo ingresa monto, TEA y numero de cuotas; el sistema
// convierte la TEA a tasa mensual y aplica la formula de cuota fija
public class PrestamoController {

    @FXML private ComboBox<String> cmbCliente;
    @FXML private TextField txtMonto;
    @FXML private TextField txtTea;
    @FXML private TextField txtCuotas;
    @FXML private Label lblCuotaMensual;
    @FXML private Label lblTotalPagar;
    @FXML private ListView<String> listaPrestamos;
    @FXML private Label lblMensaje;

    // INYECCION DE DEPENDENCIAS
    private final PrestamoRepositorio prestamoRepo;
    private final ClienteRepositorio clienteRepo;

    public PrestamoController(PrestamoRepositorio prestamoRepo, ClienteRepositorio clienteRepo) {
        this.prestamoRepo = prestamoRepo;
        this.clienteRepo = clienteRepo;
    }

    @FXML
    public void initialize() {
        ObservableList<String> nombres = FXCollections.observableArrayList();
        for (Cliente c : clienteRepo.getClientes()) nombres.add(c.getNombre());
        cmbCliente.setItems(nombres);
        if (!nombres.isEmpty()) cmbCliente.setValue(nombres.get(0));

        txtMonto.textProperty().addListener((obs, viejo, nuevo) -> actualizarSimulacion());
        txtTea.textProperty().addListener((obs, viejo, nuevo) -> actualizarSimulacion());
        txtCuotas.textProperty().addListener((obs, viejo, nuevo) -> actualizarSimulacion());

        actualizarLista();
        actualizarSimulacion();
    }

    private void actualizarSimulacion() {
        try {
            double monto = Double.parseDouble(txtMonto.getText());
            double tea = Double.parseDouble(txtTea.getText());
            int cuotas = Integer.parseInt(txtCuotas.getText());
            if (monto <= 0 || tea < 0 || cuotas <= 0) throw new NumberFormatException();

            Prestamo simulado = new Prestamo("", null, monto, tea, cuotas, LocalDate.now());
            lblCuotaMensual.setText(String.format("S/ %.2f", simulado.calcularCuotaMensual()));
            lblTotalPagar.setText(String.format("S/ %.2f", simulado.calcularTotalAPagar()));
        } catch (NumberFormatException e) {
            lblCuotaMensual.setText("S/ 0.00");
            lblTotalPagar.setText("S/ 0.00");
        }
    }

    @FXML
    private void onOtorgar() {
        String nombreCliente = cmbCliente.getValue();
        if (nombreCliente == null) {
            lblMensaje.setText("Selecciona un cliente.");
            return;
        }

        double monto, tea;
        int cuotas;
        try {
            monto = Double.parseDouble(txtMonto.getText());
            tea = Double.parseDouble(txtTea.getText());
            cuotas = Integer.parseInt(txtCuotas.getText());
        } catch (NumberFormatException e) {
            lblMensaje.setText("Monto, TEA y cuotas deben ser numeros.");
            return;
        }

        if (monto <= 0 || cuotas <= 0) {
            lblMensaje.setText("El monto y las cuotas deben ser mayores a cero.");
            return;
        }

        Cliente cliente = clienteRepo.buscarPorNombre(nombreCliente);
        Prestamo nuevo = new Prestamo(prestamoRepo.siguienteId(), cliente, monto, tea, cuotas, LocalDate.now());
        if (!prestamoRepo.agregar(nuevo)) {
            lblMensaje.setText("Error: el prestamo no se pudo guardar en la base de datos.");
            return;
        }

        actualizarLista();
        limpiarCampos();
        lblMensaje.setText("Prestamo otorgado. La cuota se calculo automaticamente con la TEA.");
    }

    @FXML
    private void onMarcarPagado() {
        int idx = listaPrestamos.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            lblMensaje.setText("Selecciona un prestamo de la lista.");
            return;
        }
        Prestamo p = prestamoRepo.getPrestamos().get(idx);
        p.setEstado(Prestamo.EstadoPrestamo.PAGADO);
        prestamoRepo.actualizarEstado(p); // guarda el cambio en SQL Server
        actualizarLista();
        lblMensaje.setText("Prestamo " + p.getId() + " marcado como pagado.");
    }

    private void actualizarLista() {
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Prestamo p : prestamoRepo.getPrestamos()) items.add(p.toString());
        listaPrestamos.setItems(items);
    }

    private void limpiarCampos() {
        txtMonto.clear();
        txtTea.clear();
        txtCuotas.clear();
        actualizarSimulacion();
    }
}
