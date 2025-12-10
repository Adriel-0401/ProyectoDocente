package com.itsoeh.pcadriel.isicheck_docente;

public class Horario {
    private int id_horario;
    private String dia;
    private String inicio;
    private String fin;
    private String aula;
    private int id_gruppo;

    // Constructor para nuevo horario (sin ID)
    public Horario(String dia, String inicio, String fin, String aula) {
        this.dia = dia;
        this.inicio = inicio;
        this.fin = fin;
        this.aula = aula;
        this.id_gruppo = 0; // Se asignará después cuando se guarde el grupo
    }

    // Constructor completo
    public Horario(int id_horario, String dia, String inicio, String fin, String aula, int id_gruppo) {
        this.id_horario = id_horario;
        this.dia = dia;
        this.inicio = inicio;
        this.fin = fin;
        this.aula = aula;
        this.id_gruppo = id_gruppo;
    }

    // Getters
    public int getIdHorario() { return id_horario; }
    public String getDia() { return dia; }
    public String getInicio() { return inicio; }
    public String getFin() { return fin; }
    public String getAula() { return aula; }
    public int getIdGruppo() { return id_gruppo; }

    // Setters
    public void setIdHorario(int id_horario) { this.id_horario = id_horario; }
    public void setDia(String dia) { this.dia = dia; }
    public void setInicio(String inicio) { this.inicio = inicio; }
    public void setFin(String fin) { this.fin = fin; }
    public void setAula(String aula) { this.aula = aula; }
    public void setIdGruppo(int id_gruppo) { this.id_gruppo = id_gruppo; }

    // Métodos útiles
    public String getHorarioCompleto() {
        return inicio + " - " + fin;
    }

    public String getDiaAbreviado() {
        if (dia == null) return "";
        switch (dia.toLowerCase()) {
            case "lunes": return "Lun";
            case "martes": return "Mar";
            case "miércoles": return "Mié";
            case "jueves": return "Jue";
            case "viernes": return "Vie";
            case "sábado": return "Sáb";
            case "domingo": return "Dom";
            default: return dia.substring(0, Math.min(3, dia.length()));
        }
    }

    @Override
    public String toString() {
        return dia + " " + inicio + "-" + fin + " (" + aula + ")";
    }
}