package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Seleccion_usuario extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Button btnAdmin, btnClient;
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_seleccion_usuario);

            // Referencias a los botones
            btnAdmin = findViewById(R.id.btnAdmin);
            btnClient = findViewById(R.id.btnClient);

            // Botón Administrador → redirige a LoginAdminActivity
            btnAdmin.setOnClickListener(v -> {
                Intent intent = new Intent(Seleccion_usuario.this, login_admin.class);
                startActivity(intent);
            });

            // Botón Cliente → redirige a LoginClienteActivity
            btnClient.setOnClickListener(v -> {
                Intent intent = new Intent(Seleccion_usuario.this, login_cliente.class);
                startActivity(intent);
            });


}
}