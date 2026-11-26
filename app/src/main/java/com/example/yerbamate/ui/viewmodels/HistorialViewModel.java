package com.example.yerbamate.ui.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.data.repository.CompraRepository;
import com.example.yerbamate.data.repository.RepositoryCallback;

import java.util.List;


public class HistorialViewModel extends ViewModel {

    private static final String TAG = "HistorialViewModel";


    public enum Filtro {
        TODOS(null),
        PENDIENTES(Compra.ESTADO_PENDIENTE),
        ENTREGADOS(Compra.ESTADO_ENTREGADO);

        private final String estado;

        Filtro(String estado) {
            this.estado = estado;
        }
    }


    public static class Aviso {

        public enum Tipo {
            LISTA_VACIA,
            ESTADO_ACTUALIZADO,
            PEDIDO_ELIMINADO,
            ERROR_CARGAR,
            ERROR_ACTUALIZAR,
            ERROR_ELIMINAR,
            NUBE_CONSULTADA,
            ERROR_NUBE
        }

        private final Tipo tipo;
        private final String dato;

        public Aviso(Tipo tipo, String dato) {
            this.tipo = tipo;
            this.dato = dato;
        }

        public Tipo getTipo() {
            return tipo;
        }

        public String getDato() {
            return dato;
        }
    }

    private final CompraRepository repository;

    private final MutableLiveData<EstadoPantalla> estado = new MutableLiveData<>(EstadoPantalla.ESPERANDO);
    private final MutableLiveData<List<Compra>> pedidos = new MutableLiveData<>();
    private final MutableLiveData<Aviso> aviso = new MutableLiveData<>();

    private int usuarioId = -1;

    private volatile Filtro filtroActual = Filtro.TODOS;

    public HistorialViewModel(CompraRepository repository) {
        this.repository = repository;
    }

    public LiveData<EstadoPantalla> getEstado() {
        return estado;
    }

    public LiveData<List<Compra>> getPedidos() {
        return pedidos;
    }

    public LiveData<Aviso> getAviso() {
        return aviso;
    }
    public void iniciar(int usuarioId) {
        this.usuarioId = usuarioId;
        if (pedidos.getValue() == null && estado.getValue() != EstadoPantalla.CARGANDO) {
            cargar(Filtro.TODOS);
        }
    }

    public void cargar(Filtro filtro) {
        if (!puedeTrabajar()) {
            return;
        }
        filtroActual = filtro;
        estado.setValue(EstadoPantalla.CARGANDO);
        pedirLista(true);
    }

    public void cambiarEstado(int compraId, String nuevoEstado) {
        if (!puedeTrabajar()) {
            return;
        }
        estado.setValue(EstadoPantalla.CARGANDO);

        repository.actualizarEstado(compraId, nuevoEstado, new RepositoryCallback<Integer>() {

            @Override
            public void onExito(Integer filas) {
                aviso.postValue(new Aviso(Aviso.Tipo.ESTADO_ACTUALIZADO, nuevoEstado));
                pedirLista(false);
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "No se pudo cambiar el estado de la compra " + compraId + ": " + mensaje);
                aviso.postValue(new Aviso(Aviso.Tipo.ERROR_ACTUALIZAR, null));
                estado.postValue(EstadoPantalla.ERROR);
            }
        });
    }

    public void eliminar(int compraId) {
        if (!puedeTrabajar()) {
            return;
        }
        estado.setValue(EstadoPantalla.CARGANDO);

        repository.eliminarCompra(compraId, new RepositoryCallback<Integer>() {

            @Override
            public void onExito(Integer filas) {
                aviso.postValue(new Aviso(Aviso.Tipo.PEDIDO_ELIMINADO, null));
                pedirLista(false);
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "No se pudo eliminar la compra " + compraId + ": " + mensaje);
                aviso.postValue(new Aviso(Aviso.Tipo.ERROR_ELIMINAR, null));
                estado.postValue(EstadoPantalla.ERROR);
            }
        });
    }


    public void consultarNube() {
        if (!puedeTrabajar()) {
            return;
        }
        estado.setValue(EstadoPantalla.CARGANDO);

        repository.contarPedidosEnNube(usuarioId, new RepositoryCallback<Integer>() {


            @Override
            public void onExito(Integer cantidad) {
                aviso.postValue(new Aviso(Aviso.Tipo.NUBE_CONSULTADA, String.valueOf(cantidad)));
                estado.postValue(EstadoPantalla.EXITO);
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "No se pudo consultar la nube: " + mensaje);
                aviso.postValue(new Aviso(Aviso.Tipo.ERROR_NUBE, null));
                estado.postValue(EstadoPantalla.ERROR);
            }
        });
    }


    public void avisoMostrado() {
        aviso.setValue(null);
    }

    private void pedirLista(boolean avisarSiVacia) {
        Filtro filtro = filtroActual;

        RepositoryCallback<List<Compra>> callback = new RepositoryCallback<List<Compra>>() {
            @Override
            public void onExito(List<Compra> lista) {
                pedidos.postValue(lista);
                if (avisarSiVacia && lista.isEmpty()) {
                    aviso.postValue(new Aviso(Aviso.Tipo.LISTA_VACIA, null));
                }
                estado.postValue(EstadoPantalla.EXITO);
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "No se pudo cargar la lista de pedidos: " + mensaje);
                aviso.postValue(new Aviso(Aviso.Tipo.ERROR_CARGAR, null));
                estado.postValue(EstadoPantalla.ERROR);
            }
        };

        if (filtro.estado == null) {
            repository.obtenerCompras(usuarioId, callback);
        } else {
            repository.obtenerComprasPorEstado(usuarioId, filtro.estado, callback);
        }
    }


    private boolean puedeTrabajar() {
        if (usuarioId == -1) {
            Log.e(TAG, "Se pidió una operación sin haber llamado a iniciar()");
            return false;
        }
        if (estado.getValue() == EstadoPantalla.CARGANDO) {
            Log.w(TAG, "Operación ignorada: ya hay una en curso");
            return false;
        }
        return true;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.i(TAG, "ViewModel destruido: apagando el hilo del repositorio");
        repository.cerrar();
    }
}