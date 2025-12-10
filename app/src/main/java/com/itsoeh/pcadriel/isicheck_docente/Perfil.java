package com.itsoeh.pcadriel.isicheck_docente;

import static androidx.fragment.app.FragmentManager.TAG;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MDocente;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class Perfil extends Fragment {

    // --- Variables de la UI ---
    private static final String TAG = "Perfil";
    private NavController navController;
    private ImageView iconMenu;
    private Button buttonActualizar;

    private TextView editTextNumero;
    private TextView editTextNombre;
    private TextView editTextApellidoP;
    private TextView editTextApellidoM;
    private TextView editTextCorreo;
    private TextView textEstadoPerfil;
    private TextView textGeneroPerfil;
    private TextView textGradoPerfil;


    private Bundle paquete;
    private  ImageView ivProfile;
    private int idDocente;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    private ActivityResultLauncher<String> pickImageLauncher;

    public Perfil() {
        // Required empty public constructor
    }

    public static Perfil newInstance(String param1, String param2) {
        Perfil fragment = new Perfil();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Log.d("DEBUG_PERFIL", "=== onViewCreated INICIADO ===");

        vincularComponentes(view);
        escuchadores(view);

        // Verificar si llegan argumentos
        if (getArguments() != null) {
            String correo = getArguments().getString("correo");
            Log.d("DEBUG_PERFIL", "Correo recibido: " + correo);
            if(correo != null && !correo.isEmpty()) {
                Log.d("DEBUG_PERFIL", "Llamando a cargarModelo...");
                cargarModelo(correo);
            } else {
                Log.e("DEBUG_PERFIL", "Correo está vacío o null");
            }
        } else {
            Log.e("DEBUG_PERFIL", "NO hay arguments en Perfil");
        }
    }

    private void vincularComponentes(View view) {
        navController = Navigation.findNavController(view);

        // Vincular componentes de la UI
        iconMenu = view.findViewById(R.id.iconMenu);
        buttonActualizar = view.findViewById(R.id.buttonActualizar);
        editTextNumero = view.findViewById(R.id.textNumeroDocente);
        editTextNombre = view.findViewById(R.id.textNombreDocente);
        editTextApellidoP = view.findViewById(R.id.textApellidoP);
        editTextApellidoM = view.findViewById(R.id.textApellidoM);
        editTextCorreo = view.findViewById(R.id.textCorreoDocente);

        // CORREGIDO: Cambiar a TextView en lugar de AutoCompleteTextView
        textEstadoPerfil = view.findViewById(R.id.textEstadoDocente);
        textGeneroPerfil = view.findViewById(R.id.textGeneroDocente);
        textGradoPerfil = view.findViewById(R.id.textGradoDocente);
        // CORREGIDO: ID correcto
        ivProfile = view.findViewById(R.id.docente_avatar);

        paquete = getArguments();

        // Ocultar botón de actualizar si no se necesita
        if (buttonActualizar != null) {
            buttonActualizar.setVisibility(View.GONE);
        }
    }

    private void escuchadores(View view) {
        iconMenu.setOnClickListener(v -> clicMenu(v));
    }

    private void cargarModelo(String correo){
        Dialogo nuevo = new Dialogo(this.getContext());
        nuevo.mostrarDialogoProgress("Por favor espere", "Conectando con el servidor");

        RequestQueue colaDeSolicitudes = VolleySingleton.getInstance(this.getContext()).getRequestQueue();
        StringRequest solicitud = new StringRequest(Request.Method.POST, API.DOC_BUSCAR_POR_CORREO,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        nuevo.cerrarDialogo();
                        try {
                            JSONObject obj = new JSONObject(response);
                            JSONArray array = obj.getJSONArray("msg");

                            if(array.length() > 0) {
                                JSONObject reg0 = array.getJSONObject(0);
                                MDocente modelo = new MDocente();
                                idDocente = reg0.getInt("id_docente");
                                modelo.setId_docente(reg0.getInt("id_docente"));
                                modelo.setNumero(reg0.getString("numero"));
                                modelo.setNombre(reg0.getString("nombre"));
                                modelo.setApp(reg0.getString("app"));
                                modelo.setApm(reg0.getString("apm"));
                                modelo.setCorreo(reg0.getString("correo"));
                                modelo.setEstado(reg0.getInt("estado"));
                                modelo.setGenero(reg0.getInt("genero"));
                                modelo.setGrado(reg0.getInt("grado"));

                                mostrarDatos(modelo);
                            } else {
                                nuevo.mostrarDialogoBoton("Aviso", "No se encontraron datos");
                            }

                        } catch (Exception ex) {
                            nuevo.mostrarDialogoBoton("Error", "Error de formato: " + ex.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                nuevo.cerrarDialogo();
                nuevo.mostrarDialogoBoton("Error de conexión", "Verifique su conexión a Internet: " + error.getMessage());
            }
        }){
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> param = new HashMap<String,String>();
                param.put("correo", correo);
                return param;
            }
        };
        colaDeSolicitudes.add(solicitud);
    }

    private void mostrarDatos(MDocente modelo) {
        // Llenar campos de texto
        editTextNumero.setText(modelo.getNumero());
        editTextNombre.setText(modelo.getNombre());
        editTextApellidoP.setText(modelo.getApp());
        editTextApellidoM.setText(modelo.getApm());
        editTextCorreo.setText(modelo.getCorreo());

        // CORREGIDO: Llenar TextViews directamente con los valores del array
        try {
            // Estado
            String[] estadoArray = getResources().getStringArray(R.array.estado);
            if (modelo.getEstado() < estadoArray.length) {
                textEstadoPerfil.setText(estadoArray[modelo.getEstado()]);
            }

            // Género
            String[] generoArray = getResources().getStringArray(R.array.genero);
            if (modelo.getGenero() < generoArray.length) {
                textGeneroPerfil.setText(generoArray[modelo.getGenero()]);
            }

            // Grado
            String[] gradoArray = getResources().getStringArray(R.array.grado);
            if (modelo.getGrado() < gradoArray.length) {
                textGradoPerfil.setText(gradoArray[modelo.getGrado()]);
            }

        } catch (Exception e) {
            Log.e("DEBUG_PERFIL", "ERROR al cargar datos: " + e.getMessage());
        }

        descargarFotoPorNumero(modelo.getNumero());
    }

    private void descargarFotoPorNumero(String numero) {

        Log.d("DEBUG_PERFIL", "=== DESCARGAR FOTO INICIADO ===");
        Log.d("DEBUG_PERFIL", "Número recibido para foto: " + numero);
        if (numero == null || numero.isEmpty()) return;
        Log.e("DEBUG_PERFIL", "ERROR: Número es null o vacío");
        String endpoint = API.URL.endsWith("/") ? API.URL + "ApiD.php?api=bajarfoto" : API.URL + "/ApiD.php?api=bajarfoto";

        Log.d("DEBUG_PERFIL", "URL endpoint: " + endpoint);
        Log.d("DEBUG_PERFIL", "API.URL base: " + API.URL);

        RequestQueue rq = VolleySingleton.getInstance(requireContext()).getRequestQueue();
        StringRequest req = new StringRequest(Request.Method.POST, endpoint,
                response -> {

                    Log.d("DEBUG_PERFIL", "Respuesta de foto recibida");
                    Log.d("DEBUG_PERFIL", "Respuesta completa: " + response);
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean error = obj.optBoolean("error", true);
                        String contenido = obj.optString("contenido", "");

                        Log.d("DEBUG_PERFIL", "Error en respuesta: " + error);
                        Log.d("DEBUG_PERFIL", "Longitud contenido: " + contenido.length());
                        if (!error && contenido != null && !contenido.isEmpty()) {
                            Log.d("DEBUG_PERFIL", "Contenido Base64 recibido, decodificando...");
                            byte[] decoded = Base64.decode(contenido, Base64.DEFAULT);
                            Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                            if (ivProfile != null && bmp != null) ivProfile.setImageBitmap(bmp);
                            Log.d("DEBUG_PERFIL", "¡IMAGEN CARGADA EXITOSAMENTE!");
                        }
                    } catch (Exception ex) {
                        Log.e("DEBUG_PERFIL", "ERROR: Bitmap es null o ImageView es null");
                        Log.e(TAG, "Error parse foto response", ex);
                    }
                },
                error -> Log.e(TAG, "Error descargando foto", error)) {
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>();
                try { p.put("mat", URLEncoder.encode(numero, "UTF-8")); }
                catch (Exception e) { p.put("mat", numero); }
                return p;
            }
        };
        rq.add(req);
    }

    private void uploadPhotoToServer(Bitmap bmp) {
        if (bmp == null) return;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] bytes = baos.toByteArray();
        final String encoded = Base64.encodeToString(bytes, Base64.NO_WRAP);

        String url = API.URL;
        if (!url.endsWith("/")) url += "/";
        url += "ApiD.php?api=foto";

        Dialogo dlg = new Dialogo(requireContext());
        dlg.mostrarDialogoProgress("Subiendo foto", "Enviando imagen...");

        RequestQueue q = VolleySingleton.getInstance(requireContext()).getRequestQueue();
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    dlg.cerrarDialogo();
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false) || !obj.optBoolean("error", true);
                        if (success) {
                            Toast.makeText(requireContext(), obj.optString("message", "Foto subida"), Toast.LENGTH_SHORT).show();
                        } else {
                            String msg = obj.optString("message", obj.optString("msg", obj.optString("error", "Error al subir foto")));
                            showUnrecognizedResponseDialog(response);
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception ex) {
                        Log.e(TAG, "upload parse error", ex);
                        showUnrecognizedResponseDialog(response);
                    }
                },
                error -> {
                    dlg.cerrarDialogo();
                    Log.e(TAG, "Volley error upload photo", error);
                    Toast.makeText(requireContext(), "Error de red al subir imagen.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>();
                String numero = getTextOrEmpty(editTextNumero);
                p.put("archivo", encoded);
                p.put("mat", numero != null ? numero : "");
                return p;
            }
        };

        q.add(req);
    }

    /* ---------------------------
       small helpers
     --------------------------- */
    private String getTextOrEmpty(TextView tv) {
        return tv == null ? "" : (tv.getText() == null ? "" : tv.getText().toString());
    }

    private String nullToEmpty(String s) { return s == null ? "" : s; }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }


    private void showUnrecognizedResponseDialog(String raw) {
        AlertDialog.Builder b = new AlertDialog.Builder(requireContext());
        b.setTitle("Respuesta no reconocida del servidor");
        b.setMessage(raw == null ? "(vacía)" : raw);
        b.setPositiveButton("OK", (d,w) -> d.dismiss());
        b.show();
    }



    private void clicMenu(View v) {
        navController.popBackStack();
    }
}