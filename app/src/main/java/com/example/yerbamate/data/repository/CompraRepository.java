package com.example.yerbamate.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.yerbamate.data.local.dao.CompraDao;
import com.example.yerbamate.data.local.database.AppDatabase;
import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.data.remote.PedidoRemoteDataSource;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class CompraRepository {

    private static final String TAG = "CompraRepository";

    private final CompraDao compraDao;
    private final PedidoRemoteDataSource remoto;


    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CompraRepository(Context context) {
        this(AppDatabase.getInstance(context).compraDao(), new PedidoRemoteDataSource());
    }

    public CompraRepository(CompraDao compraDao, PedidoRemoteDataSource remoto) {
        this.compraDao = compraDao;
        this.remoto = remoto;
    }

    public void guardarCompra(Compra compra, RepositoryCallback<Long> callback) {
        ejecutar(() -> {
            long id = compraDao.insertar(compra);
            if (id == -1) {
                throw new IllegalStateException("El insert de la compra devolvió -1");
            }

            compra.setId((int) id);
            remoto.guardar(compra);
            return id;
        }, callback);
    }

    public void obtenerCompras(int usuarioId, RepositoryCallback<List<Compra>> callback) {
        ejecutar(() -> compraDao.obtenerPorUsuario(usuarioId), callback);
    }

    public void obtenerComprasPorEstado(int usuarioId, String estado, RepositoryCallback<List<Compra>> callback) {
        ejecutar(() -> compraDao.obtenerPorUsuarioYEstado(usuarioId, estado), callback);
    }

    public void actualizarEstado(int compraId, String nuevoEstado, RepositoryCallback<Integer> callback) {
        ejecutar(() -> {
            int filas = compraDao.actualizarEstado(compraId, nuevoEstado);
            if (filas == 0) {
                throw new IllegalStateException("No existe la compra con id " + compraId);
            }
            remoto.actualizarEstado(compraId, nuevoEstado);
            return filas;
        }, callback);
    }

    public void eliminarCompra(int compraId, RepositoryCallback<Integer> callback) {
        ejecutar(() -> {
            int filas = compraDao.eliminarPorId(compraId);
            if (filas == 0) {
                throw new IllegalStateException("No existe la compra con id " + compraId);
            }
            remoto.eliminar(compraId);
            return filas;
        }, callback);
    }


    public void contarPedidosEnNube(int usuarioId, RepositoryCallback<Integer> callback) {
        remoto.contarPedidos(usuarioId, callback);
    }


    public void cerrar() {
        try {
            executor.shutdownNow();
            Log.d(TAG, "Hilo del repositorio detenido");
        } catch (Exception e) {
            Log.e(TAG, "Error al detener el ExecutorService", e);
        }
    }

    private <T> void ejecutar(Callable<T> tarea, RepositoryCallback<T> callback) {
        executor.execute(() -> {
            T resultado;
            try {
                resultado = tarea.call();
            } catch (Exception e) {
                Log.e(TAG, "Error al acceder a la base de datos local", e);
                callback.onError(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
                return;
            }

            callback.onExito(resultado);
        });
    }
}