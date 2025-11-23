package com.example.inventario;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductoClienteAdapter extends RecyclerView.Adapter<ProductoClienteAdapter.ViewHolder> {

    private List<Producto> listaProductos;

    public ProductoClienteAdapter(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_cliente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        holder.tvNombreProducto.setText(producto.getNombre());
        holder.tvCodigoProducto.setText("Código: " + producto.getCodigo());
        holder.tvCategoriaProducto.setText("Categoría: " + producto.getCategoria());
        holder.tvPrecioProducto.setText("S/ " + producto.getPrecio());
        holder.tvCantidadProducto.setText("Cantidad: " + producto.getCantidad());

        holder.btnVerDetalle.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, detalle_producto_cliente.class);
            intent.putExtra("nombre", producto.getNombre());
            intent.putExtra("codigo", producto.getCodigo());
            intent.putExtra("categoria", producto.getCategoria());
            intent.putExtra("precio", producto.getPrecio());
            intent.putExtra("cantidad", producto.getCantidad());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreProducto, tvCodigoProducto, tvCategoriaProducto, tvPrecioProducto, tvCantidadProducto;
        ImageView btnVerDetalle;;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreProducto = itemView.findViewById(R.id.tvNombreProducto);
            tvCodigoProducto = itemView.findViewById(R.id.tvCodigoProducto);
            tvCategoriaProducto = itemView.findViewById(R.id.tvCategoriaProducto);
            tvPrecioProducto = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidadProducto = itemView.findViewById(R.id.tvCantidadProducto);
            btnVerDetalle = itemView.findViewById(R.id.btnVerDetalle);
        }
    }
}
