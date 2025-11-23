package com.example.inventario;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.components.Legend;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.FirebaseFirestore;

public class productos_mas_vendidos extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayoutMasVendidos;
    private Toolbar toolbarMasVendidos;
    private NavigationView navigationViewMasVendidos;
    private FirebaseFirestore db;
    private Button btnGenerarDatosVenta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productmasvendidos);

        drawerLayoutMasVendidos = findViewById(R.id.drawerLayoutMasVendidos);
        toolbarMasVendidos = findViewById(R.id.toolbarMasVendidos);
        navigationViewMasVendidos = findViewById(R.id.navigationViewMasVendidos);
        btnGenerarDatosVenta = findViewById(R.id.btnGenerarDatosVenta);
        setSupportActionBar(toolbarMasVendidos);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayoutMasVendidos, toolbarMasVendidos,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayoutMasVendidos.addDrawerListener(toggle);
        toggle.syncState();
        navigationViewMasVendidos.setNavigationItemSelectedListener(this);

        db = FirebaseFirestore.getInstance();
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");

        if (nombreAdmin != null && !nombreAdmin.isEmpty()) {
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle("Bienvenido, " + nombreAdmin);

            View headerView = navigationViewMasVendidos.getHeaderView(0);
            TextView tvHeaderNombre = headerView.findViewById(R.id.tvHeaderNombre); // 👈 Igual que en menu_admin
            if (tvHeaderNombre != null)
                tvHeaderNombre.setText("👋 Hola, " + nombreAdmin);
        }

        LinearLayout contenedorGraficos = findViewById(R.id.contenedorGraficos);
        contenedorGraficos.removeAllViews();



        db.collection("ventas_productos")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    // Map para guardar los datos por mes
                    Map<String, List<DocumentSnapshot>> datosPorMes = new HashMap<>();
                    for (DocumentSnapshot doc : querySnapshot) {
                        String mes = doc.getString("mes");
                        if (mes != null && !mes.isEmpty()) {
                            mes = mes.toLowerCase();
                            if (!datosPorMes.containsKey(mes)) datosPorMes.put(mes, new ArrayList<>());
                            datosPorMes.get(mes).add(doc);
                        }
                    }

                    // Procesar los meses en orden
                    List<String> ordenMeses = Arrays.asList("enero","febrero","marzo","abril","mayo","junio","julio","agosto","septiembre","octubre","noviembre","diciembre");

                    for (String mes : ordenMeses) {
                        if (!datosPorMes.containsKey(mes)) continue; // Saltar meses sin datos

                        List<DocumentSnapshot> ventasMes = datosPorMes.get(mes);

                        // 🔹 Crear entradas y nombres
                        List<BarEntry> entries = new ArrayList<>();
                        List<String> nombres = new ArrayList<>();
                        int index = 0;

                        for (DocumentSnapshot docMes : ventasMes) {
                            String nombre = docMes.getString("nombre");
                            String cantidadStr = docMes.getString("cantidad_vendida");
                            float cantidad = 0f;
                            if (cantidadStr != null && !cantidadStr.isEmpty()) {
                                try { cantidad = Float.parseFloat(cantidadStr); }
                                catch (NumberFormatException e) { cantidad = 0f; }
                            }

                            if (nombre != null && cantidad > 0) {
                                entries.add(new BarEntry(index, cantidad));
                                nombres.add(nombre);
                                index++;
                            }
                        }

                        if (entries.isEmpty()) {
                            entries.add(new BarEntry(0, 0f));
                            nombres.add("Sin ventas");
                        }

                        int[] colores = {
                                Color.rgb(244, 67, 54), Color.rgb(33, 150, 243), Color.rgb(76, 175, 80),
                                Color.rgb(255, 235, 59), Color.rgb(156, 39, 176), Color.rgb(255, 152, 0),
                                Color.rgb(0, 188, 212), Color.rgb(205, 220, 57), Color.rgb(121, 85, 72),
                                Color.rgb(63, 81, 181), Color.rgb(233, 30, 99), Color.rgb(0, 150, 136),
                                Color.rgb(255, 87, 34), Color.rgb(96, 125, 139)
                        };

                        // 🔹 Contenedor para Título + Leyenda + Gráfico
                        LinearLayout contenedorMes = new LinearLayout(this);
                        contenedorMes.setOrientation(LinearLayout.VERTICAL);
                        contenedorMes.setLayoutParams(new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        ));

                        // 🔹 Título del mes
                        TextView tituloMes = new TextView(this);
                        tituloMes.setText("📅 " + mes.toUpperCase());
                        tituloMes.setTextSize(20f);
                        tituloMes.setTypeface(Typeface.DEFAULT_BOLD);
                        tituloMes.setPadding(0, 40, 0, 10);
                        tituloMes.setGravity(Gravity.CENTER);
                        contenedorMes.addView(tituloMes);

                        // 🔹 Leyenda
                        LinearLayout leyendaLayout = new LinearLayout(this);
                        leyendaLayout.setOrientation(LinearLayout.VERTICAL);
                        leyendaLayout.setPadding(20, 10, 20, 10);
                        leyendaLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));
                        leyendaLayout.setLayoutParams(new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        ));

                        for (int i = 0; i < nombres.size(); i++) {
                            LinearLayout fila = new LinearLayout(this);
                            fila.setOrientation(LinearLayout.HORIZONTAL);
                            fila.setPadding(5, 5, 5, 5);

                            View colorView = new View(this);
                            LinearLayout.LayoutParams colorParams = new LinearLayout.LayoutParams(40, 40);
                            colorParams.setMargins(0, 0, 20, 0);
                            colorView.setLayoutParams(colorParams);
                            colorView.setBackgroundColor(colores[i % colores.length]);

                            TextView nombreView = new TextView(this);
                            nombreView.setText(nombres.get(i));
                            nombreView.setTextSize(14f);

                            fila.addView(colorView);
                            fila.addView(nombreView);
                            leyendaLayout.addView(fila);
                        }

                        contenedorMes.addView(leyendaLayout);

                        // 🔹 Gráfico
                        HorizontalBarChart barChart = new HorizontalBarChart(this);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                900
                        );
                        params.setMargins(0, 20, 0, 60);
                        barChart.setLayoutParams(params);
                        barChart.getDescription().setEnabled(false);
                        barChart.setDrawValueAboveBar(true);
                        barChart.setPinchZoom(false);
                        barChart.setFitBars(true);

                        BarDataSet dataSet = new BarDataSet(entries, "");
                        List<Integer> listaColores = new ArrayList<>();
                        for (int i = 0; i < entries.size(); i++) {
                            listaColores.add(colores[i % colores.length]);
                        }
                        dataSet.setColors(listaColores);

                        BarData data = new BarData(dataSet);
                        data.setBarWidth(0.9f);
                        data.setValueTextSize(12f);
                        barChart.setData(data);

