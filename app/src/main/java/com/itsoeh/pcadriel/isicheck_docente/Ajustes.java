package com.itsoeh.pcadriel.isicheck_docente;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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

public class Ajustes extends Fragment {

    // --- Variables de la UI ---
    private NavController navController;
    private ImageView iconMenu;
    private Button buttonActualizar;
    private ImageView ivProfile; // ✅ NUEVO: Para la foto

    private EditText editTextNumero;
    private EditText editTextNombre;
    private EditText editTextApellidoP;
    private EditText editTextApellidoM;
    private EditText editTextCorreo;
    private AutoCompleteTextView actEstado;
    private AutoCompleteTextView actGenero;
    private AutoCompleteTextView actGrado;

    private Bundle paquete;
    private int idDocente;

    // ✅ NUEVO: Para seleccionar imagen
    private ActivityResultLauncher<String> pickImageLauncher;
    private String numeroDocenteActual; // Para guardar el número del docente

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    public Ajustes() {
        // Required empty public constructor
    }

    public static Ajustes newInstance(String param1, String param2) {
        Ajustes fragment = new Ajustes();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ NUEVO: Inicializar el selector de imágenes
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(),
                new ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri uri) {
                        if (uri == null) return;
                        try {
                            InputStream is = requireContext().getContentResolver().openInputStream(uri);
                            Bitmap bmp = BitmapFactory.decodeStream(is);
                            if (bmp != null) {
                                // Redimensionar imagen para evitar archivos muy grandes
                                Bitmap bmpRedimensionado = redimensionarBitmap(bmp, 800, 800);
                                ivProfile.setImageBitmap(bmpRedimensionado);
                                uploadPhotoToServer(bmpRedimensionado);
                            } else {
                                Toast.makeText(requireContext(), "No se pudo leer la imagen.", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("DEBUG_AJUSTES", "Error al seleccionar imagen", e);
                            Toast.makeText(requireContext(), "Error al seleccionar imagen.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ajustes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Log.d("DEBUG_AJUSTES", "=== onViewCreated INICIADO ===");

        vincularComponentes(view);
        configurarSpinners(view);
        escuchadores(view);

        // Verificar si llegan argumentos
        if (getArguments() != null) {
            String correo = getArguments().getString("correo");
            Log.d("DEBUG_AJUSTES", "Correo recibido: " + correo);
            if(correo != null && !correo.isEmpty()) {
                Log.d("DEBUG_AJUSTES", "Llamando a cargarModelo...");
                cargarModelo(correo);
            } else {
                Log.e("DEBUG_AJUSTES", "Correo está vacío o null");
            }
        } else {
            Log.e("DEBUG_AJUSTES", "NO hay arguments en Ajustes");
        }
    }

    private void vincularComponentes(View view) {
        navController = Navigation.findNavController(view);

        // Vincular componentes de la UI
        iconMenu = view.findViewById(R.id.iconMenu);
        buttonActualizar = view.findViewById(R.id.buttonActualizar);
        editTextNumero = view.findViewById(R.id.editTextNumero);
        editTextNombre = view.findViewById(R.id.editTextNombre);
        editTextApellidoP = view.findViewById(R.id.editTextApellidoP);
        editTextApellidoM = view.findViewById(R.id.editTextApellidoM);
        editTextCorreo = view.findViewById(R.id.editTextCorreo);

        // ✅ CORREGIDO: IDs correctos para los AutoCompleteTextView
        actEstado = view.findViewById(R.id.reg_estado2);
        actGenero = view.findViewById(R.id.reg_genero2);
        actGrado = view.findViewById(R.id.reg_grado2);

        // ✅ NUEVO: Vincular ImageView para la foto
        ivProfile = view.findViewById(R.id.docente_avatar_ajustes);

        paquete = getArguments();
    }

    private void configurarSpinners(View view) {
        // Configurar adapter para Estado
        String[] estado = getResources().getStringArray(R.array.estado);
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                estado
        );
        actEstado.setAdapter(adapterEstado);

        // Configurar adapter para Género
        String[] genero = getResources().getStringArray(R.array.genero);
        ArrayAdapter<String> adapterGenero = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                genero
        );
        actGenero.setAdapter(adapterGenero);

        // Configurar adapter para Grado
        String[] grado = getResources().getStringArray(R.array.grado);
        ArrayAdapter<String> adapterGrado = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                grado
        );
        actGrado.setAdapter(adapterGrado);
    }

    private void escuchadores(View view) {
        iconMenu.setOnClickListener(v -> clicMenu(v));
        buttonActualizar.setOnClickListener(v -> clicActualizar(v));

        // ✅ NUEVO: Listener para cambiar la foto
        ivProfile.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });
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
        // Guardar el número del docente para usarlo en la foto
        numeroDocenteActual = modelo.getNumero();

