package com.ucv.bankgest.service;

import com.ucv.bankgest.config.DataBaseConfig;
import com.ucv.bankgest.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// PATRON SINGLETON - clientes del banco, ahora persistidos en SQL Server.
// Al arrancar carga todo de la BD a la lista en memoria; al agregar,
// inserta en la BD y tambien en la lista (asi las pantallas siguen
// trabajando con la lista, igual que antes).
public class ClienteRepositorio {

    private static ClienteRepositorio instancia;
    private ArrayList<Cliente> clientes = new ArrayList<>();

    private ClienteRepositorio() {
        cargarDesdeBD();
    }

    public static ClienteRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new ClienteRepositorio();
        }
        return instancia;
    }

    private void cargarDesdeBD() {
        String sql = "SELECT dni, nombre, telefono FROM Cliente";
        try (Statement st = DataBaseConfig.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("dni"),
                        rs.getString("nombre"),
                        rs.getString("telefono")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    // devuelve true si la BD acepto el insert (si devuelve false,
    // el controlador muestra un mensaje de error en vez de un falso exito)
    public boolean agregar(Cliente c) {
        String sql = "INSERT INTO Cliente (dni, nombre, telefono) VALUES (?, ?, ?)";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getDni());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.executeUpdate();
            clientes.add(c); // solo se agrega a la lista si la BD acepto el insert
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Cliente buscarPorDni(String dni) {
        for (Cliente c : clientes) {
            if (c.getDni().equals(dni)) return c;
        }
        return null;
    }

    public Cliente buscarPorNombre(String nombre) {
        for (Cliente c : clientes) {
            if (c.getNombre().equalsIgnoreCase(nombre)) return c;
        }
        return null;
    }
}
