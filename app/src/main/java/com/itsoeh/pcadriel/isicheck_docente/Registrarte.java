package com.itsoeh.pcadriel.isicheck_docente;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText; // Importar EditText estándar
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
// No se usa TextInputEditText, así que se puede borrar ese import

public class Registrarte extends Fragment {

    // --- Variables de la UI ---
    private NavController navController;
    private TextView textRegresar;
    private Button buttonRegistrar;
    private EditText editTextMatricula; // Cambiado de TextInputEditText a EditText
    private EditText editTextNombre; // Cambiado
    private EditText editTextApellidoP; // Cambiado
    private EditText editTextApellidoM; // Cambiado
    private AutoCompleteTextView editTextEstado;
    private AutoCompleteTextView editTextGenero;
    private AutoCompleteTextView editTextGrado;
    private EditText editTextEmail; // Cambiado
    private EditText editTextPassword; // Cambiado

    // TODO: Rename parameter arguments, choose names that match
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    public Registrarte() { /* Required empty public constructor */ }

    public static Registrarte newInstance(String param1, String param2) {
        Registrarte fragment = new Registrarte();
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
        return inflater.inflate(R.layout.fragment_registrarte, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vincularComponentes(view);
        escuchadores(view);
    }

    private void vincularComponentes(View view) {
        navController = Navigation.findNavController(view);
        // Asumiendo IDs del layout XML
        editTextMatricula = view.findViewById(R.id.editTextMatricula);
        editTextNombre = view.findViewById(R.id.editTextNombre);
        editTextApellidoP = view.findViewById(R.id.editTextApellidoP);
        editTextApellidoM = view.findViewById(R.id.editTextApellidoM);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        editTextEstado=view.findViewById(R.id.reg_estado1);
        editTextGenero=view.findViewById(R.id.reg_genero1);
        editTextGrado=view.findViewById(R.id.reg_grado1);
        textRegresar = view.findViewById(R.id.textViewBack1);
        buttonRegistrar = view.findViewById(R.id.buttonRegister);

    }

    private void escuchadores(View view) {
        textRegresar.setOnClickListener(v -> clicRegresar(v));
        buttonRegistrar.setOnClickListener(v -> clicRegistrar(v));

        // CORREGIDO: Arrays en el orden correcto con las nuevas opciones
        String[] estado = getResources().getStringArray(R.array.estado);
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                estado
        );
        editTextEstado.setAdapter(adapterEstado);

        String[] genero = getResources().getStringArray(R.array.genero);
        ArrayAdapter<String> adapterGenero = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                genero
        );
        editTextGenero.setAdapter(adapterGenero);

        String[] grado = getResources().getStringArray(R.array.grado);
        ArrayAdapter<String> adapterGrado = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.select_dialog_item,
                grado
        );
        editTextGrado.setAdapter(adapterGrado);
    }
    private void clicRegresar(View v) {
        navController.popBackStack();

    }

    private void clicRegistrar(View v) {
        Dialogo nuevo = new Dialogo(this.getContext());
        nuevo.mostrarDialogoProgress("Por favor espere", "Conectando con el servidor");

        RequestQueue colaDeSolicitudes = VolleySingleton.getInstance(this.getContext()).getRequestQueue();
        StringRequest solicitud = new StringRequest(Request.Method.POST, API.DOC_GUARDAR,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        nuevo.cerrarDialogo();

                        System.out.println("RESPUESTA REGISTRO: " + response);

                        try {
                            JSONObject obj = new JSONObject(response);

                            if (obj.has("success")) {
                                boolean success = obj.getBoolean("success");

                                if (success) {
                                    nuevo.mostrarDialogoBoton("Éxito", "Docente registrado correctamente");
                                    navController.navigate(R.id.action_registrarte_to_login);
                                } else {
                                    nuevo.mostrarDialogoBoton("Error", "No se pudo registrar (usuario ya existe)");
                                }
                            } else {
                                nuevo.mostrarDialogoBoton("Error", "Formato de respuesta inválido");
                            }

                        } catch (Exception ex) {
                            nuevo.mostrarDialogoBoton("Error JSON", "Error: " + ex.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                nuevo.cerrarDialogo();
                nuevo.mostrarDialogoBoton("Error Conexión", "Verifique su conexión a Internet");
            }
        }){
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> param = new HashMap<>();
                param.put("numero", editTextMatricula.getText().toString());
                param.put("nombre", editTextNombre.getText().toString());
                param.put("app", editTextApellidoP.getText().toString());
                param.put("apm", editTextApellidoM.getText().toString());
                param.put("correo", editTextEmail.getText().toString());
                param.put("pass", editTextPassword.getText().toString());

                // CORREGIDO: Convertir a valores numéricos
                param.put("estado", convertirEstado(editTextEstado.getText().toString()));
                param.put("genero", convertirGenero(editTextGenero.getText().toString()));
                param.put("grado", convertirGrado(editTextGrado.getText().toString()));

                // DEBUG: Ver parámetros
                System.out.println("PARÁMETROS ENVIADOS: " + param.toString());

                return param;
            }
        };

        colaDeSolicitudes.add(solicitud);
    }

    // Métodos para convertir texto a números
    // MÉTODOS CORREGIDOS - deben coincidir EXACTAMENTE con lo que muestran los arrays
    private String convertirEstado(String estadoTexto) {
        switch (estadoTexto.toLowerCase()) {
            case "activo": return "1";
            case "inactivo": return "0";
            default: return "1"; // Por defecto activo
        }
    }

    private String convertirGenero(String generoTexto) {
        switch (generoTexto.toLowerCase()) {
            case "hombre": return "1";
            case "mujer": return "2";
            default: return "1"; // Por defecto hombre
        }
    }

    private String convertirGrado(String gradoTexto) {
        switch (gradoTexto.toLowerCase()) {
            case "lic.": return "1";
            case "ing.": return "2";
            case "mtro.": return "3";
            case "mtra.": return "4";
            case "dr.": return "5";
            case "dra.": return "6";
            default: return "1"; // Por defecto Lic.
        }
    }
}