// 🔹 Agregar MarkerView para mostrar nombre del producto al tocar
                        NombreProductoMarkerView marker = new NombreProductoMarkerView(this, R.layout.marker_layout, nombres);
                        barChart.setMarker(marker);
                        barChart.setHighlightPerTapEnabled(true);

                        barChart.getXAxis().setDrawLabels(false);
                        barChart.getXAxis().setDrawGridLines(false);
                        barChart.getAxisLeft().setDrawGridLines(false);
                        barChart.getAxisRight().setDrawGridLines(false);
                        barChart.getLegend().setEnabled(false);

                        barChart.invalidate();
                        contenedorMes.addView(barChart);

                        // 🔹 Agregar todo al contenedor principal
                        contenedorGraficos.addView(contenedorMes);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al obtener meses: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );


        btnGenerarDatosVenta.setOnClickListener(v -> {
            Intent intent = new Intent(productos_mas_vendidos.this, tabla_mas_vendidos.class);
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutMasVendidos.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutMasVendidos.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }



    // 🔹 Menú lateral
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
            intent = new Intent(this, lista_almaceneros.class);
        }else if (id == R.id.nav_control_respuestas) {
            // 🔹 Aquí abres la Activity de tu gráfico de control de respuestas
            intent = new Intent(productos_mas_vendidos.this, GraficoActivity.class);
        }


        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }

        drawerLayoutMasVendidos.closeDrawer(GravityCompat.START);
        return true;
    }

}