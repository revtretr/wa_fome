package com.ucv.bankgest.service;

import com.ucv.bankgest.config.DataBaseConfig;
import com.ucv.bankgest.model.Cuenta;
import com.ucv.bankgest.model.Transaccion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// PATRON SINGLETON - historial de operaciones persistido en SQL Server
public class TransaccionRepositorio {

    private static TransaccionRepositorio instancia;
    private ArrayList<Transaccion> transacciones = new ArrayList<>();
    private int contador = 1;

    private TransaccionRepositorio() {
        cargarDesdeBD();
    }

    public static TransaccionRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new TransaccionRepositorio();
        }
        return instancia;
    }

    private void cargarDesdeBD() {
        String sql = "SELECT id, numeroCuenta, tipo, monto, fecha, descripcion FROM Transaccion ORDER BY fecha, id";
        try (Statement st = DataBaseConfig.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Cuenta cuenta = CuentaRepositorio.getInstancia().buscarPorNumero(rs.getString("numeroCuenta"));
                transacciones.add(new Transaccion(
                        rs.getString("id"),
                        cuenta,
                        Transaccion.TipoOperacion.valueOf(rs.getString("tipo")),
                        rs.getDouble("monto"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getString("descripcion")));
            }

            // continuar despues del ID mas alto (evita choques de llave primaria)
            for (Transaccion t : transacciones) {
                int n = Integer.parseInt(t.getId().substring(1)); // quita la "T"
                if (n >= contador) contador = n + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Transaccion> getTransacciones() {
        return transacciones;
    }

    // devuelve true si la BD acepto el insert (si devuelve false,
    // el controlador muestra un mensaje de error en vez de un falso exito)
    public boolean agregar(Transaccion t) {
        String sql = "INSERT INTO Transaccion (id, numeroCuenta, tipo, monto, fecha, descripcion) VALUES (?, ?, ?, ?, ?, ?)";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getCuenta().getNumero());
            ps.setString(3, t.getTipo().name());
            ps.setDouble(4, t.getMonto());
            ps.setDate(5, Date.valueOf(t.getFecha()));
            ps.setString(6, t.getDescripcion());
            ps.executeUpdate();
            transacciones.add(t);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String siguienteId() {
        return "T0" + (contador++);
    }
}
