package com.ucv.bankgest.service;

import com.ucv.bankgest.config.DataBaseConfig;
import com.ucv.bankgest.model.Rol;
import com.ucv.bankgest.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// PATRON SINGLETON - valida las credenciales contra la tabla Usuario
// de SQL Server y guarda quien inicio sesion
public class SesionService {

    private static SesionService instancia;
    private Usuario usuarioActual;

    private SesionService() {
    }

    public static SesionService getInstancia() {
        if (instancia == null) {
            instancia = new SesionService();
        }
        return instancia;
    }

    // devuelve true si las credenciales existen en la BD y guarda la sesion
    public boolean iniciarSesion(String user, String pass) {
        String sql = "SELECT username, password, nombreCompleto, rol FROM Usuario WHERE username = ? AND password = ?";
        Connection con = DataBaseConfig.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuarioActual = new Usuario(
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("nombreCompleto"),
                            Rol.valueOf(rs.getString("rol")));
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
}
