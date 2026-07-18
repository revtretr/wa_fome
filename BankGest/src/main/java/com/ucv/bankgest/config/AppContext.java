package com.ucv.bankgest.config;

import com.ucv.bankgest.controller.*;
import com.ucv.bankgest.service.*;
import javafx.util.Callback;

// CONTEXTO DE LA APLICACION: es el contenedor de INYECCION DE DEPENDENCIAS.
// JavaFX le pide "dame el controlador de esta vista" y el contexto lo construye
// pasandole por constructor los repositorios y servicios que necesita.
// Asi todos los modulos comparten los MISMOS datos (mismas instancias).
public class AppContext implements Callback<Class<?>, Object> {

    // dependencias unicas que se comparten en toda la app
    private final ClienteRepositorio clienteRepo;
    private final CuentaRepositorio cuentaRepo;
    private final TransaccionRepositorio transaccionRepo;
    private final PrestamoRepositorio prestamoRepo;
    private final CalculadoraBancaria calculadora;

    public AppContext() {
        this.clienteRepo = ClienteRepositorio.getInstancia();
        this.cuentaRepo = CuentaRepositorio.getInstancia();
        this.transaccionRepo = TransaccionRepositorio.getInstancia();
        this.prestamoRepo = PrestamoRepositorio.getInstancia();
        this.calculadora = new CalculadoraBancaria();
    }

    @Override
    public Object call(Class<?> tipo) {
        // aqui se decide que dependencias recibe cada controlador
        if (tipo == LoginController.class) {
            return new LoginController(this);
        }
        if (tipo == ShellController.class) {
            return new ShellController(this);
        }
        if (tipo == ClienteController.class) {
            return new ClienteController(clienteRepo);
        }
        if (tipo == CuentaController.class) {
            return new CuentaController(cuentaRepo, clienteRepo);
        }
        if (tipo == TransaccionController.class) {
            return new TransaccionController(transaccionRepo, cuentaRepo, calculadora);
        }
        if (tipo == PrestamoController.class) {
            return new PrestamoController(prestamoRepo, clienteRepo);
        }

        // si llega un controlador no registrado, se intenta crear vacio
        try {
            return tipo.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el controlador: " + tipo.getName(), e);
        }
    }
}
