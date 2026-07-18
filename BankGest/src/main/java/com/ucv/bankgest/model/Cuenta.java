package com.ucv.bankgest.model;

// cuenta bancaria de un cliente
public class Cuenta {

    public enum TipoCuenta {
        AHORROS,
        CORRIENTE
    }

    private String numero;
    private Cliente titular;
    private TipoCuenta tipo;
    private double saldo;
    private boolean activa;

    public Cuenta(String numero, Cliente titular, TipoCuenta tipo, double saldoInicial) {
        this.numero = numero;
        this.titular = titular;
        this.tipo = tipo;
        this.saldo = saldoInicial;
        this.activa = true;
    }

    public void depositar(double monto) {
        saldo += monto;
    }

    // devuelve true si se pudo retirar (no se permite dejar la cuenta en negativo)
    public boolean retirar(double monto) {
        if (monto > saldo) return false;
        saldo -= monto;
        return true;
    }

    public String getNumero()
    { return numero; }

    public Cliente getTitular()
    { return titular; }

    public TipoCuenta getTipo()
    { return tipo; }

    public double getSaldo()
    { return saldo; }

    public boolean isActiva()
    { return activa; }
    public void setActiva(boolean activa)
    { this.activa = activa; }

    @Override
    public String toString() {
        return numero + " - " + titular.getNombre() + " [" + tipo + "] S/ " + String.format("%.2f", saldo);
    }
}
