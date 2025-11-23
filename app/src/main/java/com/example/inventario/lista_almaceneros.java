package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.Toolbar;


import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.view.GravityCompat;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;


public class lista_almaceneros extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayoutAlmacenero;
    private Toolbar toolbarAlmacenero;
    private NavigationView navigationViewAlmacenero;

    private RecyclerView recyclerView;
    private AlmaceneroAdapter adapter;
    private List<Almacenero> lista;

    private FirebaseFirestore db; // 🔥 Firestore

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_almaceneros);

        // Toolbar + Drawer
        drawerLayoutAlmacenero = findViewById(R.id.drawerLayoutAlmacenero);
        toolbarAlmacenero = findViewById(R.id.toolbarAlmacenero);
        navigationViewAlmacenero = findViewById(R.id.navigationViewAlmacenero);



        setSupportActionBar(toolbarAlmacenero);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutAlmacenero,
                toolbarAlmacenero,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayoutAlmacenero.addDrawerListener(toggle);
        toggle.syncState();

        navigationViewAlmacenero.setNavigationItemSelectedListener(this);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutAlmacenero.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutAlmacenero.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Firestore
        db = FirebaseFirestore.getInstance();

        // ⭐ Recuperar el nombre directamente desde el Intent
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        if (nombreAdmin != null && !nombreAdmin.isEmpty()) {
            // ⭐ Mostrar en el Toolbar
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Bienvenido, " + nombreAdmin);
            }

            // ⭐ Mostrar en el Header del NavigationView
            View headerView = navigationViewAlmacenero.getHeaderView(0);
            TextView tvHeaderNombre = headerView.findViewById(R.id.tvHeaderNombre);
            if (tvHeaderNombre != null) {
                tvHeaderNombre.setText("👋 Hola, " + nombreAdmin);
            }
        }

        // RecyclerView
        recyclerView = findViewById(R.id.rvProductosAlmacenero);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        lista = new ArrayList<>();
        adapter = new AlmaceneroAdapter(lista_almaceneros.this, lista);
        recyclerView.setAdapter(adapter);
        EditText etBuscarProductoAlmacenero = findViewById(R.id.etBuscarProductoAlmacenero);

        etBuscarProductoAlmacenero.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString()); // 👈 filtra en tiempo real
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        // 🔥 Traer todos los vendedores desde Firestore
        cargarAlmaceneros();
    }

    private void cargarAlmaceneros() {
        db.collection("vendedor").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Almacenero> nuevaLista = new ArrayList<>();
                for (DocumentSnapshot doc : task.getResult()) {
                    String nombreCompleto = doc.getString("nombre_completo");
                    String numero = doc.getString("numero");
                    String correo = doc.getString("correo");
                    String usuario = doc.getString("usuario"); // DNI

                    Almacenero a = new Almacenero(
                            nombreCompleto != null ? nombreCompleto : "",
                            numero != null ? numero : "",
                            correo != null ? correo : "",
                            usuario != null ? usuario : ""
                    );
                    nuevaLista.add(a);
                }
                adapter.actualizarLista(nuevaLista); // 👈 aquí usamos el nuevo método
            } else {
                Toast.makeText(lista_almaceneros.this,
                        "Error al cargar almaceneros", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        Intent intent = null;

        if (id == R.id.nav_inventario) {
            intent = new Intent(this, menu_admin.class);
        } else if (id == R.id.nav_estadisticas) {
            intent = new Intent(this, productos_mas_vendidos.class);
        } else if (id == R.id.nav_codigos_qr) {
            intent = new Intent(this, listado_qr.class);
        } else if (id == R.id.nav_danados) {
            intent = new Intent(this, productos_danados.class);
        } else if (id == R.id.nav_almaceneros) {
            drawerLayoutAlmacenero.closeDrawer(GravityCompat.START);
            return true; // Ya estás en esta actividad
        }else if (id == R.id.nav_control_respuestas) {
            // 🔹 Aquí abres la Activity de tu gráfico de control de respuestas
            intent = new Intent(this, GraficoActivity.class);
        }


        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }

        drawerLayoutAlmacenero.closeDrawer(GravityCompat.START);
        return true;
    }
}
