package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Button btnAdmin, btnClient;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Referencias a los botones
        btnAdmin = findViewById(R.id.btnAdmin);
        btnClient = findViewById(R.id.btnClient);

        // Botón Administrador → redirige a LoginAdminActivity
        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, login_admin.class);
            startActivity(intent);
        });

        // Botón Cliente → redirige a LoginClienteActivity
        btnClient.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, login_cliente.class);
            startActivity(intent);
        });


    }
}