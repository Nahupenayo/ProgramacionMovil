package com.example.yerbamate.data.remote;

import android.util.Log;

import com.example.yerbamate.data.modelos.Compra;
import com.example.yerbamate.data.repository.RepositoryCallback;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PedidoRemoteDataSource {

    private static final String TAG = "PedidoRemoto";
    private static final String COLECCION = "pedidos";

    private FirebaseFirestore db() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (IllegalStateException e) {
            Log.e(TAG, "Firebase no está configurado (¿falta google-services.json?)", e);
            return null;
        }
    }

    public void guardar(Compra compra) {
        FirebaseFirestore db = db();
        if (db == null) {
            return;
        }

        Map<String, Object> datos = new HashMap<>();
        datos.put("id", compra.getId());
        datos.put("usuarioId", compra.getUsuarioId());
        datos.put("marcaYerba", compra.getMarcaYerba());
        datos.put("cantidad", compra.getCantidad());
        datos.put("precio", compra.getPrecio());
        datos.put("fecha", compra.getFecha());
        datos.put("estado", compra.getEstado());


        db.collection(COLECCION)
                .document(String.valueOf(compra.getId()))
                .set(datos)
                .addOnSuccessListener(v -> Log.d(TAG, "Pedido " + compra.getId() + " respaldado en la nube"))
                .addOnFailureListener(e -> Log.e(TAG, "No se pudo respaldar el pedido " + compra.getId(), e));
    }

    public void actualizarEstado(int compraId, String nuevoEstado) {
        FirebaseFirestore db = db();
        if (db == null) {
            return;
        }

        db.collection(COLECCION)
                .document(String.valueOf(compraId))
                .update("estado", nuevoEstado)
                .addOnSuccessListener(v -> Log.d(TAG, "Estado del pedido " + compraId + " actualizado en la nube"))
                .addOnFailureListener(e -> Log.e(TAG, "No se pudo actualizar el pedido " + compraId + " en la nube", e));
    }

    public void eliminar(int compraId) {
        FirebaseFirestore db = db();
        if (db == null) {
            return;
        }

        db.collection(COLECCION)
                .document(String.valueOf(compraId))
                .delete()
                .addOnSuccessListener(v -> Log.d(TAG, "Pedido " + compraId + " eliminado de la nube"))
                .addOnFailureListener(e -> Log.e(TAG, "No se pudo eliminar el pedido " + compraId + " de la nube", e));
    }


    public void contarPedidos(int usuarioId, RepositoryCallback<Integer> callback) {
        FirebaseFirestore db = db();
        if (db == null) {
            callback.onError("Firebase no está configurado");
            return;
        }

        db.collection(COLECCION)
                .whereEqualTo("usuarioId", usuarioId)
                .get()
                .addOnSuccessListener(resultado -> callback.onExito(resultado.size()))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "No se pudo consultar la nube", e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Error de Firestore");
                });
    }
}