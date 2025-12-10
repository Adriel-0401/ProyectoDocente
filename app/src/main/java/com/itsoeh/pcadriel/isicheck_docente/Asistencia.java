package com.itsoeh.pcadriel.isicheck_docente;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.itsoeh.pcadriel.isicheck_docente.conexion.API;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Asistencia extends Fragment {

    private TextView tvNombreGrupo, tvClaveGrupo, tvPeriodo;
    private BarChart barChart;
    private Button btnActualizar;

    private String claveGrupo, nombreGrupo, periodo, nombreMateria;
    private int idGrupo;

    private RequestQueue requestQueue;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_asistencia, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requestQueue = Volley.newRequestQueue(requireContext());
        vincularComponentes(view);
        obtenerDatosBundle();
        llenarEncabezado();
        configurarGrafica();
        cargarEstadisticasDesdeAPI();
        configurarListeners();
    }

    private void vincularComponentes(View view) {
        tvNombreGrupo = view.findViewById(R.id.tvNombreGrupo);
        tvClaveGrupo = view.findViewById(R.id.tvClaveGrupo);
        tvPeriodo = view.findViewById(R.id.tvPeriodo);
        barChart = view.findViewById(R.id.barChart);
        btnActualizar = view.findViewById(R.id.buttonAsistencias);
    }

    private void obtenerDatosBundle() {
        Bundle args = getArguments();
        if (args != null) {
            idGrupo = args.getInt("id_gruppo", 0);
            claveGrupo = args.getString("clave", "");
            nombreGrupo = args.getString("nombre_grupo", "");
            periodo = args.getString("periodo", "");
            nombreMateria = args.getString("nombre_materia", "");

            if (nombreMateria.isEmpty()) {
                nombreMateria = args.getString("Asignatura", "");
            }
        }
    }

    private void llenarEncabezado() {
        String titulo = !nombreMateria.isEmpty() ? nombreMateria : nombreGrupo;
        tvNombreGrupo.setText(titulo);
        tvClaveGrupo.setText("🔑 " + claveGrupo);
        tvPeriodo.setText("📅 " + periodo);
    }

    private void configurarGrafica() {
        barChart.setDrawBarShadow(false);
        barChart.setDrawValueAboveBar(true);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(250);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.WHITE);

        // ORDEN EXACTO: Asistencia, Permiso, Falta, Justificación
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{
                "", "Asistencia", "Permiso", "Falta", "Justificación"
                // Índice 0: "" (vacío)
                // Índice 1: "Asistencia"
                // Índice 2: "Permiso"
                // Índice 3: "Falta"
                // Índice 4: "Justificación"
        }));

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGranularity(1f);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setTextColor(Color.WHITE);
        leftAxis.setGridColor(Color.parseColor("#444444"));

        barChart.getAxisRight().setEnabled(false);

        Legend legend = barChart.getLegend();
        legend.setEnabled(true);
        legend.setTextColor(Color.WHITE);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
    }

    private void cargarEstadisticasDesdeAPI() {
        if (claveGrupo == null || claveGrupo.isEmpty()) {
            Toast.makeText(getContext(), "No hay clave de grupo", Toast.LENGTH_SHORT).show();
            mostrarGraficaConCeros();
            return;
        }

        Log.d("Asistencia", "Consultando pase para grupo: " + claveGrupo);

        String url = API.URL + "apiD.php?api=graficarGrupo";

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Asistencia", "Respuesta API: " + response);

                        try {
                            JSONObject jsonResponse = new JSONObject(response);

                            if (jsonResponse.has("data")) {
                                JSONObject data = jsonResponse.getJSONObject("data");

                                // EXTRAER LOS DATOS DIRECTAMENTE
                                int asistencia = data.getInt("asistencia");
                                int permiso = data.getInt("permiso");
                                int falta = data.getInt("falta");
                                int justificacion = data.getInt("justificacion");
                                int total = data.getInt("total");

                                Log.d("Asistencia", "Datos extraídos:");
                                Log.d("Asistencia", "  Asistencia: " + asistencia);
                                Log.d("Asistencia", "  Permiso: " + permiso);
                                Log.d("Asistencia", "  Falta: " + falta);
                                Log.d("Asistencia", "  Justificación: " + justificacion);
                                Log.d("Asistencia", "  Total: " + total);

                                // MOSTRAR EN GRÁFICA SI HAY DATOS
                                if (total > 0) {
                                    mostrarDatosEnGrafica(asistencia, permiso, falta, justificacion, total);

                                    String mensaje = String.format(
                                            "Pase de lista cargado");
                                    Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();

                                } else {
                                    // Si total es 0 pero hay datos individuales (caso extraño)
                                    int sumaIndividual = asistencia + permiso + falta + justificacion;
                                    if (sumaIndividual > 0) {
                                        mostrarDatosEnGrafica(asistencia, permiso, falta, justificacion, sumaIndividual);
                                        Toast.makeText(getContext(),
                                                "Datos cargados (total calculado)\n" +
                                                        "A:" + asistencia + " P:" + permiso +
                                                        " F:" + falta + " J:" + justificacion,
                                                Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(getContext(), "No hay registros de asistencia", Toast.LENGTH_SHORT).show();
                                        mostrarGraficaConCeros();
                                    }
                                }
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Error en respuesta", Toast.LENGTH_SHORT).show();
                            mostrarGraficaConCeros();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                        mostrarGraficaConCeros();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("clave", claveGrupo);
                return params;
            }
        };

        requestQueue.add(request);
    }

    // MÉTODO CORREGIDO: Orden EXACTO solicitado
    private void mostrarDatosEnGrafica(int asistencia, int permiso, int falta, int justificacion, int total) {
        Log.d("Asistencia", "Mostrando gráfica - A:" + asistencia + " P:" + permiso + " F:" + falta + " J:" + justificacion);

        ArrayList<BarEntry> entries = new ArrayList<>();

        // ORDEN EXACTO: Índice 1=Asistencia, 2=Permiso, 3=Falta, 4=Justificación
        entries.add(new BarEntry(1, asistencia));          // Asistencia (índice 1)
        entries.add(new BarEntry(2, permiso));             // Permiso (índice 2)
        entries.add(new BarEntry(3, falta));               // Falta (índice 3)
        entries.add(new BarEntry(4, justificacion));       // Justificación (índice 4)

        BarDataSet dataSet = new BarDataSet(entries, "Pase de Lista");

        // COLORES en el mismo orden
        dataSet.setColors(new int[]{
                Color.parseColor("#4CAF50"),  // Verde - Asistencia
                Color.parseColor("#FF9800"),  // Naranja - Permiso
                Color.parseColor("#F44336"),  // Rojo - Falta
                Color.parseColor("#2196F3")   // Azul - Justificación
        });

        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.invalidate();

        // Mostrar información
        String descripcion = String.format("Total: %d registros", total);
        barChart.getDescription().setText(descripcion);
        barChart.getDescription().setTextColor(Color.WHITE);
        barChart.getDescription().setEnabled(true);
    }

    private void mostrarGraficaConCeros() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(1, 0));  // Asistencia
        entries.add(new BarEntry(2, 0));  // Permiso
        entries.add(new BarEntry(3, 0));  // Falta
        entries.add(new BarEntry(4, 0));  // Justificación

        BarDataSet dataSet = new BarDataSet(entries, "Sin pase de lista");
        dataSet.setColors(new int[]{
                Color.parseColor("#666666"),  // Gris para todos cuando no hay datos
                Color.parseColor("#666666"),
                Color.parseColor("#666666"),
                Color.parseColor("#666666")
        });
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.invalidate();

        barChart.getDescription().setText("Sin datos");
        barChart.getDescription().setTextColor(Color.WHITE);
        barChart.getDescription().setEnabled(true);
    }

    private void configurarListeners() {
        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "Actualizando pase de lista...", Toast.LENGTH_SHORT).show();
                cargarEstadisticasDesdeAPI();
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}