package com.example.yerbamate.ui.controladores;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.yerbamate.R;
import com.example.yerbamate.data.repository.ResultadoLogin;
import com.example.yerbamate.ui.viewmodels.EstadoPantalla;
import com.example.yerbamate.ui.viewmodels.LoginViewModel;
import com.example.yerbamate.ui.viewmodels.ViewModelFactory;


public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private EditText editUsuario, editContrasena;
    private Button btnIngresar;
    private ProgressBar progressLogin;

    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editUsuario = findViewById(R.id.usuario);
        editContrasena = findViewById(R.id.contraseña);
        btnIngresar = findViewById(R.id.btnIngresar);
        progressLogin = findViewById(R.id.progressLogin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(LoginViewModel.class);

        observarViewModel();

        btnIngresar.setOnClickListener(v -> viewModel.ingresar(
                editUsuario.getText().toString(),
                editContrasena.getText().toString()));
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
            progressLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
            btnIngresar.setEnabled(!cargando);
            editUsuario.setEnabled(!cargando);
            editContrasena.setEnabled(!cargando);
        });

        viewModel.getError().observe(this, error -> {
            if (error == null) {
                return;
            }
            Log.w(TAG, "Ingreso con error: " + error);
            Toast.makeText(this, textoDeError(error), Toast.LENGTH_SHORT).show();
            viewModel.reiniciar();
        });


        viewModel.getResultado().observe(this, resultado -> {
            if (resultado == null) {
                return;
            }
            int mensaje = resultado.getTipo() == ResultadoLogin.Tipo.CUENTA_CREADA
                    ? R.string.login_cuenta_creada
                    : R.string.login_bienvenido_de_nuevo;
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            irAHome(resultado.getUsuarioId());
        });
    }

    private int textoDeError(LoginViewModel.ErrorLogin error) {
        switch (error) {
            case CAMPOS_VACIOS:
                return R.string.error_campos_vacios;
            case CONTRASENA_INCORRECTA:
                return R.string.login_contrasena_incorrecta;
            default:
                return R.string.error_generico;
        }
    }

    private void irAHome(int usuarioId) {
        Log.d(TAG, "Sesión iniciada. usuarioId=" + usuarioId);

        SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("usuario_id", usuarioId);
        editor.apply();

        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

}   