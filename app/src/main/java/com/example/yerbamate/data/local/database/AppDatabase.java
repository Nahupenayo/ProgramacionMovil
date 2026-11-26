package com.example.yerbamate.data.local.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.yerbamate.data.local.dao.CompraDao;
import com.example.yerbamate.data.local.dao.UsuarioDao;
import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.data.modelos.Usuario;

/**
 * Gestor central de Room: une las entidades (tablas) con los DAO (consultas).
 * Se usa con el patrón Singleton para que exista UNA sola conexión a la base en toda la app.
 */
@Database(entities = {Usuario.class, Compra.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Nombre del archivo físico de la base. Es distinto al de DBHelper ("YervaMate.db") a propósito:
    // el archivo viejo tiene otra estructura y Room fallaría al abrirlo.
    private static final String NOMBRE_BASE = "yerbamate_room.db";

    // Métodos abstractos: nosotros los declaramos, Room escribe su contenido al compilar
    public abstract UsuarioDao usuarioDao();

    public abstract CompraDao compraDao();

    // volatile: todos los hilos ven el cambio de esta variable al instante
    private static volatile AppDatabase INSTANCE;

    // Única puerta de acceso permitida para obtener la base de datos
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            // synchronized: si dos hilos llegan acá a la vez, pasan de a uno
            // para no crear dos bases de datos por accidente
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            // Contexto GLOBAL de la app: evita fugas de memoria al rotar la pantalla
                            context.getApplicationContext(),
                            AppDatabase.class,
                            NOMBRE_BASE
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}