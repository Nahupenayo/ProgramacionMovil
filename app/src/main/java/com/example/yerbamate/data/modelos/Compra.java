package com.example.yerbamate.data.modelos;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;


@Entity(tableName = "compras",
        foreignKeys = @ForeignKey(
                entity = Usuario.class,
                parentColumns = "id",
                childColumns = "usuario_id"),
        indices = {@Index("usuario_id")})
public class Compra {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_ENTREGADO = "Entregado";
    public static final String ESTADO_CANCELADO = "Cancelado";
    @PrimaryKey(autoGenerate = true)
    private int id;


    @ColumnInfo(name = "usuario_id")
    private int usuarioId;

    @ColumnInfo(name = "marca_yerba")
    private String marcaYerba;

    private int cantidad;
    private double precio;
    private String fecha;
    private String estado;


    public Compra() {
    }


    @Ignore
    public Compra(int id, int usuarioId, String marcaYerba, int cantidad, double precio, String fecha, String estado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.marcaYerba = marcaYerba;
        this.cantidad = cantidad;
        this.precio = precio;
        this.fecha = fecha;
        this.estado = estado;
    }


    @Ignore
    public Compra(int usuarioId, String marcaYerba, int cantidad, double precio, String fecha, String estado) {
        this.usuarioId = usuarioId;
        this.marcaYerba = marcaYerba;
        this.cantidad = cantidad;
        this.precio = precio;
        this.fecha = fecha;
        this.estado = estado;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getMarcaYerba() {
        return marcaYerba;
    }

    public void setMarcaYerba(String marcaYerba) {
        this.marcaYerba = marcaYerba;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}