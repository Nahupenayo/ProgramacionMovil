package com.example.yerbamate.ui.viewmodels;


public class DatosPedido {

    private final String apellido;
    private final String marca;
    private final String cantidad;
    private final String tamano;
    private final boolean medioKg;
    private final String entrega;
    private final String formaPago;

    public DatosPedido(String apellido, String marca, String cantidad, String tamano,
                       boolean medioKg, String entrega, String formaPago) {
        this.apellido = apellido;
        this.marca = marca;
        this.cantidad = cantidad;
        this.tamano = tamano;
        this.medioKg = medioKg;
        this.entrega = entrega;
        this.formaPago = formaPago;
    }

    public String getApellido() { return apellido; }

    public String getMarca() { return marca; }

    public String getCantidad() { return cantidad; }

    public String getTamano() { return tamano; }

    public boolean isMedioKg() { return medioKg; }

    public String getEntrega() { return entrega; }

    public String getFormaPago() { return formaPago; }
}