        // Llenar campos de texto
        editTextNumero.setText(modelo.getNumero());
        editTextNombre.setText(modelo.getNombre());
        editTextApellidoP.setText(modelo.getApp());
        editTextApellidoM.setText(modelo.getApm());
        editTextCorreo.setText(modelo.getCorreo());

        // ✅ CORREGIDO: Llenar spinners con el orden correcto
        try {
            // Estado
            if (actEstado.getAdapter() != null && modelo.getEstado() < actEstado.getAdapter().getCount()) {
                String estadoTexto = actEstado.getAdapter().getItem(modelo.getEstado()).toString();
                actEstado.setText(estadoTexto, false);
                Log.d("DEBUG_AJUSTES", "Estado cargado: " + estadoTexto);
            }

            // Género
            if (actGenero.getAdapter() != null && modelo.getGenero() < actGenero.getAdapter().getCount()) {
                String generoTexto = actGenero.getAdapter().getItem(modelo.getGenero()).toString();
                actGenero.setText(generoTexto, false);
                Log.d("DEBUG_AJUSTES", "Género cargado: " + generoTexto);
            }

            // Grado
            if (actGrado.getAdapter() != null && modelo.getGrado() < actGrado.getAdapter().getCount()) {
                String gradoTexto = actGrado.getAdapter().getItem(modelo.getGrado()).toString();
                actGrado.setText(gradoTexto, false);
                Log.d("DEBUG_AJUSTES", "Grado cargado: " + gradoTexto);
            }

        } catch (Exception e) {
            Log.e("DEBUG_AJUSTES", "ERROR al cargar spinners: " + e.getMessage());
        }

