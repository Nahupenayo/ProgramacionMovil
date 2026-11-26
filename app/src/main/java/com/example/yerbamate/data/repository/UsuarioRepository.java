package com.example.yerbamate.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.yerbamate.data.local.dao.UsuarioDao;
import com.example.yerbamate.data.local.database.AppDatabase;
import com.example.yerbamate.data.modelos.Usuario;
import com.example.yerbamate.utils.PasswordUtils;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class UsuarioRepository {

    private static final String TAG = "UsuarioRepository";

    private final UsuarioDao usuarioDao;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UsuarioRepository(Context context) {
        this(AppDatabase.getInstance(context).usuarioDao());
    }


    public UsuarioRepository(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }


    public void ingresar(String correo, String contrasena, RepositoryCallback<ResultadoLogin> callback) {
        ejecutar(() -> {
            Usuario existente = usuarioDao.buscarPorCorreo(correo);

            if (existente != null) {
                if (PasswordUtils.verificar(contrasena, existente.getContrasena())) {
                    return new ResultadoLogin(ResultadoLogin.Tipo.LOGIN_OK, existente.getId());
                }
                return new ResultadoLogin(ResultadoLogin.Tipo.CONTRASENA_INCORRECTA, 0);
            }

            Usuario nuevo = new Usuario(correo, PasswordUtils.hashear(contrasena));
            long id = usuarioDao.insertar(nuevo);
            if (id == -1) {
                throw new IllegalStateException("El insert del usuario devolvió -1: " + correo);
            }
            return new ResultadoLogin(ResultadoLogin.Tipo.CUENTA_CREADA, (int) id);
        }, callback);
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