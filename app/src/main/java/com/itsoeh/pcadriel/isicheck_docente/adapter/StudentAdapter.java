package com.itsoeh.pcadriel.isicheck_docente.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.Filter;
import android.widget.Filterable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.itsoeh.pcadriel.isicheck_docente.R;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MEstudiante;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> implements Filterable {

    private final List<MEstudiante> originalList = new ArrayList<>();
    private final List<MEstudiante> filteredList = new ArrayList<>();
    private final OnAttendanceClickListener listener;

    public interface OnAttendanceClickListener {
        void onAttendanceClick(MEstudiante estudiante, String tipoAsistencia);
    }

    public StudentAdapter(OnAttendanceClickListener listener) {
        this.listener = listener;
    }

    public List<MEstudiante> getEstudiantes() {
        return filteredList;
    }

    // NUEVO: Método para obtener solo estudiantes con asistencia seleccionada
    public List<MEstudiante> getEstudiantesConAsistencia() {
        List<MEstudiante> resultado = new ArrayList<>();
        for (MEstudiante e : filteredList) {
            if (e.getAsistenciaSeleccionada() != null && !e.getAsistenciaSeleccionada().isEmpty()) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public void setStudents(List<MEstudiante> students) {
        originalList.clear();
        if (students != null) {
            originalList.addAll(students);
            // Inicializar asistenciaSeleccionada si no existe
            for (MEstudiante e : originalList) {
                if (e.getAsistenciaSeleccionada() == null) {
                    e.setAsistenciaSeleccionada(""); // Valor vacío inicial
                }
            }
        }
        filteredList.clear();
        filteredList.addAll(originalList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        MEstudiante e = filteredList.get(position);

        String nombre = "";
        try {
            nombre = e.getFullName();
        } catch (Exception ex) {
            StringBuilder sb = new StringBuilder();
            if (e.getNombre() != null) sb.append(e.getNombre());
            if (e.getApp() != null && !e.getApp().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(e.getApp());
            }
            if (e.getApm() != null && !e.getApm().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(e.getApm());
            }
            nombre = sb.toString().trim();
        }
        if (nombre == null || nombre.isEmpty()) nombre = "Sin nombre";

        String sub = "ING. SISTEMAS COMPUTACIONALES";

        holder.name.setText(nombre);
        holder.sub.setText(sub);
        holder.icon.setImageResource(R.drawable.ic_usuario);

        // RESETEAR primero todos los botones
        resetButtonColors(holder);

        // Si el estudiante ya tiene una asistencia seleccionada, mostrarla
        if (e.getAsistenciaSeleccionada() != null && !e.getAsistenciaSeleccionada().isEmpty()) {
            updateButtonColors(holder, e.getAsistenciaSeleccionada());
        }

        // Configurar listeners - AHORA GUARDA LA SELECCIÓN
        holder.btnAsistencia.setOnClickListener(v -> {
            // GUARDAR la selección en el objeto estudiante
            e.setAsistenciaSeleccionada("ASISTENCIA");
            updateButtonColors(holder, "ASISTENCIA");
            if (listener != null) {
                listener.onAttendanceClick(e, "ASISTENCIA");
            }
        });

        holder.btnPermiso.setOnClickListener(v -> {
            // GUARDAR la selección en el objeto estudiante
            e.setAsistenciaSeleccionada("PERMISO");
            updateButtonColors(holder, "PERMISO");
            if (listener != null) {
                listener.onAttendanceClick(e, "PERMISO");
            }
        });

        holder.btnFalta.setOnClickListener(v -> {
            // GUARDAR la selección en el objeto estudiante
            e.setAsistenciaSeleccionada("FALTA");
            updateButtonColors(holder, "FALTA");
            if (listener != null) {
                listener.onAttendanceClick(e, "FALTA");
            }
        });

        holder.btnJustifico.setOnClickListener(v -> {
            // GUARDAR la selección en el objeto estudiante
            e.setAsistenciaSeleccionada("JUSTIFICADO");
            updateButtonColors(holder, "JUSTIFICADO");
            if (listener != null) {
                listener.onAttendanceClick(e, "JUSTIFICADO");
            }
        });
    }

    private void resetButtonColors(VH holder) {
        int colorOriginal = Color.parseColor("#0B4B4B");
        ColorStateList colorOriginalList = ColorStateList.valueOf(colorOriginal);

        holder.btnAsistencia.setStrokeColor(colorOriginalList);
        holder.btnPermiso.setStrokeColor(colorOriginalList);
        holder.btnFalta.setStrokeColor(colorOriginalList);
        holder.btnJustifico.setStrokeColor(colorOriginalList);
    }

    private void updateButtonColors(VH holder, String tipoSeleccionado) {
        // Primero resetear todos
        resetButtonColors(holder);

        // Luego aplicar color al seleccionado
        switch (tipoSeleccionado) {
            case "ASISTENCIA":
                holder.btnAsistencia.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                break;
            case "PERMISO":
                holder.btnPermiso.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#FF9800")));
                break;
            case "FALTA":
                holder.btnFalta.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#F44336")));
                break;
            case "JUSTIFICADO":
                holder.btnJustifico.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#2196F3")));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, sub;
        ImageView icon;
        MaterialButton btnAsistencia, btnPermiso, btnFalta, btnJustifico;

        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.student_name);
            sub = v.findViewById(R.id.student_sub);
            icon = v.findViewById(R.id.student_icon);

            btnAsistencia = v.findViewById(R.id.btn_asistencia);
            btnPermiso = v.findViewById(R.id.btn_Permiso);
            btnFalta = v.findViewById(R.id.btn_falta);
            btnJustifico = v.findViewById(R.id.btn_justifico);
        }
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<MEstudiante> filtered = new ArrayList<>();
                if (constraint == null || constraint.length() == 0) {
                    filtered.addAll(originalList);
                } else {
                    String q = constraint.toString().toLowerCase().trim();
                    for (MEstudiante e : originalList) {
                        boolean match = false;
                        try {
                            String nombre = e.getFullName() != null ? e.getFullName().toLowerCase() : "";
                            if (nombre.contains(q)) match = true;
                        } catch (Exception ex) {
                            // ignore
                        }
                        try {
                            if (!match) {
                                String m = String.valueOf(e.getMatricula());
                                if (m.toLowerCase().contains(q)) match = true;
                            }
                        } catch (Exception ignored) {}
                        if (match) filtered.add(e);
                    }
                }
                FilterResults results = new FilterResults();
                results.values = filtered;
                return results;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filteredList.clear();
                if (results.values != null) filteredList.addAll((List<MEstudiante>) results.values);
                notifyDataSetChanged();
            }
        };
    }
}