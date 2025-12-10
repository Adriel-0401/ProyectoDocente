package com.itsoeh.pcadriel.isicheck_docente.adapter;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.itsoeh.pcadriel.isicheck_docente.R;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MGrupo;
import java.util.ArrayList;

public class AdapterGrupo extends RecyclerView.Adapter<AdapterGrupo.ViewHolderGrupo> {

    private final ArrayList<MGrupo> lista;

    public AdapterGrupo(ArrayList<MGrupo> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public AdapterGrupo.ViewHolderGrupo onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grupo, parent, false);
        return new ViewHolderGrupo(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterGrupo.ViewHolderGrupo holder, int position) {
        MGrupo grupo = lista.get(position);

        // Configurar textos
        if (holder.txtasignatura != null) holder.txtasignatura.setText(grupo.getAsignatura());
        if (holder.txtclave != null) holder.txtclave.setText(grupo.getClave());
        if (holder.txtperiodo != null) holder.txtperiodo.setText(grupo.getPeriodo());
        if (holder.txthorario != null) holder.txthorario.setText(grupo.getHorario());
        if (holder.txtcarrera != null) holder.txtcarrera.setText(grupo.getCarrera());
        if (holder.txtinscripciones != null)
            holder.txtinscripciones.setText("Total de Estudiantes=" + grupo.getInscripciones());

        // Click en el botón de gráficas
        if (holder.imggrafica != null) {
            holder.imggrafica.setOnClickListener(v -> {
                NavController nav = Navigation.findNavController(v);
                Bundle bundle = new Bundle();
                bundle.putString("Asignatura", grupo.getAsignatura());
                bundle.putString("clave", grupo.getClave());
                bundle.putString("periodo", grupo.getPeriodo());
                nav.navigate(R.id.action_misClases_to_asistencia, bundle);
            });
        }

        // Click en el botón MODIFICAR - PASANDO TODOS LOS DATOS
        if (holder.imgmodificar != null) {
            holder.imgmodificar.setOnClickListener(v -> {
                NavController nav = Navigation.findNavController(v);

                // ✅ Bundle con AMBAS claves
                Bundle bundle = new Bundle();

                // 1. claveOriginal - Para buscar en la BD (WHERE)
                bundle.putString("claveOriginal", grupo.getClave().trim());

                // 2. clave - La clave actual (se mostrará en el EditText, puede cambiarse)
                bundle.putString("clave", grupo.getClave().trim());

                // 3. Resto de datos
                bundle.putString("asignatura", grupo.getAsignatura());
                bundle.putString("periodo", grupo.getPeriodo());
                bundle.putString("carrera", grupo.getCarrera());
                bundle.putInt("estado", grupo.getEstado());

                // Log detallado
                Log.d("AdapterGrupo", "📤 Enviando al fragmento:");
                Log.d("AdapterGrupo", "   claveOriginal (para WHERE): " + grupo.getClave());
                Log.d("AdapterGrupo", "   clave (para SET): " + grupo.getClave());
                Log.d("AdapterGrupo", "   asignatura: " + grupo.getAsignatura());

                // Navegar
                nav.navigate(R.id.action_misClases_to_modificar_grupo, bundle);
            });
        }

        // Click en notificaciones
        if (holder.imgnotificacion != null) {
            holder.imgnotificacion.setOnClickListener(v -> {
                NavController nav = Navigation.findNavController(v);
                nav.navigate(R.id.action_misClases_to_notificaciones);
            });
        }

        // Click en pase de lista
        if (holder.imgpaselista != null) {
            holder.imgpaselista.setOnClickListener(v -> {
                NavController nav = Navigation.findNavController(v);
                Bundle bundle = new Bundle();
                bundle.putString("clave", grupo.getClave());
                bundle.putString("claveOriginal", grupo.getClave());
                nav.navigate(R.id.action_misClases_to_pase_lista, bundle);
            });
        }
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolderGrupo extends RecyclerView.ViewHolder {

        TextView txtasignatura, txtclave, txtperiodo, txthorario, txtcarrera, txtinscripciones;
        ImageView imggrafica, imgmodificar, imgnotificacion, imgpaselista;

        public ViewHolderGrupo(@NonNull View itemView) {
            super(itemView);
            txtasignatura     = itemView.findViewById(R.id.item_grupo_txtasignatura);
            txtclave          = itemView.findViewById(R.id.item_grupo_txtclave);
            txtperiodo        = itemView.findViewById(R.id.item_grupo_txtperiodo);
            txthorario        = itemView.findViewById(R.id.item_grupo_txthorario);
            txtcarrera        = itemView.findViewById(R.id.item_grupo_txtcarrera);
            txtinscripciones  = itemView.findViewById(R.id.item_grupo_txtinscripciones);
            imggrafica        = itemView.findViewById(R.id.item_grupo_imggraficar);
            imgmodificar      = itemView.findViewById(R.id.item_grupo_imgmodificar);
            imgnotificacion   = itemView.findViewById(R.id.item_grupo_notificaciones);
            imgpaselista      = itemView.findViewById(R.id.item_grupo_pase);
        }
    }
}