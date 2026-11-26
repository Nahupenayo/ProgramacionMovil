package com.example.yerbamate.data.repository;


public interface RepositoryCallback<T> {

    void onExito(T resultado);

    void onError(String mensaje);
}