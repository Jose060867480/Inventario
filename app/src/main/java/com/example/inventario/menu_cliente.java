package com.example.inventario;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.activity.OnBackPressedCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class menu_cliente extends AppCompatActivity  implements NavigationView.OnNavigationItemSelectedListener{
    private DrawerLayout drawerLayoutUsuario;
    private Toolbar toolbarUsuario;
    private NavigationView navigationViewUsuario;
    private RecyclerView rvProductos;
    private ProductoClienteAdapter adapter;
    private List<Producto> listaProductos;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_cliente);

        drawerLayoutUsuario = findViewById(R.id.drawerLayoutUsuario);
        toolbarUsuario = findViewById(R.id.toolbarAdmin);
        navigationViewUsuario = findViewById(R.id.navigationViewUsuario);
        rvProductos = findViewById(R.id.rvProductos);
        rvProductos.setLayoutManager(new LinearLayoutManager(this));

        listaProductos = new ArrayList<>();
        adapter = new ProductoClienteAdapter(listaProductos);
        rvProductos.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

// Cargar productos desde Firestore
        db.collection("productos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaProductos.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String codigo = doc.getString("Codigo de Producto");
                        String categoria = doc.getString("categoria");
                        String nombre = doc.getString("nombre");
                        String precio = doc.getString("precio");
                        String cantidad = doc.getString("cantidad");
                        String proveedor = doc.getString("proveedor");

                        Producto producto = new Producto(codigo, categoria, nombre, precio, cantidad, proveedor);
                        listaProductos.add(producto);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
                });
        setSupportActionBar(toolbarUsuario);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayoutUsuario, toolbarUsuario,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayoutUsuario.addDrawerListener(toggle);
        toggle.syncState();

        navigationViewUsuario.setNavigationItemSelectedListener(this);

        // Obtener nombre de usuario desde login_cliente
        String nombreUsuario = getIntent().getStringExtra("usuarioCliente");
        if (nombreUsuario != null) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Bienvenido, " + nombreUsuario);
            }

            // Mostrar nombre en el header
            android.view.View headerView = navigationViewUsuario.getHeaderView(0);
            android.widget.TextView tvHeaderNombreUsuario = headerView.findViewById(R.id.tvHeaderNombreUsuario);
            tvHeaderNombreUsuario.setText("👋 Hola, " + nombreUsuario);
        }

        // ✅ Manejo moderno del botón/gesto atrás
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutUsuario.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutUsuario.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_ver_inventario) {
            // TODO: abrir vista inventario
        } else if (id == R.id.nav_alertas_usuario) {
            // TODO: abrir alertas del cliente
        } else if (id == R.id.nav_perfil) {
            // TODO: abrir perfil del usuario
        }

        drawerLayoutUsuario.closeDrawer(GravityCompat.START);
        return true;
    }
}