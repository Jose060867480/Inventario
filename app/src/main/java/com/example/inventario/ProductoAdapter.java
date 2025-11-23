package com.example.inventario;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.graphics.Color;
import android.net.Uri;

import android.widget.Button;

import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<Producto> listaProductos;
    private List<Producto> listaProductosOriginal;
    private Map<String, Proveedor> contactosProveedores = new HashMap<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final int STOCK_MINIMO = 50;

    public ProductoAdapter(List<Producto> listaProductos) {
        this.listaProductos = new ArrayList<>(listaProductos);
        this.listaProductosOriginal = new ArrayList<>(listaProductos);
    }

    public void setContactosProveedores(Map<String, Proveedor> mapa) {
        this.contactosProveedores.clear();
        this.contactosProveedores.putAll(mapa);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.tvNombre.setText(producto.getNombre());
        holder.tvCodigo.setText("Código: " + producto.getCodigo());
        holder.tvCategoria.setText("Categoría: " + producto.getCategoria());
        holder.tvPrecio.setText("S/ " + producto.getPrecio());
        holder.tvCantidad.setText("Cantidad: " + producto.getCantidad());

        int cantidadActual = 0;
        try {
            cantidadActual = Integer.parseInt(producto.getCantidad());
            if (cantidadActual < 5) {
                holder.tvCantidad.setTextColor(Color.RED);
                holder.btnComunicarProveedor.setVisibility(View.VISIBLE);
            } else {
                holder.tvCantidad.setTextColor(Color.parseColor("#008000"));
                holder.btnComunicarProveedor.setVisibility(View.GONE);
            }
        } catch (NumberFormatException e) {
            holder.tvCantidad.setTextColor(Color.BLACK);
            holder.btnComunicarProveedor.setVisibility(View.GONE);
        }

        // Botón detalle
        holder.btnVerDetalle.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, detalle_producto.class);
            intent.putExtra("codigo", producto.getCodigo());
            intent.putExtra("nombre", producto.getNombre());
            intent.putExtra("categoria", producto.getCategoria());
            intent.putExtra("precio", producto.getPrecio());
            intent.putExtra("cantidad", producto.getCantidad());
            intent.putExtra("proveedor", producto.getProveedor());
            context.startActivity(intent);
        });

        // Botón comunicar proveedor
        final int finalCantidadActual = cantidadActual;
        holder.btnComunicarProveedor.setOnClickListener(v -> {
            Context context = v.getContext();
            String proveedorNombre = producto.getProveedor();
            Proveedor proveedorObj = contactosProveedores.get(proveedorNombre);

            if (proveedorObj == null) {
                Toast.makeText(context, "No hay contactos para el proveedor: " + proveedorNombre, Toast.LENGTH_SHORT).show();
                return;
            }

            int faltante = STOCK_MINIMO - finalCantidadActual;
            if (faltante < 0) faltante = 0;

            String mensaje = "Estimado proveedor " + proveedorNombre + ",\n\n" +
                    "Nos dirigimos a usted para solicitar un nuevo pedido del producto \"" + producto.getNombre() +
                    "\" (código: " + producto.getCodigo() + "). Actualmente contamos con " + finalCantidadActual +
                    " unidades en stock. Para alcanzar nuestro nivel óptimo de inventario (" + STOCK_MINIMO + " unidades), " +
                    "necesitamos " + faltante + " unidades adicionales.\n\n" +
                    "Le agradeceríamos su pronta atención y confirmación.\n\n" +
                    "Saludos cordiales.";

            String rawNumero = proveedorObj.getNumero();
            final String numeroWhatsApp = (rawNumero != null) ? rawNumero.replace(" ", "").replace("-", "") : null;

            // Actualizar Firestore por código de producto
            db.collection("productos")
                    .whereEqualTo("Codigo de Producto", producto.getCodigo())
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Map<String, Object> registro = new HashMap<>();
                            registro.put("proveedorNotificado", proveedorNombre);
                            registro.put("fechaNotificacion", FieldValue.serverTimestamp());
                            registro.put("mensajeNotificado", "Se notificó al proveedor por bajo stock");
                            doc.getReference().update(registro)
                                    .addOnSuccessListener(a -> Log.d("NOTIF", "Notificación registrada"))
                                    .addOnFailureListener(e -> Log.e("NOTIF", "Error al registrar notificación", e));
                        }
                    })
                    .addOnFailureListener(e -> Log.e("NOTIF", "Error en consulta", e));

            // Dialog para WhatsApp / correo
            new AlertDialog.Builder(context)
                    .setTitle("Contactar proveedor")
                    .setMessage("¿Cómo deseas comunicarte con el proveedor?")
                    .setPositiveButton("WhatsApp", (dialog, which) -> {
                        try {
                            String url = "https://wa.me/" + numeroWhatsApp + "?text=" + Uri.encode(mensaje);
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse(url));
                            intent.setPackage("com.whatsapp");
                            context.startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Correo", (dialog, which) -> {
                        try {
                            Intent intent = new Intent(Intent.ACTION_SENDTO);
                            intent.setData(Uri.parse("mailto:" + proveedorObj.getCorreo()));
                            intent.putExtra(Intent.EXTRA_SUBJECT, "Pedido de productos");
                            intent.putExtra(Intent.EXTRA_TEXT, mensaje);
                            context.startActivity(Intent.createChooser(intent, "Enviar correo con..."));
                        } catch (Exception e) {
                            Toast.makeText(context, "No se pudo abrir el correo", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public void filtrar(String texto) {
        texto = texto.toLowerCase();
        listaProductos.clear();
        if (texto.isEmpty()) {
            listaProductos.addAll(listaProductosOriginal);
        } else {
            for (Producto p : listaProductosOriginal) {
                if ((p.getCodigo() != null && p.getCodigo().toLowerCase().contains(texto)) ||
                        (p.getCategoria() != null && p.getCategoria().toLowerCase().contains(texto)) ||
                        (p.getNombre() != null && p.getNombre().toLowerCase().contains(texto)) ||
                        (p.getPrecio() != null && p.getPrecio().toLowerCase().contains(texto)) ||
                        (p.getCantidad() != null && p.getCantidad().toLowerCase().contains(texto)) ||
                        (p.getProveedor() != null && p.getProveedor().toLowerCase().contains(texto))) {
                    listaProductos.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void setListaOriginal(List<Producto> lista) {
        this.listaProductosOriginal.clear();
        this.listaProductosOriginal.addAll(lista);
        this.listaProductos.clear();
        this.listaProductos.addAll(lista);
        notifyDataSetChanged();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCodigo, tvCategoria, tvPrecio, tvCantidad;
        ImageView btnVerDetalle;
        Button btnComunicarProveedor;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvCodigo = itemView.findViewById(R.id.tvCodigoProducto);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidadProducto);
            btnVerDetalle = itemView.findViewById(R.id.btnVerDetalle);
            btnComunicarProveedor = itemView.findViewById(R.id.btnComunicarProveedor);
        }
    }
}
