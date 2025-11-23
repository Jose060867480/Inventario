package com.example.inventario;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
public class registrar_cliente extends AppCompatActivity {

    TextInputEditText etUsuario, etPassword, etNombre, etApellido, etCorreo, etNumero;
    Button btnRegistrarVendedor;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_cliente);

        // Inicializar Firestore
        db = FirebaseFirestore.getInstance();

        // Referencias a los campos
        etUsuario = findViewById(R.id.etUsuario);     // DNI
        etPassword = findViewById(R.id.etPassword);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etCorreo = findViewById(R.id.etCorreo);
        etNumero = findViewById(R.id.etNumero);
        btnRegistrarVendedor = findViewById(R.id.btnRegistrarVendedor);

        // Acción del botón
        btnRegistrarVendedor.setOnClickListener(v -> {
            // Tomar valores de los campos
            String usuario = etUsuario.getText() != null ? etUsuario.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
            String apellido = etApellido.getText() != null ? etApellido.getText().toString().trim() : "";
            String correo = etCorreo.getText() != null ? etCorreo.getText().toString().trim() : "";
            String numero = etNumero.getText() != null ? etNumero.getText().toString().trim() : "";

            if (usuario.isEmpty() || password.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || numero.isEmpty()) {
                Toast.makeText(registrar_cliente.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear mapa de datos
            Map<String, Object> vendedor = new HashMap<>();
            vendedor.put("usuario", usuario); // DNI
            vendedor.put("contraseña", password);
            vendedor.put("nombre", nombre);
            vendedor.put("apellido", apellido);
            vendedor.put("nombre_completo", nombre + " " + apellido);
            vendedor.put("correo", correo);
            vendedor.put("numero", numero);

            // Guardar en Firestore con ID = usuario (DNI)
            db.collection("vendedor")
                    .document(usuario)
                    .set(vendedor)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(registrar_cliente.this, "Vendedor registrado correctamente", Toast.LENGTH_SHORT).show();
                        // Limpiar campos
                        etUsuario.setText("");
                        etPassword.setText("");
                        etNombre.setText("");
                        etApellido.setText("");
                        etCorreo.setText("");
                        etNumero.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(registrar_cliente.this, "Error al registrar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

}