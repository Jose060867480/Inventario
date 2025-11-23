package com.example.inventario;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class tabla_mas_vendidos extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private Toolbar toolbarMasVendidos;
    private NavigationView navigationView;
    private Button btnGenerarDatosVenta;
    private TableLayout tableMasVendidos; // ✅ agregado

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabla_mas_vendidos);

        drawerLayout = findViewById(R.id.drawerLayoutMasVendidos);
        toolbarMasVendidos = findViewById(R.id.toolbarMasVendidos);
        navigationView = findViewById(R.id.navigationViewMasVendidos);
        tableMasVendidos = findViewById(R.id.tableMasVendidos);
        btnGenerarDatosVenta = findViewById(R.id.btnGenerarDatosVenta);

        setSupportActionBar(toolbarMasVendidos);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbarMasVendidos,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        db = FirebaseFirestore.getInstance();


        // ✅ Verificar si ya existen ventas; si no, generar históricas (enero–octubre)
        db.collection("ventas_productos")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        generarVentasHistoricas(); // solo una vez
                    } else {
                        Log.d("Firestore", "⚠️ Ya existen datos de ventas, no se volverán a generar.");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al verificar ventas: " + e.getMessage(), Toast.LENGTH_LONG).show());

        cargarProductosMasVendidos();

        btnGenerarDatosVenta.setOnClickListener(v -> generarDatosSimulados()); // botón para generar del mes actual si deseas
    }

    // 🔹 Cargar los productos más vendidos desde la colección
    private void cargarProductosMasVendidos() {
        db.collection("ventas_productos")
                .orderBy("mes")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    tableMasVendidos.removeViews(1, Math.max(0, tableMasVendidos.getChildCount() - 1)); // Limpia filas antiguas

                    for (DocumentSnapshot doc : querySnapshot) {
                        TableRow fila = new TableRow(this);
                        fila.setPadding(4, 4, 4, 4);

                        // 🔸 Columnas normales
                        TextView tvMes = crearCelda(doc.getString("mes"));
                        TextView tvCodigo = crearCelda(doc.getString("codigoProducto"));
                        TextView tvNombre = crearCelda(doc.getString("nombre"));

                        // 🔸 Cantidad editable
                        EditText etCantidad = new EditText(this);
                        etCantidad.setText(doc.getString("cantidad_vendida"));
                        etCantidad.setPadding(6, 4, 6, 4);
                        etCantidad.setBackgroundResource(R.drawable.borde_celda);
                        etCantidad.setGravity(Gravity.CENTER);
                        etCantidad.setInputType(InputType.TYPE_CLASS_NUMBER);
                        etCantidad.setTextSize(14);

                        // 🔸 Otras columnas
                        TextView tvPrecio = crearCelda(doc.getString("precio"));
                        TextView tvProveedor = crearCelda(doc.getString("proveedor"));

                        // 🔸 Botón guardar
                        Button btnGuardar = new Button(this);
                        btnGuardar.setText("💾");
                        btnGuardar.setBackgroundColor(Color.TRANSPARENT);
                        btnGuardar.setTextSize(18);

                        btnGuardar.setOnClickListener(v -> {
                            String nuevaCantidad = etCantidad.getText().toString().trim();
                            if (!nuevaCantidad.isEmpty()) {
                                db.collection("ventas_productos")
                                        .document(doc.getId())
                                        .update("cantidad_vendida", nuevaCantidad)
                                        .addOnSuccessListener(a ->
                                                Toast.makeText(this, "Cantidad actualizada ✅", Toast.LENGTH_SHORT).show())
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                            } else {
                                Toast.makeText(this, "Ingrese una cantidad válida.", Toast.LENGTH_SHORT).show();
                            }
                        });

                        // 🔸 Agregar todas las columnas a la fila
                        fila.addView(tvMes);
                        fila.addView(tvCodigo);
                        fila.addView(tvNombre);
                        fila.addView(etCantidad);
                        fila.addView(tvPrecio);
                        fila.addView(tvProveedor);
                        fila.addView(btnGuardar);

                        // 🔸 Agregar la fila completa a la tabla
                        tableMasVendidos.addView(fila);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar ventas: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }


    // Método auxiliar para crear celdas
    private TextView crearCelda(String texto) {
        TextView tv = new TextView(this);
        tv.setText(texto != null ? texto : "-");
        tv.setPadding(8, 8, 8, 8);
        tv.setBackgroundResource(R.drawable.borde_celda);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(14);

        return tv;
    }


    // 🔹 Generar ventas de todos los meses (enero a octubre) una sola vez
    private void generarVentasHistoricas() {
        String[] meses = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre"};
        String anioActual = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());

        db.collection("productos").get().addOnSuccessListener(productosSnapshot -> {
            if (productosSnapshot.isEmpty()) {
                Toast.makeText(this, "No hay productos registrados.", Toast.LENGTH_LONG).show();
                return;
            }

            for (String mes : meses) {
                // 🔹 Verificar si ya hay ventas para ese mes
                db.collection("ventas_productos")
                        .whereEqualTo("mes", mes)
                        .whereEqualTo("año", anioActual)
                        .get()
                        .addOnSuccessListener(ventasSnapshot -> {
                            if (ventasSnapshot.isEmpty()) {
                                // ✅ Si no hay ventas para ese mes, las generamos
                                for (DocumentSnapshot doc : productosSnapshot) {
                                    String codigo = doc.getString("Codigo de Producto");
                                    String nombre = doc.getString("nombre");
                                    String precio = doc.getString("precio");
                                    String proveedor = doc.getString("proveedor");

                                    String cantidadVendida = String.valueOf((int) (Math.random() * 50 + 1));

                                    Map<String, Object> datosVenta = new HashMap<>();
                                    datosVenta.put("codigoProducto", codigo);
                                    datosVenta.put("nombre", nombre);
                                    datosVenta.put("precio", precio);
                                    datosVenta.put("proveedor", proveedor);
                                    datosVenta.put("cantidad_vendida", cantidadVendida);
                                    datosVenta.put("mes", mes);
                                    datosVenta.put("año", anioActual);

                                    db.collection("ventas_productos").add(datosVenta);
                                }

                                Log.d("Firestore", "✅ Ventas generadas para el mes: " + mes);
                            } else {
                                Log.d("Firestore", "⚠️ Ya existen ventas para " + mes + " " + anioActual);
                            }
                        })
                        .addOnFailureListener(e -> Log.e("Firestore", "❌ Error al verificar " + mes, e));
            }

            Toast.makeText(this, "✅ Verificación completa: ventas de enero a octubre revisadas.", Toast.LENGTH_LONG).show();
            cargarProductosMasVendidos();
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error al obtener productos: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }


    // 🔹 Genera solo del mes actual (si no existe)
    private void generarDatosSimulados() {
        String mesActual = new SimpleDateFormat("MMMM", Locale.getDefault()).format(new Date());
        String anioActual = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());

        db.collection("ventas_productos")
                .whereEqualTo("mes", mesActual)
                .whereEqualTo("año", anioActual)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        Toast.makeText(this, "⚠️ Ya existen ventas generadas para " + mesActual + " " + anioActual, Toast.LENGTH_LONG).show();
                        return;
                    }

                    db.collection("productos")
                            .get()
                            .addOnSuccessListener(querySnapshot -> {
                                if (querySnapshot.isEmpty()) {
                                    Toast.makeText(this, "No hay productos registrados.", Toast.LENGTH_LONG).show();
                                    return;
                                }

                                for (DocumentSnapshot doc : querySnapshot) {
                                    String codigo = doc.getString("Codigo de Producto");
                                    String nombre = doc.getString("nombre");
                                    String precio = doc.getString("precio");
                                    String proveedor = doc.getString("proveedor");

                                    String cantidadVendida = String.valueOf((int) (Math.random() * 50 + 1));

                                    Map<String, Object> datosVenta = new HashMap<>();
                                    datosVenta.put("codigoProducto", codigo);
                                    datosVenta.put("nombre", nombre);
                                    datosVenta.put("precio", precio);
                                    datosVenta.put("proveedor", proveedor);
                                    datosVenta.put("cantidad_vendida", cantidadVendida);
                                    datosVenta.put("mes", mesActual);
                                    datosVenta.put("año", anioActual);

                                    db.collection("ventas_productos").add(datosVenta);
                                }

                                Toast.makeText(this, "✅ Ventas generadas para " + mesActual + " " + anioActual, Toast.LENGTH_LONG).show();
                                cargarProductosMasVendidos();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error al generar ventas: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al verificar datos existentes: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        Intent intent = null;
        if (id == R.id.nav_inventario) {
            intent = new Intent(this, menu_admin.class);
       } else if (id == R.id.nav_codigos_qr) {
            intent = new Intent(this, listado_qr.class);
        }

        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }
        return true;
    }
}
