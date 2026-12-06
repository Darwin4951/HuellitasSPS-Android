package com.example.mascotasandroid.model;

public class MascotaRequest {
    private String nombre;
    private int especieId;
    private String raza;
    private int edadMeses;
    private String sexo;
    private String tamano;
    private boolean vacunada;
    private boolean esterilizada;
    private String historia;

    public MascotaRequest() {
    }

    public MascotaRequest(String nombre, int especieId, String raza, int edadMeses,
                          String sexo, String tamano, boolean vacunada,
                          boolean esterilizada, String historia) {
        this.nombre = nombre;
        this.especieId = especieId;
        this.raza = raza;
        this.edadMeses = edadMeses;
        this.sexo = sexo;
        this.tamano = tamano;
        this.vacunada = vacunada;
        this.esterilizada = esterilizada;
        this.historia = historia;
    }

    public static MascotaRequest desde(MascotaResponse m) {
        return new MascotaRequest(
                m.getNombre(),
                m.getEspecieId(),
                m.getRaza(),
                m.getEdadMeses(),
                m.getSexo(),
                m.getTamano(),
                m.isVacunada(),
                m.isEsterilizada(),
                m.getHistoria()
        );
    }

    public String getNombre() { return nombre; }
    public int getEspecieId() { return especieId; }
    public String getRaza() { return raza; }
    public int getEdadMeses() { return edadMeses; }
    public String getSexo() { return sexo; }
    public String getTamano() { return tamano; }
    public boolean isVacunada() { return vacunada; }
    public boolean isEsterilizada() { return esterilizada; }
    public String getHistoria() { return historia; }
}
