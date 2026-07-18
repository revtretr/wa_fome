package com.ucv.bankgest.model;

// usuario que ingresa al sistema (trabajador del banco)
public class Usuario {

    private String username;
    private String password;
    private String nombreCompleto;
    private Rol rol;

    public Usuario(String username, String password, String nombreCompleto, Rol rol) {
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
    }

    public boolean validar(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }

    public String getUsername()
    { return username; }

    public String getNombreCompleto()
    { return nombreCompleto; }

    public Rol getRol()
    { return rol; }
}
