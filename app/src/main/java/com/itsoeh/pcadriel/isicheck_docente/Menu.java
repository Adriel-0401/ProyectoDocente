package com.itsoeh.pcadriel.isicheck_docente;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;
import com.itsoeh.pcadriel.isicheck_docente.conexion.VolleySingleton;
import com.itsoeh.pcadriel.isicheck_docente.modelo.MDocente;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

// --- Imports de Volley, Gson, SharedPreferences, y Modelo OMITIDOS ---

public class Menu extends Fragment {

    // --- Variables de UI ---
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private ActionBarDrawerToggle toggle;
    private NavController controlDeNavegacion;

    private TextView txtDocente;
    private TextView txtCorreo;
    private  Bundle paquete;
    private SharedPreferences prefs;

    // --- Variables del Header OMITIDAS ---
    // private TextView txtNombreHeader;
    // private TextView txtMatriculaHeader;

    // --- Variables de datos OMITIDAS ---
    // private Bundle paquete;
    // private SharedPreferences prefs;

    // TODO: Rename parameter arguments, choose names that match
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    public Menu() { /* Required empty public constructor */ }

    public static Menu newInstance(String param1, String param2) {
        Menu fragment = new Menu();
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
        // Inflar el layout
        View v = inflater.inflate(R.layout.fragment_menu, container, false);
        // Configurar todo el DrawerLayout (toolbar, listener, etc.)
        this.cargaMenuLateral(v);
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vincularComponentes(view);
        escuchadores(view);
        String correo = this.leerCorreoDesdeShareP(view);
        this.cargarUsuarioDesdeBD(correo);
    }

    private String leerCorreoDesdeShareP(View view){
        view.getContext();
        prefs = requireActivity().getSharedPreferences("MisPreferencias", Context.MODE_PRIVATE);
        String correo = prefs.getString("correo", "");
        return correo;
    }


    private void vincularComponentes(View view) {
        controlDeNavegacion = Navigation.findNavController(view);
        paquete = getArguments();
        // --- vinculación de 'paquete' OMITIDA ---
    }

    /**
     * Asigna listeners (si los hubiera fuera del drawer)
     */
    private void escuchadores(View view) {

    }


    private void cargarUsuarioDesdeBD(String correo){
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
                            JSONObject reg0 = new JSONObject(array.getString(0));

                            MDocente modelo = new MDocente();
                            modelo.setId_docente(reg0.getInt("id_docente"));
                            modelo.setNumero(reg0.getString("numero"));
                            modelo.setNombre(reg0.getString("nombre"));
                            modelo.setApp(reg0.getString("app"));
                            modelo.setApm(reg0.getString("apm"));
                            modelo.setCorreo(reg0.getString("correo"));
                            modelo.setEstado(reg0.getInt("estado"));
                            modelo.setGenero(reg0.getInt("genero"));
                            modelo.setGrado(reg0.getInt("grado"));

                            txtDocente.setText(modelo.getNombre() + " " + modelo.getApp() + " " + modelo.getApm());
                            txtCorreo.setText(modelo.getCorreo());

                            guardaObjetoEnSharedP(modelo);

                            // ✅ SOLUCIÓN RÁPIDA - AGREGAR ESTAS 5 LÍNEAS
                            SharedPreferences prefsMisClases = requireActivity().getSharedPreferences("preferencias", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefsMisClases.edit();
                            editor.putInt("id_docente", modelo.getId_docente());
                            editor.apply();
                            Log.d("DEBUG_MENU", "✅ ID Docente guardado en 'preferencias': " + modelo.getId_docente());
                            // ✅ FIN DE LA SOLUCIÓN

                        } catch (Exception ex) {
                            nuevo.mostrarDialogoBoton("Error", "Error de formato " + ex.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                nuevo.cerrarDialogo();
                nuevo.mostrarDialogoBoton("No se puedo conectar", "Verifique su conexion a Internet");
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> param = new HashMap<String, String>();
                param.put("correo", correo);
                return param;
            }
        };
        colaDeSolicitudes.add(solicitud);
    }
    private void guardaObjetoEnSharedP(MDocente modelo){
        prefs = requireActivity().getSharedPreferences("MisPreferencias", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String usuario = gson.toJson(modelo);
        editor.putString("usuario", usuario);
        editor.apply();
    }

    /**
     * Configura toda la lógica del NavigationDrawer (Toolbar, Header y Listeners)
     */
    private void cargaMenuLateral(View view) {
        // Vincular componentes del Drawer
        drawerLayout = view.findViewById(R.id.drawer_menulayout);
        navigationView = view.findViewById(R.id.menu_navview);
        toolbar = view.findViewById(R.id.menu_toolbar);

        View encabezado = navigationView.getHeaderView(0);
        txtDocente = encabezado.findViewById(R.id.encabezado_txtnombreusuario);
        txtCorreo = encabezado.findViewById(R.id.encabezado_txtcorreo);

        // Configurar el Toolbar
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(toolbar);
            toggle = new ActionBarDrawerToggle(
                    activity, drawerLayout, toolbar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close
            );
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }

        // Listener para las opciones del menú (usando lambda)
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.lateral_opcion1) {

                String correo = this.leerCorreoDesdeShareP(view);
                Log.d("DEBUG_MENU", "Correo a pasar a Perfil: " + correo);

                Bundle bundle = new Bundle();
                bundle.putString("correo", correo);


                controlDeNavegacion.navigate(R.id.action_menu_to_perfil, bundle);
                Log.d("DEBUG_MENU", "Navegación completada con argumentos");

            } else if (id == R.id.latelal_opcion2) {

                controlDeNavegacion.navigate(R.id.action_menu_to_misClases);

            } else if (id == R.id.lateral_opcion4) {
                String correo = this.leerCorreoDesdeShareP(view);
                Log.d("DEBUG_MENU", "Correo a pasar: " + correo);

                Bundle bundle = new Bundle();
                bundle.putString("correo", correo);
                controlDeNavegacion.navigate(R.id.action_menu_to_ajustes, bundle);
            } else if (id == R.id.lateral_opcion5) {
                // Salir -> Login
                controlDeNavegacion.navigate(R.id.action_menu_to_login);
            }


            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }
}