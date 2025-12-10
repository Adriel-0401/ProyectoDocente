package com.itsoeh.pcadriel.isicheck_docente;// Notificaciones.java - Fragment con llamadas a API
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.itsoeh.pcadriel.isicheck_docente.adapter.AdapterSolicitud;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.modelo.Solicitud;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class notificaciones extends Fragment implements AdapterSolicitud.OnSolicitudClickListener {

    // Views
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private LinearLayout layoutVacio, layoutError;
    private TextView txtErrorMensaje;
    private SharedPreferences prefs;
    private Button btnReintentar;

    // Adapter y lista
    private AdapterSolicitud adapter;
    private List<Solicitud> solicitudesList = new ArrayList<>();

    // Volley
    private RequestQueue requestQueue;
    private Gson gson;

    // SharedPreferences para obtener ID del docente
    private SharedPreferences sharedPreferences;
    private String idDocente;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notificaciones, container, false);

        // Inicializar Volley y Gson
        requestQueue = Volley.newRequestQueue(requireContext());
        gson = new Gson();

        // Obtener ID del docente desde SharedPreferences
        prefs = getContext().getSharedPreferences("preferencias", Context.MODE_PRIVATE);


        int idDocente = prefs.getInt("id_docente", 0);

        // Inicializar vistas
        initViews(view);

        // Configurar RecyclerView
        setupRecyclerView();

        // Configurar listeners
        setupListeners();

        // Cargar datos iniciales
        cargarSolicitudes();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_notificaciones);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        layoutVacio = view.findViewById(R.id.layout_vacio);
        layoutError = view.findViewById(R.id.layout_error);
        txtErrorMensaje = view.findViewById(R.id.txt_error_mensaje);
        btnReintentar = view.findViewById(R.id.btn_reintentar);
    }

    private void setupRecyclerView() {
        // Configurar Layout Manager
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        // Configurar Adapter
        adapter = new AdapterSolicitud(solicitudesList, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        // Swipe to refresh
        swipeRefresh.setOnRefreshListener(this::cargarSolicitudes);

        // Botón reintentar
        btnReintentar.setOnClickListener(v -> cargarSolicitudes());
    }

    private void cargarSolicitudes() {
        if (!swipeRefresh.isRefreshing()) {
            mostrarLoading(true);
        }

        // Ocultar estados
        layoutVacio.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);

        // Crear JSON con el ID del docente
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id_docente", idDocente);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Hacer petición a la API
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                API.SOLICITUDES_PENDIENTES,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        swipeRefresh.setRefreshing(false);
                        mostrarLoading(false);

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");

                            if (success) {
                                JSONArray data = response.getJSONArray("data");
                                Type listType = new TypeToken<List<Solicitud>>(){}.getType();
                                List<Solicitud> nuevasSolicitudes = gson.fromJson(data.toString(), listType);

                                solicitudesList.clear();
                                solicitudesList.addAll(nuevasSolicitudes);

                                if (solicitudesList.isEmpty()) {
                                    mostrarEstadoVacio();
                                } else {
                                    mostrarDatos();
                                }
                            } else {
                                mostrarError("No hay solicitudes pendientes");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            mostrarError("Error al procesar respuesta");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        swipeRefresh.setRefreshing(false);
                        mostrarLoading(false);
                        mostrarError("Error de conexión: " + error.getMessage());
                        Log.e("API_ERROR", "Error: " + error.toString());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Agregar a la cola de peticiones
        requestQueue.add(request);
    }

    // Implementación de la interfaz del adapter
    @Override
    public void onAceptarClick(Solicitud solicitud) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Aceptar Solicitud")
                .setMessage("¿Aceptar a " + solicitud.getEstudiante_nombre() + " en la materia?")
                .setPositiveButton("Aceptar", (dialog, which) -> procesarSolicitud(solicitud, "aceptada"))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onEliminarClick(Solicitud solicitud) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Rechazar Solicitud")
                .setMessage("¿Rechazar la solicitud de " + solicitud.getEstudiante_nombre() + "?")
                .setPositiveButton("Rechazar", (dialog, which) -> procesarSolicitud(solicitud, "rechazada"))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onItemClick(Solicitud solicitud) {
        // Mostrar más información de la solicitud
        String info = "Estudiante: " + solicitud.getEstudiante_nombre() +
                "\nCarrera: " + solicitud.getEstudiante_carrera() +
                "\nMateria: " + solicitud.getMateria_nombre() +
                "\nFecha: " + solicitud.getFecha_solicitud();

        new AlertDialog.Builder(requireContext())
                .setTitle("Detalles de la Solicitud")
                .setMessage(info)
                .setPositiveButton("OK", null)
                .show();
    }

    private void procesarSolicitud(Solicitud solicitud, String accion) {
        mostrarLoading(true);

        // Crear JSON para procesar la solicitud
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id_solicitud", solicitud.getId_solicitud());
            jsonBody.put("accion", accion); // "aceptada" o "rechazada"
            jsonBody.put("id_docente", idDocente);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Hacer petición a la API
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                API.PROCESAR_SOLICITUD,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        mostrarLoading(false);

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");

                            if (success) {
                                // Eliminar de la lista local
                                int position = solicitudesList.indexOf(solicitud);
                                if (position != -1) {
                                    adapter.eliminarSolicitud(position);

                                    String mensaje = accion.equals("aceptada") ?
                                            "¡Solicitud aceptada!" : "Solicitud rechazada";
                                    Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();

                                    if (solicitudesList.isEmpty()) {
                                        mostrarEstadoVacio();
                                    }
                                }
                            } else {
                                Toast.makeText(getContext(),
                                        "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(),
                                    "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        mostrarLoading(false);
                        Toast.makeText(getContext(),
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                        Log.e("API_ERROR", "Error: " + error.toString());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Agregar a la cola de peticiones
        requestQueue.add(request);
    }

    private void mostrarLoading(boolean mostrar) {
        if (mostrar) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            layoutVacio.setVisibility(View.GONE);
            layoutError.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void mostrarDatos() {
        recyclerView.setVisibility(View.VISIBLE);
        layoutVacio.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        adapter.actualizarLista(solicitudesList);
    }

    private void mostrarEstadoVacio() {
        recyclerView.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
    }

    private void mostrarError(String mensaje) {
        recyclerView.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
        txtErrorMensaje.setText(mensaje);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recargar datos cuando el fragment se vuelva visible
        cargarSolicitudes();
    }
}