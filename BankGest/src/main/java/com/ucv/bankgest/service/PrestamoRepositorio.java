package com.ucv.bankgest.service;

import com.ucv.bankgest.config.DataBaseConfig;
import com.ucv.bankgest.model.Cliente;
import com.ucv.bankgest.model.Prestamo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// PATRON SINGLETON - prestamos persistidos en SQL Server
public class PrestamoRepositorio {

    private static PrestamoRepositorio instancia;
    private ArrayList<Prestamo> prestamos = new ArrayList<>();
    private int contador = 1;

    private PrestamoRepositorio() {
        cargarDesdeBD();
    }

    public static PrestamoRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new PrestamoRepositorio();
        }
        return instancia;
    }

    private void cargarDesdeBD() {
        String sql = "SELECT id, dniCliente, montoSolicitado, teaAnual, cuotas, fechaOtorgado, estado " +
                     "FROM Prestamo ORDER BY fechaOtorgado, id";
        try (Statement st = DataBaseConfig.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Cliente cliente = ClienteRepositorio.getInstancia().buscarPorDni(rs.getString("dniCliente"));
                Prestamo p = new Prestamo(
                        rs.getString("id"),
                        cliente,
                        rs.getDouble("montoSolicitado"),
                        rs.getDouble("teaAnual"),
                        rs.getInt("cuotas"),
                        rs.getDate("fechaOtorgado").toLocalDate());
                p.setEstado(Prestamo.EstadoPrestamo.valueOf(rs.getString("estado")));
                prestamos.add(p);
            }

            // continuar despues del ID mas alto (evita choques de llave primaria)
            for (Prestamo p : prestamos) {
                int n = Integer.parseInt(p.getId().substring(1)); // quita la "P"
                if (n >= contador) contador = n + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Prestamo> getPrestamos() {
        return prestamos;
    }

    // devuelve true si la BD acepto el insert (si devuelve false,
    // el controlador muestra un mensaje de error en vez de un falso exito)
    public boolean agregar(Prestamo p) {
        String sql = "INSERT INTO Prestamo (id, dniCliente, montoSolicitado, teaAnual, cuotas, fechaOtorgado, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getCliente().getDni());
            ps.setDouble(3, p.getMontoSolicitado());
            ps.setDouble(4, p.getTeaAnual());
            ps.setInt(5, p.getCuotas());
            ps.setDate(6, Date.valueOf(p.getFechaOtorgado()));
            ps.setString(7, p.getEstado().name());
            ps.executeUpdate();
            prestamos.add(p);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // guarda en la BD el estado actual del prestamo (VIGENTE o PAGADO)
    public void actualizarEstado(Prestamo p) {
        String sql = "UPDATE Prestamo SET estado = ? WHERE id = ?";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getEstado().name());
            ps.setString(2, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String siguienteId() {
        return "P0" + (contador++);
    }
}
