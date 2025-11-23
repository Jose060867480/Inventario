package com.example.inventario;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GraficoActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private PieChart pieChart;

    private FirebaseFirestore db;

    private DrawerLayout drawerLayout;
    private androidx.appcompat.widget.Toolbar toolbarGrafico;
    private NavigationView navigationView;
    private BarChart barChartTiempo;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grafico);

        // 🔹 Firestore
        db = FirebaseFirestore.getInstance();

        // 🔹 Referencias UI
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbarGrafico = findViewById(R.id.toolbarGrafico);
        navigationView = findViewById(R.id.navigationView);

        setSupportActionBar(toolbarGrafico);

        // Botón hamburguesa
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbarGrafico,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Título opcional con nombre del admin
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");
        if (getSupportActionBar() != null && nombreAdmin != null) {
            getSupportActionBar().setTitle("Hola, " + nombreAdmin);
        }

        View headerView = navigationView.getHeaderView(0);
        TextView tvHeaderNombre = headerView.findViewById(R.id.tvHeaderNombre);
        tvHeaderNombre.setText("👋 Hola, " + nombreAdmin);

        // 🔹 Charts
        pieChart = findViewById(R.id.pieChart);
        barChartTiempo = findViewById(R.id.barChartTiempo);

        cargarDatosGrafico();          // PieChart
        cargarDatosTiempoProveedor();  // BarChart

        // Botón atrás con DrawerLayout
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

    // 🔹 PieChart: Respondidos vs No Respondidos
    private void cargarDatosGrafico() {
        db.collection("productos_dañados")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int respondidos = 0;
                    int noRespondidos = 0;

                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Boolean r = doc.getBoolean("respondido");
                        if (r != null && r) {
                            respondidos++;
                        } else {
                            noRespondidos++;
                        }
                    }

                    mostrarGrafico(respondidos, noRespondidos);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error cargando datos", Toast.LENGTH_SHORT).show()
                );
    }

    private void mostrarGrafico(int respondidos, int noRespondidos) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(respondidos, "Respondidos"));
        entries.add(new PieEntry(noRespondidos, "No Respondidos"));

        PieDataSet dataSet = new PieDataSet(entries, "Estado de Respuestas");
        dataSet.setColors(new int[]{Color.GREEN, Color.RED});
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Productos");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    // 🔹 BarChart: Porcentaje de respuestas rápidas por proveedor
    private void cargarDatosTiempoProveedor() {
        db.collection("productos_dañados")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    String[] rangos = {"0-5 min", "6-15 min", "16-30 min", "1-3 h", "4+ horas", "1 día+"};

                    Map<String, List<Long>> tiemposPorProveedor = new LinkedHashMap<>();

                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String proveedor = doc.getString("proveedor");
                        Timestamp fechaRegistro = doc.getTimestamp("fecha_registro");
                        Timestamp fechaRespuesta = doc.getTimestamp("fecha_respuesta");

                        if (proveedor != null && fechaRegistro != null && fechaRespuesta != null) {
                            long diffMinutos = (fechaRespuesta.toDate().getTime() - fechaRegistro.toDate().getTime()) / (1000 * 60);
                            tiemposPorProveedor.computeIfAbsent(proveedor, k -> new ArrayList<>()).add(diffMinutos);
                        }
                    }

                    List<BarEntry> entries = new ArrayList<>();
                    List<Integer> colores = new ArrayList<>();
                    List<String> proveedores = new ArrayList<>();
                    int index = 0;

                    for (Map.Entry<String, List<Long>> entry : tiemposPorProveedor.entrySet()) {
                        List<Long> tiempos = entry.getValue();
                        double promedio = tiempos.stream().mapToLong(Long::longValue).average().orElse(tiempos.get(0));

                        float valorFinal;

                        // 📌 Calcular rango SEGÚN tiempo REAL
                        if (promedio <= 5) valorFinal = 0;
                        else if (promedio <= 15) valorFinal = 1;
                        else if (promedio <= 30) valorFinal = 2;
                        else if (promedio <= 180) valorFinal = 3;
                        else if (promedio <= 240) valorFinal = 4;
                        else valorFinal = 5;

                        // 🎨 Colores automáticos según el tiempo
                        if (valorFinal <= 2) colores.add(Color.parseColor("#4CAF50")); // Verde
                        else if (valorFinal == 3) colores.add(Color.parseColor("#FFEB3B")); // Amarillo
                        else if (valorFinal == 4) colores.add(Color.parseColor("#FF9800")); // Naranja
                        else colores.add(Color.parseColor("#F44336")); // Rojo

                        entries.add(new BarEntry(index, valorFinal));
                        proveedores.add(entry.getKey());
                        index++;
                    }

                    BarDataSet dataSet = new BarDataSet(entries, "");
                    dataSet.setColors(colores);
                    dataSet.setValueTextSize(12f);
                    dataSet.setValueTextColor(Color.BLACK);

                    dataSet.setValueFormatter(new ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            return rangos[(int)value];
                        }
                    });

                    BarData data = new BarData(dataSet);
                    data.setBarWidth(0.6f);
                    barChartTiempo.setData(data);

                    // 🟢 EJE X = nombres rectos
                    XAxis xAxis = barChartTiempo.getXAxis();
                    xAxis.setValueFormatter(new IndexAxisValueFormatter(proveedores));
                    xAxis.setGranularity(1f);
                    xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                    xAxis.setDrawGridLines(false);
                    xAxis.setLabelRotationAngle(0f);
                    xAxis.setTextSize(12f);

                    // 🟢 EJE Y = Rangos
                    YAxis yAxisLeft = barChartTiempo.getAxisLeft();
                    yAxisLeft.setGranularity(1f);
                    yAxisLeft.setAxisMinimum(0f);
                    yAxisLeft.setAxisMaximum(5f);
                    yAxisLeft.setValueFormatter(new IndexAxisValueFormatter(rangos));
                    yAxisLeft.setDrawGridLines(true);
                    yAxisLeft.setDrawAxisLine(false);
                    yAxisLeft.setTextSize(12f);

                    barChartTiempo.getAxisRight().setEnabled(false);
                    barChartTiempo.getLegend().setEnabled(false);
                    barChartTiempo.getDescription().setEnabled(false);

                    barChartTiempo.setFitBars(true);
                    barChartTiempo.animateY(1000);
                    barChartTiempo.invalidate();

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error cargando datos de tiempo", Toast.LENGTH_SHORT).show()
                );
    }

    // 🔹 Drawer navigation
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
        } else if (id == R.id.nav_control_respuestas) {
            intent = new Intent(this, GraficoActivity.class);
        }

        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}