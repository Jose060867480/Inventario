package com.example.inventario;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class login_cliente extends AppCompatActivity {

    TextInputEditText etUsuarioCliente, etPasswordCliente;
    Button btnLoginCliente;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_cliente);

        // Inicializar Firestore
        db = FirebaseFirestore.getInstance();

        // Referencias a los campos
        etUsuarioCliente = findViewById(R.id.etUsuarioCliente);
        etPasswordCliente = findViewById(R.id.etPasswordCliente);
        btnLoginCliente = findViewById(R.id.btnLoginCliente);

        // Acción del botón
        btnLoginCliente.setOnClickListener(v -> {
            String user = etUsuarioCliente.getText() != null ? etUsuarioCliente.getText().toString().trim() : "";
            String pass = etPasswordCliente.getText() != null ? etPasswordCliente.getText().toString().trim() : "";

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(login_cliente.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Consultar Firestore en la colección "cliente"
            db.collection("vendedor")
                    .whereEqualTo("usuario", user)
                    .whereEqualTo("contraseña", pass)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            QuerySnapshot result = task.getResult();
                            if (!result.isEmpty()) {
                                DocumentSnapshot doc = result.getDocuments().get(0);
                                String nombreCompleto = doc.getString("nombre"); // 👈 este es el campo en Firestore

                                // Login correcto
                                Intent intent = new Intent(login_cliente.this, menu_cliente.class);
                                intent.putExtra("usuarioCliente", nombreCompleto); // 👈 aquí ya mandas el nombre
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(login_cliente.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(login_cliente.this, "Error al conectar con la base de datos", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}