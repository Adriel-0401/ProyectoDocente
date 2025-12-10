package com.itsoeh.pcadriel.isicheck_docente;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.itsoeh.pcadriel.isicheck_docente.adapter.StudentAdapter;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MEstudiante;
import com.itsoeh.pcadriel.isicheck_docente.Dialogo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class listar_estudiantes extends Fragment {

    private RecyclerView recycler;
    private StudentAdapter adapter;
    private EditText searchInput;
    private Button btnGuardarLista;

    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressLoading;
    private TextView tvEmpty;
    private TextView tvHora;
    private TextView tvFecha;
    private TextView tvContador;

    // Mapa para guardar asistencias temporalmente
    private Map<Integer, String> asistenciasMap = new HashMap<>();

    public listar_estudiantes() { /* empty constructor */ }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pase_lista, container, false);

        btnGuardarLista = view.findViewById(R.id.btn_guardar_lista);
        tvContador = view.findViewById(R.id.tv_contador);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);

        recycler = view.findViewById(R.id.recycler_students);
        searchInput = view.findViewById(R.id.search_input);

        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressLoading = view.findViewById(R.id.progress_loading);
        tvHora = view.findViewById(R.id.tvHora);
        tvFecha = view.findViewById(R.id.tvFecha);

        tvEmpty = view.findViewById(R.id.tv_empty);

        // Obtener fecha y hora actual del dispositivo
        Date ahora = new Date();

        // Formatear y mostrar fecha
        SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvFecha.setText(formatoFecha.format(ahora));

        // Formatear y mostrar hora
        SimpleDateFormat formatoHora = new SimpleDateFormat("HH:mm", Locale.getDefault());
        tvHora.setText(formatoHora.format(ahora));


        adapter = new StudentAdapter(new StudentAdapter.OnAttendanceClickListener() {
            @Override
            public void onAttendanceClick(MEstudiante estudiante, String tipoAsistencia) {
                asistenciasMap.put(estudiante.getMatricula(), tipoAsistencia);
                actualizarContador();
                Toast.makeText(requireContext(),
                        estudiante.getNombre() + ": " + tipoAsistencia,
                        Toast.LENGTH_SHORT).show();
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        if (btnGuardarLista != null) {
            btnGuardarLista.setOnClickListener(v -> {
                guardarPaseListaEnServidor();
            });
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (adapter != null) adapter.getFilter().filter(s.toString());
            }
        });

        swipeRefresh.setOnRefreshListener(() -> {
            asistenciasMap.clear();
            actualizarContador();
            loadStudentsFromServer();
        });

        progressLoading.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recycler.setVisibility(View.GONE);
        loadStudentsFromServer();
    }

    private void actualizarContador() {
        if (tvContador != null) {
            int total = adapter != null ? adapter.getItemCount() : 0;
            int registrados = asistenciasMap.size();
            tvContador.setText("Registrados: " + registrados + "/" + total);
        }
    }


    // MÉTODO PARA GUARDAR PASE DE LISTA CON TU API REAL
    private void guardarPaseListaEnServidor() {
        if (adapter == null) {
            Toast.makeText(requireContext(), "Error: Adapter no inicializado", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener estudiantes con asistencia seleccionada DEL ADAPTER
        List<MEstudiante> estudiantesConAsistencia = adapter.getEstudiantesConAsistencia();

        if (estudiantesConAsistencia.isEmpty()) {
            Toast.makeText(requireContext(), "No hay asistencias registradas", Toast.LENGTH_SHORT).show();
            return;
        }

        // DEBUG: Mostrar qué se va a enviar
        Log.d("PaseLista", "=== PREPARANDO PARA ENVIAR ===");
        Log.d("PaseLista", "Estudiantes con asistencia: " + estudiantesConAsistencia.size());
        for (MEstudiante e : estudiantesConAsistencia) {
            Log.d("PaseLista", "Matrícula: " + e.getMatricula() + " - Valor: " + e.getAsistenciaSeleccionada());
        }

        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("Guardando pase de lista...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        try {
            String claveGrupo = obtenerClaveGrupo();
            if (claveGrupo == null || claveGrupo.isEmpty()) {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Error: No se encontró la clave del grupo", Toast.LENGTH_SHORT).show();
                return;
            }

            // OBTENER FECHA ACTUAL
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String fechaActual = sdf.format(new Date());

            // Crear JSON CON LOS DATOS DEL ADAPTER
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("clave", claveGrupo);
            // Nota: El PHP actual ya no necesita fecha como parámetro separado,
            // pero si tu API la pide, descomenta la siguiente línea:
            // jsonRequest.put("fecha", fechaActual);

            JSONArray jsonArray = new JSONArray();
            for (MEstudiante estudiante : estudiantesConAsistencia) {
                JSONObject registro = new JSONObject();
                registro.put("matricula", estudiante.getMatricula());

                // Aquí enviamos el TEXTO (ASISTENCIA, FALTA, etc.)
                // El PHP se encargará de convertirlo a número
                registro.put("valor", estudiante.getAsistenciaSeleccionada());

                jsonArray.put(registro);

                // DEBUG
                Log.d("PaseLista", "JSON Registro: matricula=" + estudiante.getMatricula() +
                        ", valor=" + estudiante.getAsistenciaSeleccionada());
            }
            jsonRequest.put("registros", jsonArray);

            // DEBUG COMPLETO
            Log.d("PaseLista", "JSON COMPLETO: " + jsonRequest.toString());
            Log.d("PaseLista", "URL: " + API.PASAR_LISTA);

            // Enviar petición
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    API.PASAR_LISTA,
                    jsonRequest,
                    response -> {
                        progressDialog.dismiss();

                        // DEBUG de respuesta
                        Log.d("PaseLista", "Respuesta del servidor: " + response.toString());

                        try {
                            boolean success = response.getBoolean("success");
                            String message = response.getString("message");

                            if (success) {
                                int procesados = response.getInt("registros_procesados");
                                Toast.makeText(requireContext(),
                                        message + " (" + procesados + " registros)",
                                        Toast.LENGTH_LONG).show();

                                // Limpiar después de guardar - USANDO EL ADAPTER
                                limpiarSeleccionesAdapter();
                                actualizarContador();

                            } else {
                                // Mostrar errores si existen
                                if (response.has("errores")) {
                                    JSONArray errores = response.getJSONArray("errores");
                                    String erroresStr = "";
                                    for (int i = 0; i < errores.length(); i++) {
                                        erroresStr += "\n" + errores.getString(i);
                                    }
                                    Toast.makeText(requireContext(),
                                            "Error: " + message + erroresStr,
                                            Toast.LENGTH_LONG).show();
                                } else {
                                    Toast.makeText(requireContext(),
                                            "Error: " + message,
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        } catch (JSONException e) {
                            Toast.makeText(requireContext(),
                                    "Error al procesar respuesta del servidor",
                                    Toast.LENGTH_SHORT).show();
                            Log.e("PaseLista", "Error JSON: " + e.getMessage());
                        }
                    },
                    error -> {
                        progressDialog.dismiss();
                        String errorMsg = "Error de conexión";
                        if (error.networkResponse != null) {
                            errorMsg += " (Código: " + error.networkResponse.statusCode + ")";
                        }
                        if (error.getMessage() != null) {
                            errorMsg += ": " + error.getMessage();
                        }
                        Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                        Log.e("PaseLista", "Volley error: " + error.toString());
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=utf-8");
                    return headers;
                }
            };

            VolleySingleton.getInstance(requireContext()).getRequestQueue().add(request);

        } catch (Exception e) {
            progressDialog.dismiss();
            Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("PaseLista", "Exception: " + e.getMessage());
        }
    }

    // NUEVO MÉTODO: Limpiar selecciones usando el adapter
    private void limpiarSeleccionesAdapter() {
        if (adapter != null) {
            List<MEstudiante> estudiantes = adapter.getEstudiantes();
            for (MEstudiante e : estudiantes) {
                e.setAsistenciaSeleccionada("");
            }
            adapter.notifyDataSetChanged();
            asistenciasMap.clear(); // También limpiar el mapa por si acaso
        }
    }
    // MÉTODO PARA OBTENER LA CLAVE DEL GRUPO
    private String obtenerClaveGrupo() {
        // OPCIÓN 1: Si la recibes desde la actividad anterior
        Bundle args = getArguments();
        if (args != null && args.containsKey("clave")) {
            String clave = args.getString("clave", "");
            if (!clave.isEmpty()) {
                Toast.makeText(requireContext(), "Grupo: " + clave, Toast.LENGTH_SHORT).show();
                return clave;
            }
        }
        return ""; // o return null;
    }

    // MÉTODO loadStudentsFromServer CON TU API REAL
    private void loadStudentsFromServer() {
        if (!swipeRefresh.isRefreshing()) progressLoading.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recycler.setVisibility(View.GONE);

        // Obtener clave del grupo
        String claveGrupo = obtenerClaveGrupo();

        if (claveGrupo == null || claveGrupo.isEmpty()) {
            progressLoading.setVisibility(View.GONE);
            tvEmpty.setText("Error: No se encontró la clave del grupo\nRegresa y selecciona un grupo");
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        // Crear parámetros para la petición
        String url = API.LISTAR_ESTUDIANTES;

        Dialogo d = new Dialogo(requireContext());
        RequestQueue q = VolleySingleton.getInstance(requireContext()).getRequestQueue();

        // Usar POST en lugar de GET porque tu API espera parámetros POST
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (swipeRefresh.isRefreshing()) swipeRefresh.setRefreshing(false);
                    progressLoading.setVisibility(View.GONE);
                    try { d.cerrarDialogo(); } catch (Exception ignored) {}

                    // DEBUG: Ver respuesta
                    System.out.println("Respuesta listarEstudiantes: " + response);

                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false);
                        String message = obj.optString("message", "");

                        if (!success) {
                            tvEmpty.setText(message.isEmpty() ? "No se pudo obtener la lista" : message);
                            tvEmpty.setVisibility(View.VISIBLE);
                            recycler.setVisibility(View.GONE);
                            return;
                        }

                        // Tu API devuelve los datos en "data"
                        JSONArray arr = obj.optJSONArray("data");
                        List<MEstudiante> lista = new ArrayList<>();

                        if (arr != null && arr.length() > 0) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject r = arr.getJSONObject(i);
                                MEstudiante e = new MEstudiante();

                                try {
                                    e.setId_estudiante(r.optInt("id_estudiante", 0));
                                } catch (Exception ignored) {}

                                // Matrícula
                                try {
                                    e.setMatricula(r.optInt("matricula", 0));
                                } catch (Exception exMat) {
                                    try {
                                        String mS = r.optString("matricula", "0");
                                        e.setMatricula(Integer.parseInt(mS));
                                    } catch (Exception ignore) {
                                        e.setMatricula(0);
                                    }
                                }

                                // Datos personales
                                try {
                                    e.setNombre(r.optString("nombre", ""));
                                } catch (Exception ignored) {}

                                try {
                                    e.setApp(r.optString("app", ""));
                                } catch (Exception ignored) {}

                                try {
                                    e.setApm(r.optString("apm", ""));
                                } catch (Exception ignored) {}

                                try {
                                    e.setCorreo(r.optString("correo", ""));
                                } catch (Exception ignored) {}

                                // Estado y género
                                try {
                                    e.setEstado(r.optInt("estado", 0));
                                } catch (Exception ignored) {}

                                try {
                                    e.setGenero(r.optInt("genero", 0));
                                } catch (Exception ignored) {}

                                lista.add(e);
                            }

                            // DEBUG: Mostrar cuántos estudiantes se encontraron
                            System.out.println("Estudiantes encontrados: " + lista.size());
                        }

                        if (lista.isEmpty()) {
                            tvEmpty.setText("No se encontraron estudiantes en este grupo");
                            tvEmpty.setVisibility(View.VISIBLE);
                            recycler.setVisibility(View.GONE);

                            Toast.makeText(requireContext(),
                                    "El grupo " + claveGrupo + " no tiene estudiantes",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            adapter.setStudents(lista);
                            recycler.setVisibility(View.VISIBLE);
                            tvEmpty.setVisibility(View.GONE);
                            actualizarContador();
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        tvEmpty.setText("Error al procesar datos del servidor");
                        tvEmpty.setVisibility(View.VISIBLE);
                        recycler.setVisibility(View.GONE);

                        Toast.makeText(requireContext(),
                                "Error JSON: " + ex.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    if (swipeRefresh.isRefreshing()) swipeRefresh.setRefreshing(false);
                    progressLoading.setVisibility(View.GONE);
                    try { d.cerrarDialogo(); } catch (Exception ignored) {}

                    String errorMsg = "Error de red";
                    if (error.networkResponse != null) {
                        errorMsg += " (Código: " + error.networkResponse.statusCode + ")";
                    }
                    if (error.getMessage() != null) {
                        errorMsg += ": " + error.getMessage();
                    }

                    tvEmpty.setText(errorMsg);
                    tvEmpty.setVisibility(View.VISIBLE);
                    recycler.setVisibility(View.GONE);

                    Toast.makeText(requireContext(),
                            "Error de conexión. Verifica tu internet.",
                            Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("clave", claveGrupo);
                return params;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded");
                return headers;
            }
        };

        q.add(req);
    }

}