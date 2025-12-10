package com.itsoeh.pcadriel.isicheck_docente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class HorarioViewModel extends ViewModel {

    // LiveData que contendrá la lista de horarios
    private final MutableLiveData<List<Horario>> horarios =
            new MutableLiveData<>(new ArrayList<>());

    /**
     * Obtiene la lista observable de horarios
     * @return LiveData con la lista de horarios
     */
    public LiveData<List<Horario>> getHorarios() {
        return horarios;
    }

    /**
     * Agrega un nuevo horario a la lista
     * @param horario El horario a agregar
     */
    public void agregarHorario(Horario horario) {
        List<Horario> listaActual = horarios.getValue();
        if (listaActual != null) {
            // Agregar el nuevo horario
            listaActual.add(horario);
            // Actualizar el LiveData con una nueva lista (para notificar a los observadores)
            horarios.setValue(new ArrayList<>(listaActual));
        }
    }

    /**
     * Elimina un horario de la lista por posición
     * @param position La posición del horario a eliminar
     */
    public void eliminarHorario(int position) {
        List<Horario> listaActual = horarios.getValue();
        if (listaActual != null && position >= 0 && position < listaActual.size()) {
            listaActual.remove(position);
            horarios.setValue(new ArrayList<>(listaActual));
        }
    }

    /**
     * Limpia todos los horarios de la lista
     */
    public void limpiarHorarios() {
        horarios.setValue(new ArrayList<>());
    }

    /**
     * Obtiene la cantidad actual de horarios
     * @return Número de horarios en la lista
     */
    public int getCantidadHorarios() {
        return horarios.getValue() != null ? horarios.getValue().size() : 0;
    }

    /**
     * Verifica si se puede agregar más horarios (máximo 5)
     * @return true si se puede agregar, false si ya hay 5
     */
    public boolean sePuedeAgregarHorario() {
        return getCantidadHorarios() < 5;
    }

    /**
     * Obtiene la lista de horarios como List (no LiveData)
     * @return Lista de horarios actual
     */
    public List<Horario> getListaHorarios() {
        return horarios.getValue() != null ? horarios.getValue() : new ArrayList<>();
    }

    /**
     * Actualiza toda la lista de horarios
     * @param nuevaLista La nueva lista de horarios
     */
    public void actualizarHorarios(List<Horario> nuevaLista) {
        horarios.setValue(new ArrayList<>(nuevaLista));
    }
}