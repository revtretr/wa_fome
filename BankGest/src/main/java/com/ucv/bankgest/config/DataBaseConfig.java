package com.ucv.bankgest.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Configuracion de la conexion a SQL Server.
// IMPORTANTE: cambia USUARIO y PASSWORD por los de tu servidor.
//
// Si te sale "Login failed for user 'sa'", ejecuta esto en SSMS
// (conectado con autenticacion de Windows) y reinicia el servicio SQL Server:
//
//   ALTER LOGIN sa ENABLE;
//   ALTER LOGIN sa WITH PASSWORD = '123456';
//
// y verifica en: clic derecho al servidor -> Properties -> Security
// que este marcado "SQL Server and Windows Authentication mode".
public class DataBaseConfig {

    private static final String SERVIDOR = "localhost";
    private static final String PUERTO   = "1433";
    private static final String BD       = "BD_BankGest";
    private static final String USUARIO  = "sa";
    private static final String PASSWORD = "123456";

    private static final String URL =
            "jdbc:sqlserver://" + SERVIDOR + ":" + PUERTO
            + ";databaseName=" + BD
            + ";encrypt=true;trustServerCertificate=true";

    private static Connection conexion;

    private DataBaseConfig() {
    }

    // devuelve la conexion compartida; si no se puede conectar lanza una
    // excepcion con un mensaje claro (la app la captura y muestra una alerta)
    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
            return conexion;
        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo conectar a la base de datos '" + BD + "'.\n\n"
                    + "Detalle: " + e.getMessage() + "\n\n"
                    + "Revisa que:\n"
                    + "1. SQL Server este corriendo.\n"
                    + "2. Ejecutaste el script BD_BankGest.sql en SSMS.\n"
                    + "3. La autenticacion sea en modo mixto y el login '" + USUARIO + "' este habilitado.\n"
                    + "4. El usuario y password en DataBaseConfig.java sean los correctos.\n"
                    + "5. TCP/IP este habilitado en el puerto " + PUERTO + " (SQL Server Configuration Manager).",
                    e);
        }
    }

    // prueba rapida de conexion al arrancar la app
    public static void verificarConexion() {
        getConexion();
    }
}
