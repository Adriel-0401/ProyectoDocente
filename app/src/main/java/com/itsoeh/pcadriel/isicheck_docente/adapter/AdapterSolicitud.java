package com.itsoeh.pcadriel.isicheck_docente.adapter;// AdapterSolicitud.java - Adaptador para RecyclerView
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.itsoeh.pcadriel.isicheck_docente.R;
import com.itsoeh.pcadriel.isicheck_docente.modelo.Solicitud;

import java.util.List;

public class AdapterSolicitud extends RecyclerView.Adapter<AdapterSolicitud.SolicitudViewHolder> {

    private List<Solicitud> solicitudesList;
    private OnSolicitudClickListener listener;

    // Interfaz para manejar clics
    public interface OnSolicitudClickListener {
        void onAceptarClick(Solicitud solicitud);
        void onEliminarClick(Solicitud solicitud);
        void onItemClick(Solicitud solicitud);
    }

    // Constructor
    public AdapterSolicitud(List<Solicitud> solicitudesList, OnSolicitudClickListener listener) {
        this.solicitudesList = solicitudesList;
        this.listener = listener;
    }

    // ViewHolder
    public static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        TextView studentName, studentSub;
        Button btnAccept, btnDelete;
        CardView cardView;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);
            studentName = itemView.findViewById(R.id.student_name);
            studentSub = itemView.findViewById(R.id.student_sub);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            cardView = itemView.findViewById(R.id.card_student);
        }
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_studentnotify, parent, false);
        return new SolicitudViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        Solicitud solicitud = solicitudesList.get(position);

        // Configurar datos
        holder.studentName.setText(solicitud.getEstudiante_nombre());
        holder.studentSub.setText(solicitud.getEstudiante_carrera());

        // Botón Aceptar
        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAceptarClick(solicitud);
            }
        });

        // Botón Eliminar
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(solicitud);
            }
        });

        // Clic en toda la card
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(solicitud);
            }
        });
    }

    @Override
    public int getItemCount() {
        return solicitudesList != null ? solicitudesList.size() : 0;
    }

    // Método para actualizar la lista
    public void actualizarLista(List<Solicitud> nuevaLista) {
        this.solicitudesList.clear();
        this.solicitudesList.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    // Método para eliminar una solicitud específica
    public void eliminarSolicitud(int position) {
        if (position >= 0 && position < solicitudesList.size()) {
            solicitudesList.remove(position);
            notifyItemRemoved(position);
        }
    }
}