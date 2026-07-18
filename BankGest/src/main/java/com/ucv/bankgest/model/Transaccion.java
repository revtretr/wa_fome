package com.ucv.bankgest.model;

import java.time.LocalDate;

// registro de una operacion bancaria (deposito, retiro o transferencia)
public class Transaccion {

    public enum TipoOperacion {
        DEPOSITO,
        RETIRO,
        TRANSFERENCIA
    }

    // en Peru las operaciones bancarias pagan el ITF (Impuesto a las
    // Transacciones Financieras), que es el 0.005% del monto
    private static final double TASA_ITF = 0.00005;

    private String id;
    private Cuenta cuenta;
    private TipoOperacion tipo;
    private double monto;
    private LocalDate fecha;
    private String descripcion;

    public Transaccion(String id, Cuenta cuenta, TipoOperacion tipo, double monto,
                       LocalDate fecha, String descripcion) {
        this.id = id;
        this.cuenta = cuenta;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    // calcula el ITF que genera esta operacion
    public double calcularItf() {
        return monto * TASA_ITF;
    }

    public String getId()
    { return id; }

    public Cuenta getCuenta()
    { return cuenta; }

    public TipoOperacion getTipo()
    { return tipo; }

    public double getMonto()
    { return monto; }

    public LocalDate getFecha()
    { return fecha; }

    public String getDescripcion()
    { return descripcion; }

    @Override
    public String toString() {
        return "[" + id + "] " + tipo + " - S/ " + String.format("%.2f", monto)
                + " - Cta " + cuenta.getNumero() + " (" + fecha + ")";
    }
}
