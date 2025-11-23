package com.example.inventario;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MasVendidosAdapter extends RecyclerView.Adapter<MasVendidosAdapter.ViewHolder> {

    private List<ProductoMasVendido> listaMasVendidos;

    public MasVendidosAdapter(List<ProductoMasVendido> listaMasVendidos) {
        this.listaMasVendidos = listaMasVendidos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_mas_vendido, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductoMasVendido producto = listaMasVendidos.get(position);

        holder.tvCodigo.setText("Código: " + producto.getCodigoProducto());
        holder.tvNombre.setText("Nombre: " + producto.getNombre());
        holder.tvCantidad.setText("Vendidos: " + producto.getCantidad_vendida());
        holder.tvMes.setText("Mes: " + producto.getMes());
        holder.tvAnio.setText("Año: " + producto.getAño());
        holder.tvProveedor.setText("Proveedor: " + producto.getProveedor());
    }

    @Override
    public int getItemCount() {
        return listaMasVendidos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCodigo, tvNombre, tvCantidad, tvMes, tvAnio, tvProveedor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCodigo = itemView.findViewById(R.id.tvCodigo);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvMes = itemView.findViewById(R.id.tvMes);
            tvAnio = itemView.findViewById(R.id.tvAnio);
            tvProveedor = itemView.findViewById(R.id.tvProveedor);
        }
    }
}