package com.upiiz.proyecto_final_dja.entities;


public class Usuario {

    private String uid;

    private String nombre;

    private String usuario;
    private String token;
    private int numPartidas;
    public Usuario() {
    }

    public Usuario(String uid, String nombre, String usuario, String token, int numPartidas) {
        this.uid = uid;
        this.nombre = nombre;
        this.usuario = usuario;
        this.token = token;
        this.numPartidas = numPartidas;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public int getNumPartidas() {
        return numPartidas;
    }

    public void setNumPartidas(int numPartidas) {
        this.numPartidas = numPartidas;
    }
}
