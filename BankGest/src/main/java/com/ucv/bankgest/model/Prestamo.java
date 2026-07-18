package com.ucv.bankgest.model;

import java.time.LocalDate;

// prestamo otorgado a un cliente del banco
public class Prestamo {

    public enum EstadoPrestamo {
        VIGENTE,
        PAGADO
    }

    private String id;
    private Cliente cliente;
    private double montoSolicitado;
    private double teaAnual;      // Tasa Efectiva Anual en porcentaje (ej: 18.5)
    private int cuotas;           // numero de cuotas mensuales
    private LocalDate fechaOtorgado;
    private EstadoPrestamo estado;

    public Prestamo(String id, Cliente cliente, double montoSolicitado,
                    double teaAnual, int cuotas, LocalDate fechaOtorgado) {
        this.id = id;
        this.cliente = cliente;
        this.montoSolicitado = montoSolicitado;
        this.teaAnual = teaAnual;
        this.cuotas = cuotas;
        this.fechaOtorgado = fechaOtorgado;
        this.estado = EstadoPrestamo.VIGENTE;
    }

    // convierte la TEA a tasa mensual: (1 + TEA)^(1/12) - 1
    public double getTasaMensual() {
        return Math.pow(1 + (teaAnual / 100.0), 1.0 / 12.0) - 1;
    }

    // cuota fija mensual con la formula francesa: M * i / (1 - (1+i)^-n)
    public double calcularCuotaMensual() {
        double i = getTasaMensual();
        if (i == 0) return montoSolicitado / cuotas;
        return montoSolicitado * i / (1 - Math.pow(1 + i, -cuotas));
    }

    // total que pagara el cliente al final del prestamo
    public double calcularTotalAPagar() {
        return calcularCuotaMensual() * cuotas;
    }

    public String getId()
    { return id; }

    public Cliente getCliente()
    { return cliente; }

    public double getMontoSolicitado()
    { return montoSolicitado; }

    public double getTeaAnual()
    { return teaAnual; }

    public int getCuotas()
    { return cuotas; }

    public LocalDate getFechaOtorgado()
    { return fechaOtorgado; }

    public EstadoPrestamo getEstado()
    { return estado; }
    public void setEstado(EstadoPrestamo estado)
    { this.estado = estado; }

    @Override
    public String toString() {
        return "[" + id + "] " + cliente.getNombre() + " - S/ " + String.format("%.2f", montoSolicitado)
                + " - " + cuotas + " cuotas de S/ " + String.format("%.2f", calcularCuotaMensual())
                + " (" + estado + ")";
    }
}
