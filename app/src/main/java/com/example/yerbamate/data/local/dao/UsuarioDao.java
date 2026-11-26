package com.example.yerbamate.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.yerbamate.data.modelos.Usuario;

@Dao
public interface UsuarioDao {


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertar(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    Usuario buscarPorCorreo(String correo);
}