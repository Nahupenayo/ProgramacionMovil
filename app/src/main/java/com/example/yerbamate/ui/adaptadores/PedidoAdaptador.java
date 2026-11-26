package com.example.yerbamate.ui.adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.yerbamate.R;
import com.example.yerbamate.data.modelos.Compra;

import java.util.ArrayList;
import java.util.List;


public class PedidoAdaptador extends RecyclerView.Adapter<PedidoAdaptador.PedidoViewHolder> {

    private final Context context;
    private final OnPedidoAccionListener listener;
    private List<Compra> listaPedidos = new ArrayList<>();


    public interface OnPedidoAccionListener {
        void onCambiarEstado(Compra pedido);

        void onEliminar(Compra pedido);
    }

    public PedidoAdaptador(Context context, OnPedidoAccionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Compra pedido = listaPedidos.get(position);

        holder.txtMarca.setText(pedido.getMarcaYerba());
        holder.txtCantidad.setText(context.getString(R.string.pedido_cantidad, pedido.getCantidad()));
        holder.txtPrecio.setText(context.getString(R.string.pedido_precio, pedido.getPrecio()));
        holder.txtFecha.setText(context.getString(R.string.pedido_fecha, pedido.getFecha()));
        holder.txtEstado.setText(pedido.getEstado());

        switch (pedido.getEstado()) {
            case Compra.ESTADO_PENDIENTE:
                holder.txtEstado.setBackgroundColor(ContextCompat.getColor(context, R.color.naranja_pendiente));
                break;
            case Compra.ESTADO_ENTREGADO:
                holder.txtEstado.setBackgroundColor(ContextCompat.getColor(context, R.color.verde_entregado));
                break;
            case Compra.ESTADO_CANCELADO:
                holder.txtEstado.setBackgroundColor(ContextCompat.getColor(context, R.color.rojo_cancelado));
                break;
        }

        holder.btnCambiarEstado.setOnClickListener(v -> listener.onCambiarEstado(pedido));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(pedido));
    }

    @Override
    public int getItemCount() {
        return listaPedidos.size();
    }

    public static class PedidoViewHolder extends RecyclerView.ViewHolder {
        TextView txtMarca, txtCantidad, txtPrecio, txtFecha, txtEstado;
        Button btnCambiarEstado, btnEliminar;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMarca = itemView.findViewById(R.id.txtMarca);
            txtCantidad = itemView.findViewById(R.id.txtCantidad);
            txtPrecio = itemView.findViewById(R.id.txtPrecio);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            txtEstado = itemView.findViewById(R.id.txtEstado);
            btnCambiarEstado = itemView.findViewById(R.id.btnCambiarEstado);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }

    public void actualizarLista(List<Compra> nuevaLista) {
        this.listaPedidos = nuevaLista;
        notifyDataSetChanged();
    }
}