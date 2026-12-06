package com.example.mascotasandroid.model;

public class MascotaResponse {
    private int id;
    private String nombre;
    private int especieId;
    private String especieNombre;
    private String raza;
    private int edadMeses;
    private String sexo;
    private String tamano;
    private boolean vacunada;
    private boolean esterilizada;
    private String historia;
    private String estado;
    private String fotoUrl;
    private String videoUrl;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEspecieId() { return especieId; }
    public void setEspecieId(int especieId) { this.especieId = especieId; }

    public String getEspecieNombre() { return especieNombre; }
    public void setEspecieNombre(String especieNombre) { this.especieNombre = especieNombre; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public int getEdadMeses() { return edadMeses; }
    public void setEdadMeses(int edadMeses) { this.edadMeses = edadMeses; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getTamano() { return tamano; }
    public void setTamano(String tamano) { this.tamano = tamano; }

    public boolean isVacunada() { return vacunada; }
    public void setVacunada(boolean vacunada) { this.vacunada = vacunada; }

    public boolean isEsterilizada() { return esterilizada; }
    public void setEsterilizada(boolean esterilizada) { this.esterilizada = esterilizada; }

    public String getHistoria() { return historia; }
    public void setHistoria(String historia) { this.historia = historia; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
}
