package com.ucv.bankgest.service;

import com.ucv.bankgest.model.Cuenta;
import com.ucv.bankgest.model.Transaccion;

// servicio con la logica de negocio del banco: comisiones, ITF y validaciones.
// Es el equivalente a la "Planilla" del sistema de RRHH: aqui viven los calculos,
// los controladores solo lo usan (se lo inyecta el AppContext)
public class CalculadoraBancaria {

    // comision fija por retiro en ventanilla (las cuentas corrientes no la pagan)
    private static final double COMISION_RETIRO_AHORROS = 1.50;

    // comision por transferencia a otra cuenta
    private static final double COMISION_TRANSFERENCIA = 3.00;

    public double calcularComision(Transaccion.TipoOperacion tipo, Cuenta cuenta) {
        if (tipo == Transaccion.TipoOperacion.RETIRO && cuenta.getTipo() == Cuenta.TipoCuenta.AHORROS) {
            return COMISION_RETIRO_AHORROS;
        }
        if (tipo == Transaccion.TipoOperacion.TRANSFERENCIA) {
            return COMISION_TRANSFERENCIA;
        }
        return 0.0; // los depositos no pagan comision
    }

    // costo total que descuenta la operacion: monto + comision + ITF
    public double calcularCostoTotal(Transaccion.TipoOperacion tipo, Cuenta cuenta, double monto) {
        double itf = monto * 0.00005; // 0.005% segun ley peruana
        return monto + calcularComision(tipo, cuenta) + itf;
    }

    // valida que la cuenta tenga saldo suficiente para cubrir la operacion completa
    public boolean saldoSuficiente(Transaccion.TipoOperacion tipo, Cuenta cuenta, double monto) {
        return cuenta.getSaldo() >= calcularCostoTotal(tipo, cuenta, monto);
    }
}
