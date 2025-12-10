package com.itsoeh.pcadriel.isicheck_docente;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class modificar_grupo extends Fragment {

    private static final String TAG = "ModificarGrupoFragment";

    private EditText inputClave, inputPeriodo, inputCarrera, inputAsignatura;
    private AutoCompleteTextView inputEstado;
    private Button btnActualizar;
    private RequestQueue requestQueue;
    private String claveOriginal;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_modificar_grupo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Inicializar vistas
        inputClave = view.findViewById(R.id.editClaveAsignatura);
        inputPeriodo = view.findViewById(R.id.editTextPeriodo);
        inputCarrera = view.findViewById(R.id.editTextCarrera);
        inputAsignatura = view.findViewById(R.id.editTextNombreAsignatura);
        inputEstado = view.findViewById(R.id.reg_estadoAsignatura);
        btnActualizar = view.findViewById(R.id.buttonActualizarAsignatira);

        // 2. Inicializar Volley (solo para actualizar)
        requestQueue = Volley.newRequestQueue(requireContext());

        // 3. Configurar dropdown de estado
        configurarEstadoDropdown();

        Bundle args = getArguments();
        if (args != null) {
            // CLAVE ORIGINAL (para WHERE en SQL)
            claveOriginal = args.getString("claveOriginal");

            // CLAVE ACTUAL (para mostrar en EditText)
            String claveActual = args.getString("clave");

            // Log para debug
            Log.d(TAG, "=== DATOS RECIBIDOS DEL ADAPTER ===");
            Log.d(TAG, "claveOriginal: '" + claveOriginal + "'");
            Log.d(TAG, "clave: '" + claveActual + "'");
            Log.d(TAG, "asignatura: " + args.getString("asignatura"));

            // Cargar datos en campos
            if (claveActual != null) {
                inputClave.setText(claveActual);
            }

            if (args.getString("asignatura") != null) {
                inputAsignatura.setText(args.getString("asignatura"));
            }

            if (args.getString("periodo") != null) {
                inputPeriodo.setText(args.getString("periodo"));
            }

            if (args.getString("carrera") != null) {
                inputCarrera.setText(args.getString("carrera"));
            }

            // Estado
            int estado = args.getInt("estado", 1);
            if (estado == 1) {
                inputEstado.setText("1 - Activo", false);
            } else {
                inputEstado.setText("0 - Inactivo", false);
            }

        } else {
            Toast.makeText(getContext(), "Error: No se recibieron datos", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Bundle es NULL");
        }

        // Configurar botón actualizar
        btnActualizar.setOnClickListener(v -> actualizarGrupo());

        // Botón regresar
        view.findViewById(R.id.iconMenu).setOnClickListener(v -> requireActivity().onBackPressed());


    }

    private void configurarEstadoDropdown() {
        String[] estados = {"1 - Activo", "0 - Inactivo"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                estados
        );
        inputEstado.setAdapter(adapter);
        inputEstado.setThreshold(1);
    }




    private int obtenerNumeroEstado(String estadoTexto) {
        if (estadoTexto != null && !estadoTexto.isEmpty()) {
            try {
                // Extraer el número: "1 - Activo" -> 1
                String[] partes = estadoTexto.split(" ");
                if (partes.length > 0) {
                    return Integer.parseInt(partes[0]);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parseando estado: " + e.getMessage());
            }
        }
        return 1; // Por defecto Activo
    }

    private void actualizarGrupo() {
        if (validarCampos()) {
            // 1. Preparar datos para enviar
            Map<String, String> datos = new HashMap<>();

            // claveOriginal - PARA WHERE (NO cambia, es la que viene del Bundle)
            datos.put("claveOriginal", claveOriginal);

            // clave - NUEVA clave (puede ser igual o diferente, viene del EditText)
            String nuevaClave = inputClave.getText().toString().trim();
            datos.put("clave", nuevaClave);

            // Resto de datos del formulario
            datos.put("periodo", inputPeriodo.getText().toString().trim());
            datos.put("carrera", inputCarrera.getText().toString().trim());
            datos.put("asignatura", inputAsignatura.getText().toString().trim());
            datos.put("estado", String.valueOf(obtenerNumeroEstado(inputEstado.getText().toString())));

            // 2. Log detallado para debug
            Log.d(TAG, "=== ACTUALIZAR GRUPO - DATOS A ENVIAR ===");
            Log.d(TAG, "📌 claveOriginal (WHERE): '" + datos.get("claveOriginal") + "'");
            Log.d(TAG, "📌 clave nueva (SET): '" + datos.get("clave") + "'");
            Log.d(TAG, "📌 periodo: '" + datos.get("periodo") + "'");
            Log.d(TAG, "📌 carrera: '" + datos.get("carrera") + "'");
            Log.d(TAG, "📌 asignatura: '" + datos.get("asignatura") + "'");
            Log.d(TAG, "📌 estado: " + datos.get("estado"));

            // 3. Verificar si la clave está cambiando
            if (!claveOriginal.equals(nuevaClave)) {
                Log.d(TAG, "⚠️ ADVERTENCIA: La clave cambiará de '" + claveOriginal + "' a '" + nuevaClave + "'");
            } else {
                Log.d(TAG, "✅ La clave se mantiene igual: '" + claveOriginal + "'");
            }

            // 4. Crear JSON para enviar
            JSONObject jsonBody;
            jsonBody = new JSONObject(datos);
            Log.d(TAG, "📦 JSON creado: " + jsonBody.toString());

            // 5. Configurar URL de la API
            String url = API.URL + "apiD.php?api=modificarGrupo";
            Log.d(TAG, "🔗 URL de API: " + url);

            // 6. Crear la petición Volley
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                Log.d(TAG, "✅ RESPUESTA DE API: " + response.toString(2));

                                boolean success = response.getBoolean("success");

                                if (success) {
                                    String mensaje = response.optString("message", "Grupo actualizado correctamente");
                                    Toast.makeText(getContext(),  mensaje, Toast.LENGTH_SHORT).show();

                                    // Si cambió la clave, actualizar la variable claveOriginal
                                    if (!claveOriginal.equals(nuevaClave)) {
                                        claveOriginal = nuevaClave;
                                        Log.d(TAG, "🔄 claveOriginal actualizada a: '" + claveOriginal + "'");
                                    }

                                    // Esperar 1 segundo y regresar
                                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                        requireActivity().onBackPressed();
                                    }, 1000);

                                } else {
                                    // Manejar error de la API
                                    String error = response.optString("error", "Error desconocido");
                                    String mensajeError = response.optString("message", error);

                                    Log.e(TAG, "❌ Error API: " + mensajeError);
                                    Toast.makeText(getContext(), "❌ " + mensajeError, Toast.LENGTH_LONG).show();

                                    // Si es error de "no encontrado", mostrar sugerencia
                                    if (mensajeError.contains("no se encontró") || mensajeError.contains("No se encontró")) {
                                        Toast.makeText(getContext(),
                                                "Verifica que la clave '" + datos.get("claveOriginal") + "' exista en la base de datos",
                                                Toast.LENGTH_LONG).show();
                                    }
                                }

                            } catch (JSONException e) {
                                Log.e(TAG, "❌ Error parseando respuesta JSON: " + e.getMessage());
                                Toast.makeText(getContext(), "Error procesando respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Error de conexión";

                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String responseBody = new String(error.networkResponse.data, "utf-8");
                                    Log.e(TAG, "❌ Respuesta cruda del error: " + responseBody);

                                    // Verificar si es error de servidor (HTML)
                                    if (responseBody.contains("<br") || responseBody.contains("<html")) {
                                        errorMessage = "Error en el servidor. Revisa logs PHP.";
                                    } else {
                                        // Intentar parsear como JSON
                                        try {
                                            JSONObject errorObj = new JSONObject(responseBody);
                                            errorMessage = errorObj.optString("error", errorObj.toString());
                                        } catch (JSONException e) {
                                            errorMessage = responseBody.length() > 100 ?
                                                    responseBody.substring(0, 100) + "..." : responseBody;
                                        }
                                    }
                                } catch (Exception e) {
                                    errorMessage = "Error procesando respuesta: " + e.getMessage();
                                }

                                Log.e(TAG, "❌ Código de error HTTP: " + error.networkResponse.statusCode);
                            }

                            Log.e(TAG, "❌ Error Volley completo: " + error.toString());
                            Toast.makeText(getContext(), "❌ " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=utf-8");
                    return headers;
                }

                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }
            };

            // 7. Configurar política de reintentos
            request.setRetryPolicy(new DefaultRetryPolicy(
                    10000, // Timeout en milisegundos
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES, // Número de reintentos
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT // Multiplicador
            ));

            // 8. Agregar a la cola de peticiones
            requestQueue.add(request);

            // 9. Mostrar indicador de carga (opcional)
            Toast.makeText(getContext(), "Actualizando grupo...", Toast.LENGTH_SHORT).show();

        } else {
            Log.d(TAG, "❌ Validación de campos falló");
        }
    }

    private boolean validarCampos() {
        // Validar clave
        if (inputClave.getText().toString().trim().isEmpty()) {
            mostrarError("Ingrese la clave del grupo", inputClave);
            return false;
        }

        // Validar asignatura
        if (inputAsignatura.getText().toString().trim().isEmpty()) {
            mostrarError("Ingrese el nombre de la asignatura", inputAsignatura);
            return false;
        }

        // Validar periodo
        if (inputPeriodo.getText().toString().trim().isEmpty()) {
            mostrarError("Ingrese el periodo", inputPeriodo);
            return false;
        }

        // Validar carrera
        if (inputCarrera.getText().toString().trim().isEmpty()) {
            mostrarError("Ingrese la carrera", inputCarrera);
            return false;
        }

        // Validar estado
        String estado = inputEstado.getText().toString().trim();
        if (estado.isEmpty()) {
            mostrarError("Seleccione el estado del grupo", inputEstado);
            return false;
        }

        // Verificar que sea un estado válido (1 - Activo o 0 - Inactivo)
        if (!estado.equals("1 - Activo") && !estado.equals("0 - Inactivo")) {
            mostrarError("Estado no válido. Seleccione '1 - Activo' o '0 - Inactivo'", inputEstado);
            return false;
        }

        return true;
    }

    private void mostrarError(String mensaje, View vista) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
        vista.requestFocus();
    }
}