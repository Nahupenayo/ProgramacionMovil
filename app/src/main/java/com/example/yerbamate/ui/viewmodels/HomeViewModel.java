package com.example.yerbamate.ui.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.data.repository.CompraRepository;
import com.example.yerbamate.data.repository.RepositoryCallback;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class HomeViewModel extends ViewModel {

    private static final String TAG = "HomeViewModel";

    private static final double PRECIO_1_KG = 3500.0;
    private static final double PRECIO_MEDIO_KG = 1800.0;



    public enum ErrorPedido {
        CAMPOS_VACIOS,
        CANTIDAD_INVALIDA,
        CANTIDAD_CERO,
        SELECCION_INCOMPLETA,
        FALLO_INTERNO
    }

    private final CompraRepository repository;

    private final MutableLiveData<EstadoPantalla> estado = new MutableLiveData<>(EstadoPantalla.ESPERANDO);
    private final MutableLiveData<ErrorPedido> error = new MutableLiveData<>();
    private final MutableLiveData<Double> totalConfirmado = new MutableLiveData<>();

    public HomeViewModel(CompraRepository repository) {
        this.repository = repository;
    }

    public LiveData<EstadoPantalla> getEstado() {
        return estado;
    }

    public LiveData<ErrorPedido> getError() {
        return error;
    }

    public LiveData<Double> getTotalConfirmado() {
        return totalConfirmado;
    }

    public void confirmarPedido(int usuarioId, DatosPedido datos) {

        if (estado.getValue() == EstadoPantalla.CARGANDO) {
            Log.w(TAG, "Confirmación ignorada: ya hay un pedido en curso");
            return;
        }

        String apellido = limpiar(datos.getApellido());
        String cantidadTexto = limpiar(datos.getCantidad());

        if (apellido.isEmpty() || cantidadTexto.isEmpty()) {
            Log.w(TAG, "Intento de confirmar pedido con campos vacíos");
            fallar(ErrorPedido.CAMPOS_VACIOS);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadTexto);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Cantidad inválida: " + cantidadTexto, e);
            fallar(ErrorPedido.CANTIDAD_INVALIDA);
            return;
        }

        if (cantidad <= 0) {
            Log.w(TAG, "Cantidad menor o igual a cero: " + cantidad);
            fallar(ErrorPedido.CANTIDAD_CERO);
            return;
        }

        if (datos.getTamano() == null || datos.getEntrega() == null || datos.getFormaPago() == null) {
            Log.w(TAG, "Falta seleccionar tamaño, entrega o forma de pago");
            fallar(ErrorPedido.SELECCION_INCOMPLETA);
            return;
        }

        double precioBase = datos.isMedioKg() ? PRECIO_MEDIO_KG : PRECIO_1_KG;
        double precioTotal = precioBase * cantidad;

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String detalle = datos.getMarca() + " - " + datos.getTamano() + " - "
                + datos.getEntrega() + " - " + datos.getFormaPago();

        Compra compra = new Compra(usuarioId, detalle, cantidad, precioTotal, fecha, Compra.ESTADO_PENDIENTE);

        estado.setValue(EstadoPantalla.CARGANDO);

        repository.guardarCompra(compra, new RepositoryCallback<Long>() {


            @Override
            public void onExito(Long id) {
                Log.d(TAG, "Pedido guardado. id=" + id + ", total=" + precioTotal);
                totalConfirmado.postValue(precioTotal);
                estado.postValue(EstadoPantalla.EXITO);
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "No se pudo guardar el pedido del usuario " + usuarioId + ": " + mensaje);
                error.postValue(ErrorPedido.FALLO_INTERNO);
                estado.postValue(EstadoPantalla.ERROR);
            }
        });
    }


    public void reiniciar() {
        error.setValue(null);
        totalConfirmado.setValue(null);
        estado.setValue(EstadoPantalla.ESPERANDO);
    }

    private void fallar(ErrorPedido tipo) {
        error.setValue(tipo);
        estado.setValue(EstadoPantalla.ERROR);
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.i(TAG, "ViewModel destruido: apagando el hilo del repositorio");
        repository.cerrar();
    }
}