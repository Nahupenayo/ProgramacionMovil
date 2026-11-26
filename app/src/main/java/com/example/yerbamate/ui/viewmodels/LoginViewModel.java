package com.example.yerbamate.ui.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.yerbamate.data.repository.RepositoryCallback;
import com.example.yerbamate.data.repository.ResultadoLogin;
import com.example.yerbamate.data.repository.UsuarioRepository;

public class LoginViewModel extends ViewModel {

    private static final String TAG = "LoginViewModel";


    public enum ErrorLogin {
        CAMPOS_VACIOS,
        CONTRASENA_INCORRECTA,
        FALLO_INTERNO
    }

    private final UsuarioRepository repository;


    private final MutableLiveData<EstadoPantalla> estado = new MutableLiveData<>(EstadoPantalla.ESPERANDO);
    private final MutableLiveData<ErrorLogin> error = new MutableLiveData<>();
    private final MutableLiveData<ResultadoLogin> resultado = new MutableLiveData<>();

    public LoginViewModel(UsuarioRepository repository) {
        this.repository = repository;
    }


    public LiveData<EstadoPantalla> getEstado() {
        return estado;
    }

    public LiveData<ErrorLogin> getError() {
        return error;
    }

    public LiveData<ResultadoLogin> getResultado() {
        return resultado;
    }

    public void ingresar(String correoIngresado, String contrasenaIngresada) {


        if (estado.getValue() == EstadoPantalla.CARGANDO) {
            Log.w(TAG, "Ingreso ignorado: ya hay uno en curso");
            return;
        }


        String correo = correoIngresado == null ? "" : correoIngresado.trim();
        String contrasena = contrasenaIngresada == null ? "" : contrasenaIngresada.trim();

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Log.w(TAG, "Intento de ingreso con campos vacíos");
            error.setValue(ErrorLogin.CAMPOS_VACIOS);
            estado.setValue(EstadoPantalla.ERROR);
            return;
        }


        estado.setValue(EstadoPantalla.CARGANDO);

        repository.ingresar(correo, contrasena, new RepositoryCallback<ResultadoLogin>() {


            @Override
            public void onExito(ResultadoLogin res) {
                if (res.getTipo() == ResultadoLogin.Tipo.CONTRASENA_INCORRECTA) {
                    error.postValue(ErrorLogin.CONTRASENA_INCORRECTA);
                    estado.postValue(EstadoPantalla.ERROR);
                } else {
                    Log.i(TAG, "Ingreso exitoso: " + res.getTipo());
                    resultado.postValue(res);
                    estado.postValue(EstadoPantalla.EXITO);
                }
            }

            @Override
            public void onError(String mensaje) {
                Log.e(TAG, "Fallo el ingreso: " + mensaje);
                error.postValue(ErrorLogin.FALLO_INTERNO);
                estado.postValue(EstadoPantalla.ERROR);
            }
        });
    }


    public void reiniciar() {
        error.setValue(null);
        resultado.setValue(null);
        estado.setValue(EstadoPantalla.ESPERANDO);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.i(TAG, "el ViewModel se está destruyendo/apagando el hilo");
        repository.cerrar();
    }
}