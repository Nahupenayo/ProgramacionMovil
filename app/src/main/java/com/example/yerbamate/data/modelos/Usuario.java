package com.example.yerbamate.data.modelos;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "usuarios",
        indices = {@Index(value = {"correo"}, unique = true)})
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String correo;
    private String contrasena;


    public Usuario() {
    }


    @Ignore
    public Usuario(int id, String correo, String contrasena) {
        this.id = id;
        this.correo = correo;
        this.contrasena = contrasena;
    }


    @Ignore
    public Usuario(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}