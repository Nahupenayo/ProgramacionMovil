package com.example.yerbamate.ui.controladores;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.yerbamate.R;
import com.example.yerbamate.ui.viewmodels.DatosPedido;
import com.example.yerbamate.ui.viewmodels.EstadoPantalla;
import com.example.yerbamate.ui.viewmodels.HomeViewModel;
import com.example.yerbamate.ui.viewmodels.ViewModelFactory;


public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    private EditText editApellido, editCantidad;
    private Spinner spinnerMarca;
    private RadioGroup radioTamano, radioEntrega, radioFormaPago;
    private Button btnConfirmar, btnVerPedidos;
    private ProgressBar progressPedido;

    private HomeViewModel viewModel;
    private int usuarioId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        usuarioId = preferences.getInt("usuario_id", -1);

        if (usuarioId == -1) {
            Toast.makeText(this, R.string.error_usuario_no_encontrado, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editApellido = findViewById(R.id.apellido);
        editCantidad = findViewById(R.id.cantidad);
        spinnerMarca = findViewById(R.id.spinnerMarca);
        radioTamano = findViewById(R.id.tamaño);
        radioEntrega = findViewById(R.id.entrega);
        radioFormaPago = findViewById(R.id.formPago);
        btnConfirmar = findViewById(R.id.btnConfirmar);
        btnVerPedidos = findViewById(R.id.btnVerPedidos);
        progressPedido = findViewById(R.id.progressPedido);

        String[] marcas = getResources().getStringArray(R.array.marcas_yerba);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, marcas);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerMarca.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(HomeViewModel.class);

        observarViewModel();

        btnConfirmar.setOnClickListener(v -> viewModel.confirmarPedido(usuarioId, leerFormulario()));

        btnVerPedidos.setOnClickListener(v -> irAHistorialPedidos());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: la pantalla se hace visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: la pantalla está lista para interactuar");
    }

    @Override
    protected void onPause() {
        Log.d(TAG, "onPause: la pantalla pierde el foco");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(TAG, "onStop: la pantalla ya no se ve");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: la pantalla se destruye");
        super.onDestroy();
    }

    private void observarViewModel() {

        viewModel.getEstado().observe(this, estado -> {
            boolean cargando = estado == EstadoPantalla.CARGANDO;
            progressPedido.setVisibility(cargando ? View.VISIBLE : View.GONE);
            btnConfirmar.setEnabled(!cargando);
        });

        viewModel.getError().observe(this, error -> {
            if (error == null) {
                return;
            }
            Log.w(TAG, "Pedido con error: " + error);
            mostrarError(error);
            viewModel.reiniciar();
        });

        viewModel.getTotalConfirmado().observe(this, total -> {
            if (total == null) {
                return;
            }
            Toast.makeText(this, getString(R.string.home_pedido_confirmado, total), Toast.LENGTH_LONG).show();
            limpiarFormulario();
            viewModel.reiniciar();
        });
    }

    private void mostrarError(HomeViewModel.ErrorPedido error) {
        switch (error) {
            case CAMPOS_VACIOS:
                Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
                break;
            case CANTIDAD_INVALIDA:
                editCantidad.setError(getString(R.string.home_error_cantidad_invalida));
                break;
            case CANTIDAD_CERO:
                editCantidad.setError(getString(R.string.home_error_cantidad_cero));
                break;
            case SELECCION_INCOMPLETA:
                Toast.makeText(this, R.string.home_error_seleccion, Toast.LENGTH_SHORT).show();
                break;
            default:
                Toast.makeText(this, R.string.home_error_guardar, Toast.LENGTH_SHORT).show();
        }
    }

    private DatosPedido leerFormulario() {
        return new DatosPedido(
                editApellido.getText().toString(),
                spinnerMarca.getSelectedItem().toString(),
                editCantidad.getText().toString(),
                textoSeleccionado(radioTamano),
                radioTamano.getCheckedRadioButtonId() == R.id.pesoMedioKg,
                textoSeleccionado(radioEntrega),
                textoSeleccionado(radioFormaPago));
    }

    private String textoSeleccionado(RadioGroup grupo) {
        int id = grupo.getCheckedRadioButtonId();
        if (id == -1) {
            return null;
        }
        RadioButton boton = findViewById(id);
        return boton != null ? boton.getText().toString() : null;
    }

    private void limpiarFormulario() {
        editApellido.setText("");
        editCantidad.setText("");
        spinnerMarca.setSelection(0);
        radioTamano.check(R.id.peso1kg);
        radioEntrega.check(R.id.takeaway);
        radioFormaPago.check(R.id.efectivo);
    }

    private void irAHistorialPedidos() {
        Intent intent = new Intent(HomeActivity.this, HistorialActivity.class);
        startActivity(intent);
    }
}