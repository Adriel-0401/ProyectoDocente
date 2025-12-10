package com.itsoeh.pcadriel.isicheck_docente;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button; // O puedes usar Button si es un botón
import android.widget.EditText; // Importar EditText estándar
import android.widget.TextView;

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

import java.util.HashMap;
import java.util.Map;


// No se importan clases de Volley, SharedPreferences o Dialogo

public class Login extends Fragment {

    // --- Variables de la UI ---
    // IDs de 'isicheck_estudiante' con los tipos de tu ejemplo
    private Button buttonLogin; // Tipo Button para coincidir con el XML
    private NavController navController;
    private EditText editTextCorreoLogin; // Tipo EditText estándar
    private EditText editTextContrasenaLogin; // Tipo EditText estándar
    private TextView textViewForgotPassword; // ID actualizado del XML
    private TextView textViewRegister;

    private SharedPreferences prefs;// ID actualizado del XML

    // --- Variables de lógica ---
    private Bundle paquete;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public Login() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Login.
     */
    // TODO: Rename and change types and number of parameters
    public static Login newInstance(String param1, String param2) {
        Login fragment = new Login();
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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vincularComponentes(view);
        escuchadores(view);
    }

    private void vincularComponentes(View view) {
        // Vincula los componentes usando los IDs de tu layout 'fragment_login.xml'
        // ** Asegúrate de que estos IDs coincidan con tu XML **
        buttonLogin = view.findViewById(R.id.btnEntrarLogin); // Asumiendo ID 'buttonLogin'
        navController = Navigation.findNavController(view);
        editTextCorreoLogin = view.findViewById(R.id.editTextCorreoLogin); // ← Correo
        editTextContrasenaLogin = view.findViewById(R.id.editTextContrasenaLogin); // Asumiendo ID 'editTextContrasena'
        textViewForgotPassword = view.findViewById(R.id.textViewForgotPassword); // ID actualizado
        textViewRegister = view.findViewById(R.id.textViewRegister); // ID actualizado
        editTextCorreoLogin.setText("22011228@itsoeh.edu.mx");
        editTextContrasenaLogin.setText("1234");


        // Valores de prueba (como en tu ejemplo)
       // editTextMatricula.setText("210110001");
      //  editTextContrasena.setText("123");
    }

    private void guardarCorreo(View view){
        prefs = view.getContext().getSharedPreferences("MisPreferencias", MODE_PRIVATE);
        //Guardar un valor
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("correo", editTextCorreoLogin.getText().toString());
        editor.apply();
    }

    private void escuchadores(View view) {
        buttonLogin.setOnClickListener(v -> clicEntrar(v));
        textViewForgotPassword.setOnClickListener(v -> clicOlvido(v)); // Variable actualizada
        textViewRegister.setOnClickListener(v -> clicRegistrarse(v)); // Variable actualizada
    }

    private void clicRegistrarse(View view) {
        // Navega a "registrarte" usando la acción de tu navprincipal.xml
        navController.navigate(R.id.action_login_to_registrarte);
    }

    private void clicOlvido(View view) {
        // Navega a "olvidoContrasena" usando la acción de tu navprincipal.xml
        navController.navigate(R.id.action_login_to_olvidoContrasena);
    }

    private void clicEntrar(View view) {
        String correoLogin = editTextCorreoLogin.getText().toString();
        String passLogin = editTextContrasenaLogin.getText().toString();
        this.validaEntrada(correoLogin,passLogin);
        this.guardarCorreo(view);
    }

    private void validaEntrada(String correo, String pass){
        Dialogo nuevo=new Dialogo(this.getContext());//vrear un cuadro de dialogo
        nuevo.mostrarDialogoProgress("Por favor espere","Conectando con el servidor");
        RequestQueue colaDeSolicitudes= VolleySingleton.getInstance(this.getContext()).getRequestQueue();
        StringRequest solicitud= new StringRequest(Request.Method.POST, API.VERIFICA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        nuevo.cerrarDialogo();//apaga el cuadro de dialogo
                        nuevo.mostrarDialogoBoton("Aviso", response);
                        try {
                            //LEER AQUI EL CONTENIDO DE LA VARIABLE response
                            JSONObject obj=new JSONObject(response);
                            int op=obj.getInt("msg");
                            if(op==0){
                                nuevo.mostrarDialogoBoton("Aviso","Usuario no registrado");
                            }else if(op==1){
                                nuevo.mostrarDialogoBoton("Aviso,","Contraseña incorrecta");
                            }else if(op==2){
                                nuevo.mostrarDialogoBoton("Aviso","Usuario registrado");
                                paquete=new Bundle();//para mandar variables al siguente fragment
                                paquete.putString("correo",editTextCorreoLogin.getText().toString());//empaquetamos
                                navController.navigate(R.id.action_login_to_menu, paquete);//enviamos
                            }

                        }catch (Exception ex){
                            //DETECTA ERRORES EN LA LECTURA DEL ARCHIVO JSON
                            nuevo.mostrarDialogoBoton("Error","Error de formato "+ex.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                nuevo.cerrarDialogo();
                nuevo.mostrarDialogoBoton("No se puedo conectar","Verifique su conexion a Internet");

            }
        }){
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> param=new HashMap<String,String>();
                param.put("correo", correo);
                param.put("pass", pass);
                return param;
            }
        };
        colaDeSolicitudes.add(solicitud);

    }
    private void cargarModelo(String correo){
        Dialogo nuevo=new Dialogo(this.getContext());//vrear un cuadro de dialogo
        nuevo.mostrarDialogoProgress("Por favor espere","Conectando con el servidor");
        RequestQueue colaDeSolicitudes= VolleySingleton.getInstance(this.getContext()).getRequestQueue();
        StringRequest solicitud= new StringRequest(Request.Method.POST, API.DOC_BUSCAR_POR_CORREO,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        nuevo.cerrarDialogo();//apaga el cuadro de dialogo
                        nuevo.mostrarDialogoBoton("Aviso", response);
                        try {
                            //LEER AQUI EL CONTENIDO DE LA VARIABLE response
                            JSONObject obj=new JSONObject(response);
                            JSONArray array = obj.getJSONArray("msg");//
                            JSONArray reg0=array.getJSONArray(0);
                            MDocente modelo=new MDocente();
                            modelo.setId_docente(reg0.getInt(0));
                            modelo.setNumero(reg0.getString(1));
                            modelo.setNombre(reg0.getString(2));
                            modelo.setApp(reg0.getString(3));
                            modelo.setApm(reg0.getString(4));
                            modelo.setCorreo(reg0.getString(5));
                            modelo.setEstado(reg0.getInt(6));
                            nuevo.mostrarDialogoBoton("Nombre",modelo.toString());



                        }catch (Exception ex){
                            //DETECTA ERRORES EN LA LECTURA DEL ARCHIVO JSON
                            nuevo.mostrarDialogoBoton("Error","Error de formato "+ex.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                nuevo.cerrarDialogo();
                nuevo.mostrarDialogoBoton("No se puedo conectar","Verifique su conexion a Internet");

            }
        }){
            @Override
            protected Map<String, String> getParams(){
                Map<String, String> param=new HashMap<String,String>();
                param.put("correo", correo);
                return param;
            }
        };
        colaDeSolicitudes.add(solicitud);

    }
}