        // ✅ NUEVO: Cargar la foto del docente
        descargarFotoPorNumero(modelo.getNumero());
    }

    // ✅ NUEVO: Método para descargar la foto
    private void descargarFotoPorNumero(String numero) {
        if (numero == null || numero.isEmpty()) {
            Log.e("DEBUG_AJUSTES", "Número es null o vacío para descargar foto");
            return;
        }

        String endpoint = API.URL.endsWith("/") ?
                API.URL + "ApiD.php?api=bajarfoto" :
                API.URL + "/ApiD.php?api=bajarfoto";

        RequestQueue rq = VolleySingleton.getInstance(requireContext()).getRequestQueue();
        StringRequest req = new StringRequest(Request.Method.POST, endpoint,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean error = obj.optBoolean("error", true);
                        String contenido = obj.optString("contenido", "");

                        if (!error && contenido != null && !contenido.isEmpty() && !contenido.contains("no existe")) {
                            byte[] decoded = Base64.decode(contenido, Base64.DEFAULT);
                            Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                            if (ivProfile != null && bmp != null) {
                                ivProfile.setImageBitmap(bmp);
                                Log.d("DEBUG_AJUSTES", "Foto cargada exitosamente");
                            }
                        } else {
                            Log.d("DEBUG_AJUSTES", "No hay foto disponible: " + contenido);
                            // Mostrar imagen por defecto

                        }
                    } catch (Exception ex) {
                        Log.e("DEBUG_AJUSTES", "Error al procesar foto", ex);
                    }
                },
                error -> {
                    Log.e("DEBUG_AJUSTES", "Error de red al descargar foto", error);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>();
                try {
                    p.put("mat", URLEncoder.encode(numero, "UTF-8"));
                } catch (Exception e) {
                    p.put("mat", numero);
                }
                return p;
            }
        };
        rq.add(req);
    }

    // ✅ NUEVO: Método para subir la foto al servidor
    private void uploadPhotoToServer(Bitmap bmp) {
        if (bmp == null || numeroDocenteActual == null) {
            Toast.makeText(requireContext(), "No se puede subir la foto", Toast.LENGTH_SHORT).show();
            return;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] bytes = baos.toByteArray();
        final String encoded = Base64.encodeToString(bytes, Base64.NO_WRAP);

        String url = API.URL;
        if (!url.endsWith("/")) url += "/";
        url += "ApiD.php?api=foto";

        Dialogo dlg = new Dialogo(requireContext());
        dlg.mostrarDialogoProgress("Subiendo foto", "Actualizando imagen de perfil...");

        RequestQueue q = VolleySingleton.getInstance(requireContext()).getRequestQueue();
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    dlg.cerrarDialogo();
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false) || !obj.optBoolean("error", true);
                        if (success) {
                            Toast.makeText(requireContext(), "Foto actualizada correctamente", Toast.LENGTH_SHORT).show();
                        } else {
                            String msg = obj.optString("message", "Error al subir la foto");
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception ex) {
                        Log.e("DEBUG_AJUSTES", "Error al procesar respuesta", ex);
                        Toast.makeText(requireContext(), "Error en la respuesta del servidor", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    dlg.cerrarDialogo();
                    Log.e("DEBUG_AJUSTES", "Error de red al subir foto", error);
                    Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> p = new HashMap<>();
                p.put("archivo", encoded);
                p.put("mat", numeroDocenteActual);
                return p;
            }
        };

        q.add(req);
    }

    // ✅ NUEVO: Método para redimensionar imágenes grandes
    private Bitmap redimensionarBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap;
        }

        float ratioBitmap = (float) width / (float) height;
        float ratioMax = (float) maxWidth / (float) maxHeight;

        int finalWidth = maxWidth;
        int finalHeight = maxHeight;

        if (ratioMax > ratioBitmap) {
            finalWidth = (int) (maxHeight * ratioBitmap);
        } else {
            finalHeight = (int) (maxWidth / ratioBitmap);
        }

        return Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true);
    }

    private void clicMenu(View v) {
        navController.popBackStack();
    }

    private void clicActualizar(View v) {
        // Validar campos antes de actualizar
        if(validarCampos()) {
            Dialogo nuevo = new Dialogo(this.getContext());
            nuevo.mostrarDialogoProgress("Por favor espere", "Actualizando datos...");

            RequestQueue colaDeSolicitudes = VolleySingleton.getInstance(this.getContext()).getRequestQueue();
            StringRequest solicitud = new StringRequest(Request.Method.POST, API.DOC_ACTUALIZAR,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            nuevo.cerrarDialogo();
                            try {
                                JSONObject obj = new JSONObject(response);
                                String op = obj.getString("success");
                                if(op.equals("true")){
                                    nuevo.mostrarDialogoBoton("Éxito", "Datos actualizados correctamente");
                                } else {
                                    nuevo.mostrarDialogoBoton("Error", "No se pudieron actualizar los datos");
                                }
                            } catch (Exception ex) {
                                nuevo.mostrarDialogoBoton("Error", "Error de formato: " + ex.getMessage());
                            }
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    nuevo.cerrarDialogo();
                    nuevo.mostrarDialogoBoton("Error de conexión", "Verifique su conexión a Internet");
                }
            }){
                @Override
                protected Map<String, String> getParams(){
                    Map<String, String> param = new HashMap<String,String>();
                    param.put("id_docente", String.valueOf(idDocente));
                    param.put("numero", editTextNumero.getText().toString());
                    param.put("nombre", editTextNombre.getText().toString());
                    param.put("app", editTextApellidoP.getText().toString());
                    param.put("apm", editTextApellidoM.getText().toString());
                    param.put("correo", editTextCorreo.getText().toString());
                    param.put("estado", convertirEstado(actEstado.getText().toString()));
                    param.put("genero", convertirGenero(actGenero.getText().toString()));
                    param.put("grado", convertirGrado(actGrado.getText().toString()));
                    return param;
                }
            };
            colaDeSolicitudes.add(solicitud);
        }
    }

    private boolean validarCampos() {
        if(editTextNumero.getText().toString().trim().isEmpty()) {
            new Dialogo(this.getContext()).mostrarDialogoBoton("Error", "El número es requerido");
            return false;
        }
        if(editTextNombre.getText().toString().trim().isEmpty()) {
            new Dialogo(this.getContext()).mostrarDialogoBoton("Error", "El nombre es requerido");
            return false;
        }
        if(editTextApellidoP.getText().toString().trim().isEmpty()) {
            new Dialogo(this.getContext()).mostrarDialogoBoton("Error", "El apellido paterno es requerido");
            return false;
        }
        if(editTextCorreo.getText().toString().trim().isEmpty()) {
            new Dialogo(this.getContext()).mostrarDialogoBoton("Error", "El correo es requerido");
            return false;
        }
        return true;
    }

    private String convertirEstado(String estadoTexto) {
        switch (estadoTexto.toLowerCase()) {
            case "activo": return "1";
            case "inactivo": return "0";
            default: return "1"; // Por defecto activo
        }
    }

    private String convertirGenero(String generoTexto) {
        switch (generoTexto.toLowerCase()) {
            case "hombre": return "0";
            case "mujer": return "1";
            default: return "0"; // Por defecto hombre
        }
    }

    private String convertirGrado(String gradoTexto) {
        switch (gradoTexto.toLowerCase()) {
            case "licenciado": return "0";
            case "ingeniero": return "1";
            case "maestro": return "2";
            case "maestra": return "3";
            case "doctor": return "4";
            case "doctora": return "5";
            default: return "0"; // Por defecto Lic.
        }
    }
}