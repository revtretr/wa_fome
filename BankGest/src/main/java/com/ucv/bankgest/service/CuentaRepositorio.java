package com.ucv.bankgest.service;

import com.ucv.bankgest.config.DataBaseConfig;
import com.ucv.bankgest.model.Cliente;
import com.ucv.bankgest.model.Cuenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// PATRON SINGLETON - cuentas bancarias persistidas en SQL Server
public class CuentaRepositorio {

    private static CuentaRepositorio instancia;
    private ArrayList<Cuenta> cuentas = new ArrayList<>();
    private int contador = 1;

    private CuentaRepositorio() {
        cargarDesdeBD();
    }

    public static CuentaRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new CuentaRepositorio();
        }
        return instancia;
    }

    private void cargarDesdeBD() {
        String sql = "SELECT numero, dniTitular, tipo, saldo, activa FROM Cuenta ORDER BY numero";
        try (Statement st = DataBaseConfig.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                // el titular se busca en el repositorio de clientes para que
                // toda la app comparta el MISMO objeto Cliente
                Cliente titular = ClienteRepositorio.getInstancia().buscarPorDni(rs.getString("dniTitular"));
                Cuenta c = new Cuenta(
                        rs.getString("numero"),
                        titular,
                        Cuenta.TipoCuenta.valueOf(rs.getString("tipo")),
                        rs.getDouble("saldo"));
                c.setActiva(rs.getBoolean("activa"));
                cuentas.add(c);
            }

            // el contador continua despues del NUMERO MAS ALTO guardado
            // (asi no choca con la llave primaria si se borraron filas en SSMS)
            for (Cuenta c : cuentas) {
                int n = Integer.parseInt(c.getNumero().substring(4)); // quita el "191-"
                if (n >= contador) contador = n + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Cuenta> getCuentas() {
        return cuentas;
    }

    // devuelve true si la BD acepto el insert (si devuelve false,
    // el controlador muestra un mensaje de error en vez de un falso exito)
    public boolean agregar(Cuenta c) {
        String sql = "INSERT INTO Cuenta (numero, dniTitular, tipo, saldo, activa) VALUES (?, ?, ?, ?, ?)";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setString(2, c.getTitular().getDni());
            ps.setString(3, c.getTipo().name());
            ps.setDouble(4, c.getSaldo());
            ps.setBoolean(5, c.isActiva());
            ps.executeUpdate();
            cuentas.add(c);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // guarda en la BD el saldo actual del objeto (se llama despues de cada operacion)
    public void actualizarSaldo(Cuenta c) {
        String sql = "UPDATE Cuenta SET saldo = ? WHERE numero = ?";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, c.getSaldo());
            ps.setString(2, c.getNumero());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Cuenta buscarPorNumero(String numero) {
        for (Cuenta c : cuentas) {
            if (c.getNumero().equals(numero)) return c;
        }
        return null;
    }

    // genera numeros de cuenta tipo 191-0001, 191-0002...
    public String siguienteNumero() {
        return String.format("191-%04d", contador++);
    }
}
