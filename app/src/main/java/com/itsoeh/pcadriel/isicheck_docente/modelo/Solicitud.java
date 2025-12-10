package com.itsoeh.pcadriel.isicheck_docente.modelo;

// Solicitud.java - Clase modelo
public class Solicitud {
    private String id_solicitud;
    private String id_estudiante;
    private String estudiante_nombre;
    private String estudiante_carrera;
    private String id_materia;
    private String materia_nombre;
    private String id_grupo;
    private String fecha_solicitud;
    private String estado;

    // Constructor vacío
    public Solicitud() {
    }

    // Constructor completo
    public Solicitud(String id_solicitud, String id_estudiante, String estudiante_nombre,
                     String estudiante_carrera, String id_materia, String materia_nombre,
                     String id_grupo, String fecha_solicitud, String estado) {
        this.id_solicitud = id_solicitud;
        this.id_estudiante = id_estudiante;
        this.estudiante_nombre = estudiante_nombre;
        this.estudiante_carrera = estudiante_carrera;
        this.id_materia = id_materia;
        this.materia_nombre = materia_nombre;
        this.id_grupo = id_grupo;
        this.fecha_solicitud = fecha_solicitud;
        this.estado = estado;
    }

    // Getters y Setters (nombres deben coincidir con JSON de tu API)
    public String getId_solicitud() { return id_solicitud; }
    public void setId_solicitud(String id_solicitud) { this.id_solicitud = id_solicitud; }

    public String getId_estudiante() { return id_estudiante; }
    public void setId_estudiante(String id_estudiante) { this.id_estudiante = id_estudiante; }

    public String getEstudiante_nombre() { return estudiante_nombre; }
    public void setEstudiante_nombre(String estudiante_nombre) { this.estudiante_nombre = estudiante_nombre; }

    public String getEstudiante_carrera() { return estudiante_carrera; }
    public void setEstudiante_carrera(String estudiante_carrera) { this.estudiante_carrera = estudiante_carrera; }

    public String getId_materia() { return id_materia; }
    public void setId_materia(String id_materia) { this.id_materia = id_materia; }

    public String getMateria_nombre() { return materia_nombre; }
    public void setMateria_nombre(String materia_nombre) { this.materia_nombre = materia_nombre; }

    public String getId_grupo() { return id_grupo; }
    public void setId_grupo(String id_grupo) { this.id_grupo = id_grupo; }

    public String getFecha_solicitud() { return fecha_solicitud; }
    public void setFecha_solicitud(String fecha_solicitud) { this.fecha_solicitud = fecha_solicitud; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}