package com.itsoeh.pcadriel.isicheck_docente;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MDocente;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;
import com.itsoeh.pcadriel.isicheck_docente.Dialogo;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class crear_clase extends Fragment {

    private static final String TAG = "ModificarGrupoFragment";

    private TextInputEditText inputClave, inputPeriodo, inputCarrera, inputAsignatura, inputEstado;
    private CardView btnAdd;

    private MDocente currentUser;

    public crear_clase() { /* empty */ }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_crear_clase, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        inputClave = view.findViewById(R.id.input_clave);
        inputPeriodo = view.findViewById(R.id.input_periodo);
        inputCarrera = view.findViewById(R.id.input_carrera);
        inputAsignatura = view.findViewById(R.id.input_asignatura);
        inputEstado = view.findViewById(R.id.input_estado_grupo);
        btnAdd = view.findViewById(R.id.btn_add_group);

        // Load current user from shared prefs (if present)
        loadCurrentUser();

        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> onAgregarClicked());
        } else {
            Log.w(TAG, "btn_add_group is null — check fragment_add_grupo.xml id");
        }
    }

    private void loadCurrentUser() {
        try {
            SharedPreferences prefs = requireActivity().getSharedPreferences("MisPreferencias", Context.MODE_PRIVATE);
            String json = prefs.getString("usuario", "");
            if (json != null && !json.isEmpty()) {
                Gson g = new Gson();
                currentUser = g.fromJson(json, MDocente.class);
            } else {
                currentUser = null;
            }
        } catch (Exception ex) {
            Log.w(TAG, "Error reading current user from prefs: " + ex.getMessage(), ex);
            currentUser = null;
        }
    }

    private void onAgregarClicked() {
        String clave = inputClave.getText() != null ? inputClave.getText().toString().trim() : "";
        String periodo = inputPeriodo.getText() != null ? inputPeriodo.getText().toString().trim() : "";
        String carrera = inputCarrera.getText() != null ? inputCarrera.getText().toString().trim() : "";
        String asignatura = inputAsignatura.getText() != null ? inputAsignatura.getText().toString().trim() : "";
        String estadoS = inputEstado.getText() != null ? inputEstado.getText().toString().trim() : "";

        if (TextUtils.isEmpty(clave)) {
            if (inputClave != null) { inputClave.setError("Ingrese la clave"); inputClave.requestFocus(); }
            return;
        }
        if (TextUtils.isEmpty(asignatura)) {
            if (inputAsignatura != null) { inputAsignatura.setError("Ingrese la Asignatura"); inputAsignatura.requestFocus(); }
            return;
        }

        // Verificar que hay un docente logueado
        if (currentUser == null) {
            Toast.makeText(requireContext(), "No hay usuario logueado. Inicie sesión primero.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Usar el ID del docente actual automáticamente
        Integer idDocente = currentUser.getId_docente();

        // Validar que el ID del docente sea válido
        if (idDocente == null || idDocente <= 0) {
            Toast.makeText(requireContext(), "ID de docente inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        int estado = 1;
        try { estado = Integer.parseInt(estadoS); } catch (Exception ignored) {}

        Dialogo dlg = new Dialogo(requireContext());
        dlg.mostrarDialogoProgress("Por favor espere", "Guardando grupo...");

        String url = API.DOC_GUARDAR_GRUPO;
        Integer finalIdDocente = idDocente;
        int finalEstado = estado;

        StringRequest post = new StringRequest(Request.Method.POST, url,
                response -> {
                    try { dlg.cerrarDialogo(); } catch (Exception ignored) {}
                    Log.d(TAG, "Server raw response: " + response);

                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false);
                        if (success) {
                            Bundle result = new Bundle();
                            result.putString("clave", clave);
                            result.putString("periodo", periodo);
                            result.putString("carrera", carrera);
                            result.putString("asignatura", asignatura);

                            if (obj.has("data")) {
                                JSONObject data = obj.optJSONObject("data");
                                if (data != null) {
                                    result.putInt("id_grupo", data.optInt("id_grupo", 0));
                                }
                            }

                            getParentFragmentManager().setFragmentResult("new_group", result);

                            // try to pop back safely
                            boolean popped = false;
                            try {
                                Navigation.findNavController(requireActivity(), R.id.navprincipal)
                                        .popBackStack(R.id.misClases, false);
                                popped = true;
                            } catch (Exception ex) { Log.w(TAG, "popBackStack activity failed: " + ex.getMessage()); }

                            if (!popped) {
                                try { Navigation.findNavController(requireView()).popBackStack(R.id.misClases, false); popped = true; }
                                catch (Exception ex) { Log.w(TAG, "popBackStack view failed: " + ex.getMessage()); }
                            }

                            if (!popped) {
                                try { getParentFragmentManager().popBackStack(); } catch (Exception ignored) {}
                            }

                            Toast.makeText(requireContext(), "Grupo guardado", Toast.LENGTH_SHORT).show();
                            clearInputs();
                        } else {
                            String msg = obj.optString("error", obj.optString("message", ""));
                            if (msg == null || msg.isEmpty()) msg = obj.toString();
                            // Detect FK SQL error and show user-friendly message
                            if (msg.contains("SQLSTATE[23000]") || msg.contains("1452") || msg.toLowerCase().contains("foreign key")) {
                                Toast.makeText(requireContext(), "Error: id_docente no existe o infringe la clave foránea.", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(requireContext(), "Error servidor: " + msg, Toast.LENGTH_LONG).show();
                            }
                            Log.e(TAG, "Server error saving group: " + msg);
                        }
                    } catch (Exception ex) {
                        Log.e(TAG, "Parse error for response: " + ex.getMessage(), ex);
                        String toastMsg = "Respuesta inesperada del servidor: " + (response == null ? "null" : response);
                        Toast.makeText(requireContext(), toastMsg, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    try { dlg.cerrarDialogo(); } catch (Exception ignored) {}
                    NetworkResponse nr = error.networkResponse;
                    if (nr != null && nr.data != null && nr.data.length > 0) {
                        try {
                            String body = new String(nr.data);
                            Log.e(TAG, "Volley network response body: " + body);
                            // If body contains SQL / FK error, show friendly message
                            if (body.contains("SQLSTATE[23000]") || body.contains("1452") || body.toLowerCase().contains("foreign key")) {
                                Toast.makeText(requireContext(), "Error del servidor: id_docente inválido (clave foránea).", Toast.LENGTH_LONG).show();
                                return;
                            }
                            Toast.makeText(requireContext(), "Error de red/server: " + body, Toast.LENGTH_LONG).show();
                            return;
                        } catch (Exception ex) {
                            Log.e(TAG, "Failed reading error body: " + ex.getMessage(), ex);
                        }
                    }
                    String m = error.getMessage() != null ? error.getMessage() : "Compruebe su conexión";
                    Log.e(TAG, "Volley error: " + m, error);
                    Toast.makeText(requireContext(), "Error de red: " + m, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>();
                p.put("clave", clave);
                p.put("periodo", periodo);
                p.put("carrera", carrera);
                p.put("asignatura", asignatura);
                // Siempre enviar el ID del docente actual
                if (finalIdDocente != null && finalIdDocente > 0) {
                    p.put("id_docente", String.valueOf(finalIdDocente));
                }
                // always send estado (server will use default if missing but we include for clarity)
                p.put("estado", String.valueOf(finalEstado));
                return p;
            }
        };

        RequestQueue queue = VolleySingleton.getInstance(requireContext()).getRequestQueue();
        queue.add(post);
    }

    private void clearInputs() {
        if (inputClave != null) inputClave.setText("");
        if (inputPeriodo != null) inputPeriodo.setText("");
        if (inputCarrera != null) inputCarrera.setText("");
        if (inputAsignatura != null) inputAsignatura.setText("");
        if (inputEstado != null) inputEstado.setText("");
    }
}