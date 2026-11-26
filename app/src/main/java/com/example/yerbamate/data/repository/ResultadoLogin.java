package com.example.yerbamate.data.repository;


public class ResultadoLogin {

    public enum Tipo {
        LOGIN_OK,
        CONTRASENA_INCORRECTA,
        CUENTA_CREADA
    }

    private final Tipo tipo;
    private final int usuarioId;

    public ResultadoLogin(Tipo tipo, int usuarioId) {
        this.tipo = tipo;
        this.usuarioId = usuarioId;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getUsuarioId() {
        return usuarioId;
    }
}