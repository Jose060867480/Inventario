package com.example.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import androidx.activity.OnBackPressedCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class menu_admin extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private Toolbar toolbarAdmin;
    private NavigationView navigationView;

    private EditText etBuscarProducto;
    private Button btnAgregarProducto;

    private RecyclerView rvProductos;
    private ProductoAdapter productoAdapter;
    private List<Producto> listaProductos;

    private FirebaseFirestore db; // 🔥 Firestore
    private final ActivityResultLauncher<Intent> agregarProductoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String codigoQR = result.getData().getStringExtra("codigo_qr");
                    if (codigoQR != null) {
                        // 🔥 Llenar el buscador con lo escaneado y filtrar
                        etBuscarProducto.setText(codigoQR);
                        productoAdapter.filtrar(codigoQR);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_admin);

        // Firestore
        db = FirebaseFirestore.getInstance();

        // Referencias UI
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbarAdmin = findViewById(R.id.toolbarAdmin);
        navigationView = findViewById(R.id.navigationView);

        setSupportActionBar(toolbarAdmin);

        // Botón hamburguesa
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbarAdmin,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        if (getSupportActionBar() != null && nombreAdmin != null) {
            getSupportActionBar().setTitle("Bienvenido, " + nombreAdmin);
        }

        View headerView = navigationView.getHeaderView(0);
        TextView tvHeaderNombre = headerView.findViewById(R.id.tvHeaderNombre);
        tvHeaderNombre.setText("👋 Hola, " + nombreAdmin);





        // Inicializar lista
        etBuscarProducto = findViewById(R.id.etBuscarProducto);
        btnAgregarProducto = findViewById(R.id.btnAgregarProducto);
        btnAgregarProducto.setOnClickListener(v -> {
            Intent intent = new Intent(menu_admin.this, Agregar_producto.class);
            agregarProductoLauncher.launch(intent); // ✅ en lugar de startActivity
        });
        rvProductos = findViewById(R.id.rvProductos);
        rvProductos.setLayoutManager(new LinearLayoutManager(this));

        listaProductos = new ArrayList<>();
        productoAdapter = new ProductoAdapter(listaProductos);
        rvProductos.setAdapter(productoAdapter);
        Button btnBackup = findViewById(R.id.btnBackupProductos);
        btnBackup.setOnClickListener(v -> {
            Intent intent = new Intent(this, BackupProductosActivity.class);
            startActivity(intent);
        });
        Button btnReporte = findViewById(R.id.btnReporteSemanal);
        btnReporte.setOnClickListener(v -> {
            Intent intent = new Intent(menu_admin.this, ReporteSemanalActivity.class);
            startActivity(intent);
        });

        // 🔥 Agregar buscador
        etBuscarProducto.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                productoAdapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // 🔥 Cargar productos desde Firestore
        cargarProductos();
        cargarProveedores();


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void cargarProductos() {
        CollectionReference productosRef = db.collection("productos");
        productosRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                listaProductos.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String codigo = doc.getString("Codigo de Producto");
                    String categoria = doc.getString("categoria");
                    String nombre = doc.getString("nombre");
                    String precio = doc.getString("precio");
                    String cantidad = doc.getString("cantidad");
                    String proveedor = doc.getString("proveedor"); // 👈 extraer proveedor

                    Producto producto = new Producto(codigo, categoria, nombre, precio, cantidad, proveedor);
                    listaProductos.add(producto);
                }
                productoAdapter.setListaOriginal(listaProductos);
                productoAdapter.notifyDataSetChanged();
            }
        });
    }
    private void cargarProveedores() {
        db.collection("proveedor").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Map<String, Proveedor> mapa = new HashMap<>();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String nombre = doc.getString("nombre");
                    String numero = doc.getString("numero");
                    String correo = doc.getString("correo");

                    Proveedor proveedor = new Proveedor( nombre, correo, numero);
                    mapa.put(nombre, proveedor);
                }
                productoAdapter.setContactosProveedores(mapa); // 👈 pasas el mapa dinámico
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarProductos(); // recarga la lista desde Firestore cada vez que vuelve a la actividad
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // ✅ Recupera el nombre del admin una sola vez
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        Intent intent = null;

        if (id == R.id.nav_inventario) {
            // Ya estás en Inventario, no hace falta abrir otra activity
        } else if (id == R.id.nav_estadisticas) {
            intent = new Intent(menu_admin.this, productos_mas_vendidos.class);
        } else if (id == R.id.nav_codigos_qr) {
            intent = new Intent(menu_admin.this, listado_qr.class);
        } else if (id == R.id.nav_danados) {
            intent = new Intent(menu_admin.this, productos_danados.class);
        } else if (id == R.id.nav_almaceneros) {
            intent = new Intent(menu_admin.this, lista_almaceneros.class);
        } else if (id == R.id.nav_control_respuestas) {
            // 🔹 Aquí abres la Activity de tu gráfico de control de respuestas
            intent = new Intent(menu_admin.this, GraficoActivity.class);
        }

        // ✅ Envía el nombre a la siguiente pantalla
        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

}
