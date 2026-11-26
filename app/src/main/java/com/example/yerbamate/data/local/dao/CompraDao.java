package com.example.yerbamate.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.yerbamate.data.modelos.Compra;

import java.util.List;

@Dao
public interface CompraDao {


    @Insert
    long insertar(Compra compra);


    @Query("SELECT * FROM compras WHERE usuario_id = :usuarioId ORDER BY id DESC")
    List<Compra> obtenerPorUsuario(int usuarioId);

    @Query("SELECT * FROM compras WHERE usuario_id = :usuarioId AND estado = :estado ORDER BY id DESC")
    List<Compra> obtenerPorUsuarioYEstado(int usuarioId, String estado);


    @Query("UPDATE compras SET estado = :nuevoEstado WHERE id = :compraId")
    int actualizarEstado(int compraId, String nuevoEstado);

    @Query("DELETE FROM compras WHERE id = :compraId")
    int eliminarPorId(int compraId);
}