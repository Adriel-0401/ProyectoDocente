package com.itsoeh.pcadriel.isicheck_docente;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.itsoeh.pcadriel.isicheck_docente.adapter.AdapterGrupo;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MDocente;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MGrupo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class MisClases extends Fragment {

    // --- Variables de la UI ---
    private NavController navController;
    private ImageView iconMenu;

    private AdapterGrupo adapter;

    private FloatingActionButton btnMas;
    private ArrayList<MGrupo> lista;

    private SharedPreferences prefs;
    private MDocente objUser;
    private RecyclerView recycler;
    /**
     * Esta es la variable para la tarjeta de la clase.
     * Puede ser un LinearLayout, CardView, etc.
     * Usamos 'View' para que sea compatible con cualquiera.
     */
    // Puedes añadir más tarjetas aquí si es necesario
    // private View cardFisica;
    // private View cardMetodos;


    // TODO: Rename parameter arguments, choose names that match
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    public MisClases() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mis_clases, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        navController = Navigation.findNavController(view);
        vincularComponentes(view);

    }

    private void vincularComponentes(View view) {
        recycler = view.findViewById(R.id.listargrupo_recyclerview);
        btnMas = view.findViewById(R.id.crear_clase);
        iconMenu = view.findViewById(R.id.iconMenu);

        prefs = getContext().getSharedPreferences("preferencias", Context.MODE_PRIVATE);


        int idDocente = prefs.getInt("id_docente", 0);


        if (idDocente == 0) {
            // Si sigue siendo 0, intentar obtenerlo de MisPreferencias como respaldo
            SharedPreferences prefsBackup = getContext().getSharedPreferences("MisPreferencias", Context.MODE_PRIVATE);
            String usuarioJson = prefsBackup.getString("usuario", "");
            if (!usuarioJson.isEmpty()) {
                try {
                    com.google.gson.Gson gson = new com.google.gson.Gson();
                    MDocente docente = gson.fromJson(usuarioJson, MDocente.class);
                    idDocente = docente.getId_docente();

                } catch (Exception e) {
                    Log.e("DEBUG_MISCLASES", "Error backup: " + e.getMessage());
                }
            }
        }

        if (idDocente == 0) {
            new Dialogo(getContext()).mostrarDialogoBoton("Error", "No se pudo obtener el ID del docente");
            return;
        }

        lista = new ArrayList<>();
        adapter = new AdapterGrupo(lista);

        recycler.setHasFixedSize(true);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        llenadoDesdeBD(idDocente);

        btnMas.setOnClickListener(v -> {
            navController.navigate(R.id.action_misClases_to_crear_clase);
        });

        if (iconMenu != null) {
            iconMenu.setOnClickListener(this::clicMenu);
        }
    }

    private void llenadoDesdeBD(int idDocente){

        Dialogo nuevo = new Dialogo(getContext());
        nuevo.mostrarDialogoProgress("Por favor, espere", "Conectándose con el servidor");

        RequestQueue colaDeSolicitudes = VolleySingleton.getInstance(getContext()).getRequestQueue();
        StringRequest solicitud = new StringRequest(Request.Method.POST, API.DOC_LISTAR_GRUPOS,
                response -> {
                    nuevo.cerrarDialogo();

                    try {
                        JSONObject contenido = new JSONObject(response);

                        // Verificar qué campos tiene la respuesta
                        if (contenido.has("data")) {
                            JSONArray array = contenido.getJSONArray("data");
                            procesarGrupos(array);
                        } else if (contenido.has("msg")) {
                            JSONArray array = contenido.getJSONArray("msg");
                            procesarGrupos(array);
                        } else {
                            nuevo.mostrarDialogoBoton("Error", "Formato de respuesta incorrecto");
                            return;
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        nuevo.mostrarDialogoBoton("Error", "Error: " + ex.getMessage());
                    }
                },
                error -> {
                    nuevo.cerrarDialogo();
                    nuevo.mostrarDialogoBoton("Error", "Error de conexión: " + error.getMessage());
                }) {
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> param = new HashMap<>();
                param.put("id_docente", idDocente + "");
                return param;
            }
        };


        colaDeSolicitudes.add(solicitud);
    }

    private void procesarGrupos(JSONArray array) throws Exception {
        lista.clear();
        for (int i = 0; i < array.length(); i++) {
            JSONObject pos = array.getJSONObject(i);
            Log.d("DEBUG_MISCLASES", "Grupo " + i + ": " + pos.toString());

            MGrupo obj = new MGrupo();
            obj.setId_grupo(pos.getInt("id_grupo"));
            obj.setClave(pos.getString("clave"));
            obj.setPeriodo(pos.getString("periodo"));
            obj.setCarrera(pos.getString("carrera"));
            obj.setAsignatura(pos.getString("Asignatura"));
            obj.setEstado(pos.getInt("estado"));
            obj.setInscripciones(pos.getInt("inscripciones"));
            obj.setHorario(pos.getString("horarios"));
            lista.add(obj);

        }

        if (lista.isEmpty()) {
            new Dialogo(getContext()).mostrarDialogoBoton("Información", "No tienes grupos asignados");
        } else {
            adapter.notifyDataSetChanged();
        }
    }


    private void clicMenu(View v) {
        // Regresa al fragmento 'Menu'
        navController.popBackStack();
    }

    private void crearClase(View v){
        navController.navigate(R.id.action_misClases_to_crear_clase);

    }




}