package com.example.yerbamate.ui.controladores;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.yerbamate.R;
import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.ui.adaptadores.PedidoAdaptador;
import com.example.yerbamate.ui.viewmodels.EstadoPantalla;
import com.example.yerbamate.ui.viewmodels.HistorialViewModel;
import com.example.yerbamate.ui.viewmodels.ViewModelFactory;


public class HistorialActivity extends AppCompatActivity implements PedidoAdaptador.OnPedidoAccionListener {

    private static final String TAG = "HistorialActivity";

    private RecyclerView recyclerPedidos;
    private Button btnTodos, btnPendientes, btnEntregados, btnVolver, btnNube;
    private ProgressBar progressHistorial;
    private PedidoAdaptador adapter;

    private HistorialViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int usuarioId = preferences.getInt("usuario_id", -1);

        if (usuarioId == -1) {
            Toast.makeText(this, R.string.error_usuario_no_encontrado, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerPedidos = findViewById(R.id.recyclerPedidos);
        btnTodos = findViewById(R.id.btnTodos);
        btnPendientes = findViewById(R.id.btnPendientes);
        btnEntregados = findViewById(R.id.btnEntregados);
        btnVolver = findViewById(R.id.btnVolver);
        btnNube = findViewById(R.id.btnNube);
        progressHistorial = findViewById(R.id.progressHistorial);

        recyclerPedidos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoAdaptador(this, this);
        recyclerPedidos.setAdapter(adapter);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(this)).get(HistorialViewModel.class);

        observarViewModel();


        viewModel.iniciar(usuarioId);

        btnTodos.setOnClickListener(v -> viewModel.cargar(HistorialViewModel.Filtro.TODOS));
        btnPendientes.setOnClickListener(v -> viewModel.cargar(HistorialViewModel.Filtro.PENDIENTES));
        btnEntregados.setOnClickListener(v -> viewModel.cargar(HistorialViewModel.Filtro.ENTREGADOS));
        btnVolver.setOnClickListener(v -> finish());
        btnNube.setOnClickListener(v -> viewModel.consultarNube());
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
            progressHistorial.setVisibility(cargando ? View.VISIBLE : View.GONE);
            btnTodos.setEnabled(!cargando);
            btnPendientes.setEnabled(!cargando);
            btnEntregados.setEnabled(!cargando);
            btnNube.setEnabled(!cargando);
        });

        viewModel.getPedidos().observe(this, lista -> {
            if (lista != null) {
                adapter.actualizarLista(lista);
            }
        });

        viewModel.getAviso().observe(this, aviso -> {
            if (aviso == null) {
                return;
            }
            Log.d(TAG, "Aviso: " + aviso.getTipo());
            Toast.makeText(this, textoDeAviso(aviso), Toast.LENGTH_SHORT).show();
            viewModel.avisoMostrado();
        });
    }

    private String textoDeAviso(HistorialViewModel.Aviso aviso) {
        switch (aviso.getTipo()) {
            case LISTA_VACIA:
                return getString(R.string.historial_sin_pedidos);
            case ESTADO_ACTUALIZADO:
                return getString(R.string.estado_actualizado, aviso.getDato());
            case PEDIDO_ELIMINADO:
                return getString(R.string.pedido_eliminado);
            case ERROR_ACTUALIZAR:
                return getString(R.string.error_actualizar_estado);
            case ERROR_ELIMINAR:
                return getString(R.string.error_eliminar_pedido);
            case NUBE_CONSULTADA:
                return getString(R.string.nube_pedidos_respaldados, aviso.getDato());
            case ERROR_NUBE:
                return getString(R.string.error_nube);
            default:
                return getString(R.string.error_generico);
        }
    }

    @Override
    public void onCambiarEstado(Compra pedido) {

        String[] opciones = {Compra.ESTADO_PENDIENTE, Compra.ESTADO_ENTREGADO, Compra.ESTADO_CANCELADO};

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogo_estado_titulo)
                .setItems(opciones, (dialog, which) -> viewModel.cambiarEstado(pedido.getId(), opciones[which]))
                .show();
    }

    @Override
    public void onEliminar(Compra pedido) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogo_eliminar_titulo)
                .setMessage(R.string.dialogo_eliminar_mensaje)
                .setPositiveButton(R.string.accion_eliminar, (dialog, which) -> viewModel.eliminar(pedido.getId()))
                .setNegativeButton(R.string.accion_cancelar, null)
                .show();
    }
}