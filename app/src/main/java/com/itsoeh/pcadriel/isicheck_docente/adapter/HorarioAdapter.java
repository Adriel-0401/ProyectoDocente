package com.itsoeh.pcadriel.isicheck_docente.adapter;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.itsoeh.pcadriel.isicheck_docente.Horario;
import com.itsoeh.pcadriel.isicheck_docente.R;

import java.util.ArrayList;
import java.util.List;

public class HorarioAdapter extends RecyclerView.Adapter<HorarioAdapter.HorarioViewHolder> {

    private List<Horario> listaHorarios;
    private OnItemClickListener itemClickListener;

    // Interfaz para manejar clics en los items
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    // Constructor
    public HorarioAdapter(List<Horario> listaHorarios) {
        this.listaHorarios = listaHorarios != null ? listaHorarios : new ArrayList<>();
    }

    // Método para establecer el listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public HorarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar el layout del item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_horario_clase, parent, false);
        return new HorarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HorarioViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Horario horario = listaHorarios.get(position);

        // Configurar los textos
        holder.tvDia.setText(horario.getDia());
        holder.tvHoraInicioFin.setText(horario.getInicio() + " - " + horario.getFin());
        holder.tvAula.setText("Aula: " + horario.getAula());

        // Configurar color según el día
        holder.setColorPorDia(horario.getDia());

        // Configurar clic largo para eliminar
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(position);
                    return true; // Indica que el evento fue manejado
                }
                return false;
            }
        });

        // Configurar clic corto para mostrar mensaje
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(v.getContext(),
                        "Mantén presionado para eliminar este horario",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaHorarios != null ? listaHorarios.size() : 0;
    }

    // Método para actualizar la lista de horarios
    public void actualizarDatos(List<Horario> nuevosHorarios) {
        this.listaHorarios = nuevosHorarios != null ? nuevosHorarios : new ArrayList<>();
        notifyDataSetChanged(); // Notificar al RecyclerView que los datos cambiaron
    }

    // Método para obtener un horario por posición
    public Horario getHorarioEnPosicion(int position) {
        if (position >= 0 && position < listaHorarios.size()) {
            return listaHorarios.get(position);
        }
        return null;
    }

    // ViewHolder
    public static class HorarioViewHolder extends RecyclerView.ViewHolder {
        TextView tvDia, tvHoraInicioFin, tvAula;
        CardView cardView;

        public HorarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDia = itemView.findViewById(R.id.tv_dia);
            tvHoraInicioFin = itemView.findViewById(R.id.tv_hora_inicio_fin);
            tvAula = itemView.findViewById(R.id.tv_aula);
            cardView = (CardView) itemView;
        }

        // Método para cambiar colores según el día
        public void setColorPorDia(String dia) {
            int colorCard = Color.parseColor("#FFFFFF"); // Fondo blanco por defecto
            int colorTexto = Color.parseColor("#000000"); // Texto negro por defecto

            if (dia != null) {
                switch (dia.toLowerCase()) {
                    case "lunes":
                        colorCard = Color.parseColor("#E3F2FD"); // Azul claro
                        break;
                    case "martes":
                        colorCard = Color.parseColor("#E8F5E9"); // Verde claro
                        break;
                    case "miércoles":
                        colorCard = Color.parseColor("#FFF3E0"); // Naranja claro
                        break;
                    case "jueves":
                        colorCard = Color.parseColor("#F3E5F5"); // Púrpura claro
                        break;
                    case "viernes":
                        colorCard = Color.parseColor("#FFEBEE"); // Rojo claro
                        break;
                    case "sábado":
                        colorCard = Color.parseColor("#E0F2F1"); // Turquesa claro
                        break;
                    case "domingo":
                        colorCard = Color.parseColor("#F5F5F5"); // Gris claro
                        break;
                }
            }

            cardView.setCardBackgroundColor(colorCard);
            tvDia.setTextColor(colorTexto);
            tvAula.setTextColor(colorTexto);
        }
    }
}