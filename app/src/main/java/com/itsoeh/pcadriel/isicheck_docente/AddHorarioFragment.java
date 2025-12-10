package com.itsoeh.pcadriel.isicheck_docente;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.Calendar;

public class AddHorarioFragment extends Fragment {

    // Views
    private Spinner spinnerDia;
    private EditText etInicio, etFin, etAula;
    private Button btnSeleccionarInicio, btnSeleccionarFin, btnGuardar;

    // ViewModel
    private HorarioViewModel viewModel;

    // Variables para time picker
    private int horaSeleccionada, minutoSeleccionado;
    private boolean esInicio = true;

    public AddHorarioFragment() {
        // Constructor vacío requerido
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflar el layout del fragment
        return inflater.inflate(R.layout.add_horario, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializar ViewModel (compartido con crear_clase)
        viewModel = new ViewModelProvider(requireActivity()).get(HorarioViewModel.class);

        // Inicializar vistas
        initViews(view);

        // Configurar spinner de días
        setupSpinnerDias();

        // Configurar botones
        setupButtons();

        // Configurar time pickers
        setupTimePickers();
    }

    private void initViews(View view) {
        spinnerDia = view.findViewById(R.id.spinner_dia);
        etInicio = view.findViewById(R.id.et_inicio);
        etFin = view.findViewById(R.id.et_fin);
        etAula = view.findViewById(R.id.et_aula);
        btnSeleccionarInicio = view.findViewById(R.id.btn_seleccionar_inicio);
        btnSeleccionarFin = view.findViewById(R.id.btn_seleccionar_fin);
        btnGuardar = view.findViewById(R.id.btn_guardar_horario);
    }

    private void setupSpinnerDias() {
        // Crear array de días
        String[] dias = {"Seleccione día", "Lunes", "Martes", "Miércoles",
                "Jueves", "Viernes", "Sábado", "Domingo"};

        // Crear adapter para el spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                dias
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Asignar adapter al spinner
        spinnerDia.setAdapter(adapter);
    }

    private void setupButtons() {
        // Botón Guardar
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarHorario();
            }
        });

        // Botón para volver atrás (opcional - si quieres un botón de cancelar)
        // Puedes agregar un ImageButton o manejar el back press
    }

    private void setupTimePickers() {
        // Botón para seleccionar hora de inicio
        btnSeleccionarInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                esInicio = true;
                mostrarTimePicker();
            }
        });

        // Botón para seleccionar hora de fin
        btnSeleccionarFin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                esInicio = false;
                mostrarTimePicker();
            }
        });

        // Hacer que los EditText no sean editables directamente (solo por time picker)
        etInicio.setFocusable(false);
        etInicio.setClickable(false);
        etFin.setFocusable(false);
        etFin.setClickable(false);

        // También se pueden hacer clickeables para abrir el time picker
        etInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                esInicio = true;
                mostrarTimePicker();
            }
        });

        etFin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                esInicio = false;
                mostrarTimePicker();
            }
        });
    }

    private void mostrarTimePicker() {
        // Obtener hora actual
        final Calendar calendar = Calendar.getInstance();
        int horaActual = calendar.get(Calendar.HOUR_OF_DAY);
        int minutoActual = calendar.get(Calendar.MINUTE);

        // Crear TimePickerDialog
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        // Guardar la hora seleccionada
                        horaSeleccionada = hourOfDay;
                        minutoSeleccionado = minute;

                        // Formatear la hora (00:00)
                        String horaFormateada = String.format("%02d:%02d", hourOfDay, minute);

                        // Asignar al EditText correspondiente
                        if (esInicio) {
                            etInicio.setText(horaFormateada);
                        } else {
                            etFin.setText(horaFormateada);
                        }
                    }
                },
                horaActual,
                minutoActual,
                true // Formato 24 horas
        );

        // Mostrar el diálogo
        timePickerDialog.show();
    }

    private void guardarHorario() {
        // Validar datos
        if (!validarDatos()) {
            return;
        }

        // Crear objeto Horario
        Horario nuevoHorario = new Horario(
                spinnerDia.getSelectedItem().toString(),
                etInicio.getText().toString(),
                etFin.getText().toString(),
                etAula.getText().toString()
        );

        // Agregar al ViewModel
        viewModel.agregarHorario(nuevoHorario);

        // Mostrar mensaje de éxito
        Toast.makeText(requireContext(), "Horario agregado", Toast.LENGTH_SHORT).show();

        // Regresar al fragment anterior (crear_clase)
        requireActivity().getSupportFragmentManager().popBackStack();
    }

    private boolean validarDatos() {
        // Validar que se seleccionó un día (posición 0 es "Seleccione día")
        if (spinnerDia.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), "Seleccione un día", Toast.LENGTH_SHORT).show();
            spinnerDia.requestFocus();
            return false;
        }

        // Validar hora de inicio
        if (etInicio.getText().toString().trim().isEmpty()) {
            Toast.makeText(requireContext(), "Seleccione la hora de inicio", Toast.LENGTH_SHORT).show();
            btnSeleccionarInicio.requestFocus();
            return false;
        }

        // Validar hora de fin
        if (etFin.getText().toString().trim().isEmpty()) {
            Toast.makeText(requireContext(), "Seleccione la hora de fin", Toast.LENGTH_SHORT).show();
            btnSeleccionarFin.requestFocus();
            return false;
        }

        // Validar aula
        if (etAula.getText().toString().trim().isEmpty()) {
            etAula.setError("Ingrese el aula");
            etAula.requestFocus();
            return false;
        }

        // Validar que la hora de inicio sea menor que la de fin
        String inicio = etInicio.getText().toString();
        String fin = etFin.getText().toString();

        if (inicio.compareTo(fin) >= 0) {
            Toast.makeText(requireContext(),
                    "La hora de inicio debe ser menor a la hora de fin",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validar que no haya superposición de horarios (opcional)
        if (haySuperposicionHorarios()) {
            Toast.makeText(requireContext(),
                    "Este horario se superpone con otro ya agregado",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private boolean haySuperposicionHorarios() {
        // Este método verifica si el nuevo horario se superpone con alguno existente
        // Puedes implementarlo según tus necesidades
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Limpiar referencias si es necesario
    }
}