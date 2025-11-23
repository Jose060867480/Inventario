package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import com.google.android.material.textfield.TextInputEditText;

public class login_admin extends AppCompatActivity {


    TextInputEditText etUsuario, etPassword;
    Button btnLoginAdmin;
    TextView tvCrearCuenta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_admin);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Referencias a los campos
        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLoginAdmin = findViewById(R.id.btnLoginAdmin);
        tvCrearCuenta = findViewById(R.id.tvCrearCuenta); // Referencia al TextView

        // Listener del TextView para crear cuenta
        tvCrearCuenta.setOnClickListener(v -> {
            Intent intent = new Intent(login_admin.this, registrar_cliente.class);
            startActivity(intent);
        });

        // Listener del botón de login
        btnLoginAdmin.setOnClickListener(v -> {
            String user = etUsuario.getText() != null ? etUsuario.getText().toString().trim() : "";
            String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(login_admin.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Consultar Firestore en la colección "administrador"
            db.collection("administrador")
                    .whereEqualTo("usuario", user)
                    .whereEqualTo("contraseña", pass)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            QuerySnapshot result = task.getResult();
                            if (!result.isEmpty()) {
                                DocumentSnapshot doc = result.getDocuments().get(0);

                                // 👉 aquí extraes el nombre directamente
                                String nombreAdmin = doc.getString("nombre");

                                // Login correcto
                                Intent intent = new Intent(login_admin.this, menu_admin.class);
                                intent.putExtra("nombreAdmin", nombreAdmin); // 👈 mandas el nombre
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(login_admin.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(login_admin.this, "Error al conectar con la base de datos", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}