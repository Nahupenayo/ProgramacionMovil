package com.example.yerbamate.ui.viewmodels;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.yerbamate.data.repository.CompraRepository;
import com.example.yerbamate.data.repository.UsuarioRepository;


public class ViewModelFactory implements ViewModelProvider.Factory {

    private final Context contextoApp;

    public ViewModelFactory(Context context) {
        this.contextoApp = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            return (T) new LoginViewModel(new UsuarioRepository(contextoApp));
        }
        if (modelClass.isAssignableFrom(HomeViewModel.class)) {
            return (T) new HomeViewModel(new CompraRepository(contextoApp));
        }
        if (modelClass.isAssignableFrom(HistorialViewModel.class)) {
            return (T) new HistorialViewModel(new CompraRepository(contextoApp));
        }
        throw new IllegalArgumentException("ViewModel desconocido: " + modelClass.getName());
    }
}