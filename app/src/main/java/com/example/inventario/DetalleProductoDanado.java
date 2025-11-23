package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DetalleProductoDanado extends AppCompatActivity {

    private TextView tvEstadoActual;
    private TextView tvCodigo, tvNombre, tvDescripcion, tvCategoria, tvProveedor, tvPrecio, tvCantidad, tvMotivo, tvFecha;
    private Spinner spinnerEstado;
    private Button btnGuardarCambios;

    private FirebaseFirestore db;
    private String idDocumento; // ID del documento en Firestore

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto_danado);

        db = FirebaseFirestore.getInstance();

        // Referencias a vistas
        tvCodigo = findViewById(R.id.tvCodigo);
        tvNombre = findViewById(R.id.tvNombre);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        tvCategoria = findViewById(R.id.tvCategoria);
        tvProveedor = findViewById(R.id.tvProveedor);
        tvPrecio = findViewById(R.id.tvPrecio);
        tvCantidad = findViewById(R.id.tvCantidad);
        tvMotivo = findViewById(R.id.tvMotivo);
        tvFecha = findViewById(R.id.tvFecha);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        tvEstadoActual = findViewById(R.id.tvEstadoActual);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);

        // Configurar spinner con los estados disponibles
        String[] opcionesEstado = {"Pendiente", "Reemplazado", "Devuelto"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstado);
        spinnerEstado.setAdapter(adapter);

        // Obtener el código del Intent
        String codigo = getIntent().getStringExtra("codigo");

        if (codigo != null && !codigo.isEmpty()) {
            cargarDetallesProducto(codigo);
        } else {
            Toast.makeText(this, "Error: no se recibió el código del producto", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Botón para guardar cambios de estado
        btnGuardarCambios.setOnClickListener(v -> actualizarEstado());
    }

    private void cargarDetallesProducto(String codigo) {
        db.collection("productos_dañados")
                .whereEqualTo("Codigo de Producto", codigo)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        DocumentSnapshot doc = query.getDocuments().get(0);
                        idDocumento = doc.getId();

                        tvCodigo.setText("Código: " + doc.getString("Codigo de Producto"));
                        tvNombre.setText("Nombre: " + doc.getString("nombre"));
                        tvDescripcion.setText("Descripción: " + doc.getString("descripcion"));
                        tvCategoria.setText("Categoría: " + doc.getString("categoria"));
                        tvProveedor.setText("Proveedor: " + doc.getString("proveedor"));
                        tvPrecio.setText("Precio: S/ " + doc.getString("precio"));
                        tvCantidad.setText("Cantidad: " + doc.getString("cantidad"));
                        tvMotivo.setText("Motivo: " + doc.getString("motivo"));

                        // ✅ Conversión del campo "fecha_registro" (timestamp)
                        com.google.firebase.Timestamp timestamp = doc.getTimestamp("fecha_registro");
                        if (timestamp != null) {
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                            String fechaFormateada = sdf.format(timestamp.toDate());
                            tvFecha.setText("Fecha: " + fechaFormateada);
                        } else {
                            tvFecha.setText("Fecha: No disponible");
                        }

                        // Estado actual
                        String estadoActual = doc.getString("estado");
                        if (estadoActual != null) {
                            int index = ((ArrayAdapter<String>) spinnerEstado.getAdapter()).getPosition(estadoActual);
                            if (index >= 0) spinnerEstado.setSelection(index);
                            aplicarColorEstado(estadoActual);
                        }

                    } else {
                        Toast.makeText(this, "No se encontró el producto dañado con ese código", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar detalles: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }



    private void actualizarEstado() {
        if (idDocumento == null) {
            Toast.makeText(this, "Error: no se puede actualizar sin ID de documento", Toast.LENGTH_SHORT).show();
            return;
        }

        String nuevoEstado = spinnerEstado.getSelectedItem().toString();

        db.collection("productos_dañados")
                .document(idDocumento)
                .update("estado", nuevoEstado)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Estado actualizado a: " + nuevoEstado, Toast.LENGTH_SHORT).show();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("estadoActualizado", nuevoEstado);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al actualizar estado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void aplicarColorEstado(String estado) {
        if (estado == null) return;

        tvEstadoActual.setText("Estado actual: " + estado);

        switch (estado) {
            case "Pendiente":
                tvEstadoActual.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                break;
            case "Reemplazado":
                tvEstadoActual.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                break;
            case "Devuelto":
                tvEstadoActual.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                break;
            default:
                tvEstadoActual.setTextColor(getResources().getColor(android.R.color.black));
                break;
        }
    }
}
