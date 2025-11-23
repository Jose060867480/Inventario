package com.example.inventario;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class detalle_producto extends AppCompatActivity {

    private EditText etCodigo, etNombre, etDescripcion, etCategoria, etCantidad, etPrecio, etProveedor;
    private TextView tvNotificacion;
    private Button btnGuardar;
    private FirebaseFirestore db;
    private String codigoProducto; // Código del producto
    private String documentoId; // ID real del documento encontrado
    private boolean cambiosRealizados = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);

        // Enlazar vistas
        etCodigo = findViewById(R.id.etCodigo);
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etCategoria = findViewById(R.id.etCategoria);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);
        etProveedor = findViewById(R.id.etProveedor);
        btnGuardar = findViewById(R.id.btnGuardar);
        Button btnEliminar = findViewById(R.id.btnEliminar);
        tvNotificacion = findViewById(R.id.tvNotificacion);

        btnEliminar.setOnClickListener(v -> {
            if (documentoId != null) {
                new AlertDialog.Builder(detalle_producto.this)
                        .setTitle("Eliminar Producto")
                        .setMessage("¿Estás seguro de eliminar este producto?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            db.collection("productos").document(documentoId)
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(detalle_producto.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                                        finish(); // cierra esta actividad y vuelve al listado
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(detalle_producto.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                    );
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            } else {
                Toast.makeText(detalle_producto.this, "No se pudo identificar el producto", Toast.LENGTH_SHORT).show();
            }
        });

        db = FirebaseFirestore.getInstance();

        // Recibimos el código del producto desde el Adapter
        codigoProducto = getIntent().getStringExtra("codigo");

        if (codigoProducto != null) {
            cargarDatos(codigoProducto);
        }

        // Aplicar TextWatcher a los campos editables
        aplicarTextWatcher(etNombre);
        aplicarTextWatcher(etDescripcion);
        aplicarTextWatcher(etCategoria);
        aplicarTextWatcher(etCantidad);
        aplicarTextWatcher(etPrecio);
        aplicarTextWatcher(etProveedor);

        // Guardar cambios
        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void aplicarTextWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!cambiosRealizados) {
                    cambiosRealizados = true;
                    btnGuardar.setVisibility(View.VISIBLE);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarDatos(String codigo) {
        db.collection("productos")
                .whereEqualTo("Codigo de Producto", codigo)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        QuerySnapshot result = task.getResult();
                        DocumentSnapshot doc = result.getDocuments().get(0);
                        documentoId = doc.getId(); // Guardamos ID real del documento

                        etCodigo.setText(doc.getString("Codigo de Producto"));
                        etNombre.setText(doc.getString("nombre"));
                        etDescripcion.setText(doc.getString("descripcion"));
                        etCategoria.setText(doc.getString("categoria"));
                        etCantidad.setText(doc.getString("cantidad"));
                        etPrecio.setText(doc.getString("precio"));
                        etProveedor.setText(doc.getString("proveedor"));

                        // Mostrar notificación si el producto fue reportado al proveedor
                        String proveedorNotificado = doc.getString("proveedorNotificado");
                        Timestamp fechaNotificacion = doc.getTimestamp("fechaNotificacion");

                        if (proveedorNotificado != null && fechaNotificacion != null) {
                            String fechaFormateada = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                    .format(fechaNotificacion.toDate());

                            tvNotificacion.setText("📢 Aviso enviado al proveedor\n" +
                                    "Proveedor: " + proveedorNotificado + "\n" +
                                    "Fecha y hora: " + fechaFormateada);

                            tvNotificacion.setVisibility(View.VISIBLE);
                        } else {
                            tvNotificacion.setVisibility(View.GONE);
                        }

                        btnGuardar.setVisibility(View.GONE); // Aseguramos que el botón esté oculto al cargar
                        cambiosRealizados = false;
                    } else {
                        Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void guardarCambios() {
        if (documentoId == null) return;

        Map<String, Object> datos = new HashMap<>();
        datos.put("Codigo de Producto", etCodigo.getText().toString());
        datos.put("nombre", etNombre.getText().toString());
        datos.put("descripcion", etDescripcion.getText().toString());
        datos.put("categoria", etCategoria.getText().toString());
        datos.put("cantidad", etCantidad.getText().toString());
        datos.put("precio", etPrecio.getText().toString());
        datos.put("proveedor", etProveedor.getText().toString());

        db.collection("productos").document(documentoId)
                .set(datos)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cambios guardados", Toast.LENGTH_SHORT).show();
                    finish(); // cierra detalle_producto y vuelve a menu_admin
                })

                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
