// En tu archivo API.java
package com.itsoeh.pcadriel.isicheck_docente.conexion;

public interface API {
    public String URL="http://178.6.6.10/integrador/";
    public String VERIFICA=URL+"apiD.php?api=validar";
    public String DOC_GUARDAR=URL+"apiD.php?api=autoregistro";
    public String DOC_BUSCAR_POR_CORREO=URL+"apiD.php?api=consultarPorCorreo";
    public String DOC_ACTUALIZAR=URL+"apiD.php?api=modificarPerfil";
    public String DOC_LISTAR_GRUPOS=URL+"apiD.php?api=listarGrupos";
    public String DOC_GUARDAR_GRUPO=URL+"apiD.php?api=guardarGrupo";
    public String LISTAR_ESTUDIANTES = URL+"apiD.php?api=listarEstudiantes";
    public String PASAR_LISTA = URL+"apiD.php?api=pasarLista";
    public String GRAFICAR_POR_GRUPO ="apiD.php?api=graficarGrupo";
    public String SOLICITUDES_PENDIENTES = URL+"apiD.php?api=solicitudesPendientes";
    public String PROCESAR_SOLICITUD = URL+"apiD.php?api=procesarSolicitud";

    // OPCIONAL: Si ya tienes esta línea, mantenla pero asegúrate que apunte al nuevo endpoint
    // public String TODAS_SOLICITUDES = URL+"apiD.php?api=todasSolicitudes";
}