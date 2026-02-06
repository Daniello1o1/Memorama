package com.upiiz.proyecto_final_dja.entities;

public class Carta {
    String id;
    private int id_par;
    private String idImagen;
    private boolean descubierta;
    private boolean volteada;
    public Carta() {
    }
    public Carta(int id_par, String idImagen) {
        this.id_par = id_par;
        this.idImagen = idImagen;
        this.descubierta = false;
        this.volteada = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getId_par() {
        return id_par;
    }

    public void setId_par(int id_par) {
        this.id_par = id_par;
    }

    public String getIdImagen() {
        return idImagen;
    }

    public void setIdImagen(String idImagen) {
        this.idImagen = idImagen;
    }

    public boolean isVolteada() {
        return volteada;
    }

    public void setVolteada(boolean volteada) {
        this.volteada = volteada;
    }



    public boolean isDescubierta() {
        return descubierta;
    }

    public void setDescubierta(boolean descubierta) {
        this.descubierta = descubierta;
    }
}