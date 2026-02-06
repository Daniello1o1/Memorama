package com.upiiz.proyecto_final_dja.entities;

public class Partida {

    private String uid;

    private String uid_usuario1;

    private String uid_usuario2;

    private String fecha;

    private String estado;

    private int puntos1;
    private  int puntos2;

    public String ganador;

    public String turno;

    public Partida() {
    }

    public Partida(String uid_usuario1, String uid_usuario2, String fecha, String turno) {
        this.uid_usuario1 = uid_usuario1;
        this.uid_usuario2 = uid_usuario2;
        this.fecha = fecha;
        this.estado = "En curso";
        this.puntos1 = 0;
        this.puntos2 = 0;
        this.turno = turno;
    }

    public int getPuntos1() {
        return puntos1;
    }

    public void setPuntos1(int puntos1) {
        this.puntos1 = puntos1;
    }

    public int getPuntos2() {
        return puntos2;
    }

    public void setPuntos2(int puntos2) {
        this.puntos2 = puntos2;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUid_usuario1() {
        return uid_usuario1;
    }

    public void setUid_usuario1(String uid_usuario1) {
        this.uid_usuario1 = uid_usuario1;
    }

    public String getUid_usuario2() {
        return uid_usuario2;
    }

    public void setUid_usuario2(String uid_usuario2) {
        this.uid_usuario2 = uid_usuario2;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getGanador() {
        return ganador;
    }

    public void setGanador(String ganador) {
        this.ganador = ganador;
    }
}
