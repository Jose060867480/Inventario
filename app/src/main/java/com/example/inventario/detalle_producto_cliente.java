package com.example.inventario;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class detalle_producto_cliente extends AppCompatActivity {

    private EditText etCodigo, etNombre, etDescripcion, etCategoria, etCantidad, etPrecio, etProveedor;
    private FirebaseFirestore db;
    private String codigoProducto; // Código del producto

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto_cliente); // 👈 tu nuevo XML

        // Enlazar vistas
        etCodigo = findViewById(R.id.etCodigo);
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etCategoria = findViewById(R.id.etCategoria);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);
        etProveedor = findViewById(R.id.etProveedor);

        db = FirebaseFirestore.getInstance();

        // Recibimos el código del producto desde el Adapter
        codigoProducto = getIntent().getStringExtra("codigo");

        if (codigoProducto != null) {
            cargarDatos(codigoProducto);
        } else {
            Toast.makeText(this, "No se recibió el código del producto", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void cargarDatos(String codigo) {
        db.collection("productos")
                .whereEqualTo("Codigo de Producto", codigo) // 👈 usa el campo correcto
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot doc = task.getResult().getDocuments().get(0);

                        etCodigo.setText(doc.getString("Codigo de Producto"));
                        etNombre.setText(doc.getString("nombre"));
                        etDescripcion.setText(doc.getString("descripcion"));
                        etCategoria.setText(doc.getString("categoria"));
                        etCantidad.setText(doc.getString("cantidad"));
                        etPrecio.setText(doc.getString("precio"));
                        etProveedor.setText(doc.getString("proveedor"));

                    } else {
                        Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }
}