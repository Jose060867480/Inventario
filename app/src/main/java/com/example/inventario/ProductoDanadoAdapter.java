package com.example.inventario;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Date;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductoDanadoAdapter extends RecyclerView.Adapter<ProductoDanadoAdapter.ViewHolder> {

    private Context context;
    private List<ProductoDanado> lista;

    public ProductoDanadoAdapter(Context context, List<ProductoDanado> lista) {
        this.context = context;
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_producto_danado, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductoDanado p = lista.get(position);

        holder.tvNombre.setText(p.getNombre());
        holder.tvCodigo.setText("Código: " + p.getCodigo());
        holder.tvCategoria.setText("Categoría: " + p.getCategoria());
        holder.tvPrecio.setText("S/ " + p.getPrecio());
        holder.tvCantidad.setText("Cantidad: " + p.getCantidad());
        holder.tvEstado.setText("Estado: " + p.getEstado());

        String estado = p.getEstado() != null ? p.getEstado() : "";
        Log.d("ADAPTER_DEBUG", "Producto: " + p.getNombre() + ", Estado recibido: '" + estado + "'");

        // 🎨 Colores según estado
        switch (estado.toLowerCase()) {
            case "pendiente":
                holder.tvEstado.setTextColor(Color.parseColor("#FFA500"));
                holder.itemView.setBackgroundColor(Color.parseColor("#FFF3F3"));
                holder.btnReenviar.setVisibility(View.GONE);
                break;
            case "alerta":
                holder.tvEstado.setTextColor(Color.parseColor("#FF8C00"));
                holder.itemView.setBackgroundColor(Color.parseColor("#FFF3CD"));
                holder.btnReenviar.setVisibility(View.VISIBLE);
                break;
            case "respondido":
                holder.tvEstado.setTextColor(Color.parseColor("#0000FF")); // azul
                holder.itemView.setBackgroundColor(Color.parseColor("#E0F7FA"));
                holder.btnReenviar.setVisibility(View.GONE); // ya no aparece botón extra
                break;
            case "reemplazado":
                holder.tvEstado.setTextColor(Color.parseColor("#008000"));
                holder.itemView.setBackgroundColor(Color.WHITE);
                holder.btnReenviar.setVisibility(View.GONE);
                break;
            case "devuelto":
                holder.tvEstado.setTextColor(Color.parseColor("#FF0000"));
                holder.itemView.setBackgroundColor(Color.WHITE);
                holder.btnReenviar.setVisibility(View.GONE);
                break;
            default:
                holder.tvEstado.setTextColor(Color.BLACK);
                holder.itemView.setBackgroundColor(Color.WHITE);
                holder.btnReenviar.setVisibility(View.GONE);
        }

        // 🔹 Botón Ver más
        holder.btnVerMas.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetalleProductoDanado.class);
            intent.putExtra("codigo", p.getCodigo());
            context.startActivity(intent);
        });

        // 🔹 Botón Reenviar correo
        holder.btnReenviar.setOnClickListener(v -> {
            ((productos_danados) context).reenviarCorreo(p);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCodigo, tvCategoria, tvPrecio, tvCantidad, tvEstado;
        Button btnVerMas, btnReenviar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvCodigo = itemView.findViewById(R.id.tvCodigoProducto);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidadProducto);
            tvEstado = itemView.findViewById(R.id.tvEstadoProducto);
            btnVerMas = itemView.findViewById(R.id.btnVerMas);
            btnReenviar = itemView.findViewById(R.id.btnReenviar);
        }
    }

    // 🔹 Método para reenviar el correo y actualizar Firestore
    private void reenviarCorreo(ProductoDanado p) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Buscar documentos por "Codigo de Producto"
        db.collection("productos_dañados")
                .whereEqualTo("Codigo de Producto", p.getCodigo())
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        Map<String, Object> datos = new HashMap<>();
                        datos.put("estado", "Pendiente");
                        datos.put("fecha_registro", new Date()); // reinicia el contador
                        datos.put("fecha_envio", new Date());

                        // Actualizar todos los documentos que coincidan con el código
                        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                            document.getReference().update(datos)
                                    .addOnSuccessListener(aVoid ->
                                            Toast.makeText(context, "Correo reenviado a " + p.getProveedor(), Toast.LENGTH_SHORT).show()
                                    )
                                    .addOnFailureListener(e ->
                                            Toast.makeText(context, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                    );
                        }

                        // 🔹 Aquí puedes llamar a tu método para enviar correo
                        // EmailSender.enviarCorreo(...);

                    } else {
                        Toast.makeText(context, "No se encontró el producto en la base de datos.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al buscar documento: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void marcarProveedorRespondido(ProductoDanado producto) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> update = new HashMap<>();
        update.put("estado", "Respondido"); // o Reemplazado / Devuelto según corresponda
        update.put("fecha_respuesta", new Date());

        db.collection("productos_dañados")
                .whereEqualTo("Codigo de Producto", producto.getCodigo())
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        doc.getReference().update(update)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(context, "El proveedor ha respondido", Toast.LENGTH_SHORT).show();
                                    Log.d("ADAPTER_DEBUG", "Producto " + producto.getNombre() + " cambiado a Respondido");
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(context, "Error actualizando estado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    }
                });
    }


}