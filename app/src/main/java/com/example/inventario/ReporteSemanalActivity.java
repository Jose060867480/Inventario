package com.example.inventario;


import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.github.mikephil.charting.BuildConfig;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;

public class ReporteSemanalActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private Button btnGenerarPDF;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reporte_semanal);

        db = FirebaseFirestore.getInstance();

        btnGenerarPDF = findViewById(R.id.btnGenerarPDF);
        btnGenerarPDF.setOnClickListener(v -> generarReportePDF());
    }

    private void generarReportePDF() {
        Calendar calendar = Calendar.getInstance();
        Date fechaFinal = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        Date fechaInicio = calendar.getTime();

        final List<Map<String, Object>> erroresList = new ArrayList<>();
        final List<Map<String, Object>> notificacionesList = new ArrayList<>();
        final List<Map<String, Object>> productosDanadosList = new ArrayList<>();
        final List<Map<String, Object>> backupsList = new ArrayList<>();

        // 1️⃣ Errores
        db.collection("logs_sistema")
                .whereEqualTo("tipo", "error")
                .whereGreaterThanOrEqualTo("fecha", fechaInicio)
                .whereLessThanOrEqualTo("fecha", fechaFinal)
                .get()
                .addOnSuccessListener(errorSnapshot -> {
                    for (DocumentSnapshot doc : errorSnapshot.getDocuments()) {
                        erroresList.add(doc.getData());
                    }

                    // 2️⃣ Notificaciones
                    db.collection("productos")
                            .whereGreaterThanOrEqualTo("fechaNotificacion", fechaInicio)
                            .whereLessThanOrEqualTo("fechaNotificacion", fechaFinal)
                            .get()
                            .addOnSuccessListener(notifSnapshot -> {
                                for (DocumentSnapshot doc : notifSnapshot.getDocuments()) {
                                    notificacionesList.add(doc.getData());
                                }

                                // 3️⃣ Productos dañados
                                db.collection("productos_dañados") // corregido
                                        .whereGreaterThanOrEqualTo("fecha_registro", fechaInicio)
                                        .whereLessThanOrEqualTo("fecha_registro", fechaFinal)
                                        .get()
                                        .addOnSuccessListener(danadosSnapshot -> {
                                            for (DocumentSnapshot doc : danadosSnapshot.getDocuments()) {
                                                productosDanadosList.add(doc.getData());
                                            }

                                            // 4️⃣ Backups
                                            db.collection("backup_productos")
                                                    .whereGreaterThanOrEqualTo("fecha_registro", fechaInicio)
                                                    .whereLessThanOrEqualTo("fecha_registro", fechaFinal)
                                                    .get()
                                                    .addOnSuccessListener(backupSnapshot -> {
                                                        for (DocumentSnapshot doc : backupSnapshot.getDocuments()) {
                                                            backupsList.add(doc.getData());
                                                        }

                                                        // Crear PDF con todos los detalles
                                                        crearPDF(
                                                                erroresList,
                                                                notificacionesList,
                                                                productosDanadosList,
                                                                backupsList,
                                                                fechaInicio,
                                                                fechaFinal
                                                        );

                                                    }).addOnFailureListener(e -> registrarLogError("Error backups: " + e.getMessage(), null));

                                        }).addOnFailureListener(e -> registrarLogError("Error productos dañados: " + e.getMessage(), null));

                            }).addOnFailureListener(e -> registrarLogError("Error notificaciones: " + e.getMessage(), null));

                }).addOnFailureListener(e -> registrarLogError("Error logs errores: " + e.getMessage(), null));
    }

    private void crearPDF(
            List<Map<String, Object>> errores,
            List<Map<String, Object>> notificaciones,
            List<Map<String, Object>> productosDanados,
            List<Map<String, Object>> backups,
            Date fechaInicio,
            Date fechaFinal
    ) {
        String fechaGenerado = new SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(new Date());
        String nombreArchivo = "ReporteSemanal_" + new SimpleDateFormat("dd-MM-yyyy_HH-mm", Locale.getDefault()).format(new Date()) + ".pdf";
        File carpeta = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File archivoPDF = new File(carpeta, nombreArchivo);

        try {
            PdfDocument pdf = new PdfDocument();
            Paint paint = new Paint();
            Paint tituloPaint = new Paint();
            tituloPaint.setTextSize(20);
            tituloPaint.setFakeBoldText(true);
            paint.setTextSize(12);

            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdf.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            int margenIzq = 30;
            int lineaFinal = pageInfo.getPageHeight() - 50;

            // ---- Contenedores mutables para lambda ----
            final PdfDocument.Page[] pageRef = {page};
            final Canvas[] canvasRef = {canvas};
            final int[] yRef = {50};

            // ---- Función para salto de página ----
            Runnable checkPagina = () -> {
                if (yRef[0] > lineaFinal) {
                    pdf.finishPage(pageRef[0]);
                    PdfDocument.PageInfo newPageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdf.getPages().size() + 1).create();
                    pageRef[0] = pdf.startPage(newPageInfo);
                    canvasRef[0] = pageRef[0].getCanvas();
                    yRef[0] = 50; // reiniciar Y
                }
            };

            // ---- Encabezado ----
            canvasRef[0].drawText("SISTEMA DE INVENTARIO – MABA CY R", margenIzq, yRef[0], tituloPaint);
            yRef[0] += 25;
            canvasRef[0].drawText("REPORTE SEMANAL", margenIzq, yRef[0], tituloPaint);
            yRef[0] += 25;
            tituloPaint.setTextSize(12);
            tituloPaint.setFakeBoldText(false);
            canvasRef[0].drawText("Semana: " + new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fechaInicio)
                    + " – " + new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fechaFinal), margenIzq, yRef[0], paint);
            yRef[0] += 18;
            canvasRef[0].drawText("Responsable: Sistema automático", margenIzq, yRef[0], paint);
            yRef[0] += 18;
            canvasRef[0].drawText("Generado el: " + fechaGenerado, margenIzq, yRef[0], paint);
            yRef[0] += 30;

            // ---- Indicadores ----
            tituloPaint.setTextSize(16);
            canvasRef[0].drawText("1. Indicadores Semanales", margenIzq, yRef[0], tituloPaint);
            yRef[0] += 25;
            paint.setTextSize(12);
            canvasRef[0].drawText("❗ Errores/Incidentes detectados: " + errores.size(), margenIzq + 10, yRef[0], paint);
            yRef[0] += 18;
            canvasRef[0].drawText("🔔 Notificaciones enviadas a proveedores: " + notificaciones.size(), margenIzq + 10, yRef[0], paint);
            yRef[0] += 18;
            canvasRef[0].drawText("📦 Productos dañados registrados: " + productosDanados.size(), margenIzq + 10, yRef[0], paint);
            yRef[0] += 18;
            canvasRef[0].drawText("💾 Backups generados: " + backups.size(), margenIzq + 10, yRef[0], paint);
            yRef[0] += 30;

            // ---- Registro de Actividades ----
            tituloPaint.setTextSize(14);
            canvasRef[0].drawText("2. Registro de Actividades", margenIzq, yRef[0], tituloPaint);
            yRef[0] += 25;

            // ---- 2.1 Errores ----
            canvasRef[0].drawText("2.1 Errores / Incidentes", margenIzq + 10, yRef[0], tituloPaint);
            yRef[0] += 20;
            tituloPaint.setTextSize(12);
            tituloPaint.setFakeBoldText(true);
            canvasRef[0].drawText("Fecha", margenIzq + 20, yRef[0], tituloPaint);
            canvasRef[0].drawText("Mensaje", margenIzq + 150, yRef[0], tituloPaint);
            yRef[0] += 15;
            canvasRef[0].drawLine(margenIzq + 20, yRef[0], 550, yRef[0], paint);
            yRef[0] += 10;
            tituloPaint.setFakeBoldText(false);

            for (Map<String, Object> e : errores) {
                checkPagina.run();
                Date fecha = e.get("fecha") != null ? ((Timestamp) e.get("fecha")).toDate() : new Date();
                canvasRef[0].drawText(new SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(fecha), margenIzq + 20, yRef[0], paint);
                String mensaje = getStringValue(e, "mensaje");
                String[] palabras = mensaje.split(" ");
                if (palabras.length > 10) { // mostrar solo las primeras 10 palabras
                    mensaje = String.join(" ", Arrays.copyOfRange(palabras, 0, 10)) + "...";
                }

                yRef[0] = drawMultilineText(canvasRef[0], mensaje, margenIzq + 170, yRef[0], paint, 300);

            }
            yRef[0] += 10;

            // ---- 2.2 Notificaciones ----
            canvasRef[0].drawText("2.2 Notificaciones enviadas", margenIzq + 10, yRef[0], tituloPaint);
            yRef[0] += 20;
            tituloPaint.setFakeBoldText(true);
            canvasRef[0].drawText("Fecha", margenIzq + 20, yRef[0], tituloPaint);
            canvasRef[0].drawText("Producto", margenIzq + 120, yRef[0], tituloPaint);
            canvasRef[0].drawText("Proveedor", margenIzq + 280, yRef[0], tituloPaint);
            canvasRef[0].drawText("Mensaje", margenIzq + 400, yRef[0], tituloPaint);
            yRef[0] += 15;
            canvasRef[0].drawLine(margenIzq + 20, yRef[0], 550, yRef[0], paint);
            yRef[0] += 10;
            tituloPaint.setFakeBoldText(false);

            for (Map<String,Object> n : notificaciones) {
                checkPagina.run();
                Date fecha = n.get("fechaNotificacion") != null ? ((Timestamp)n.get("fechaNotificacion")).toDate() : new Date();
                canvasRef[0].drawText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fecha), margenIzq + 20, yRef[0], paint);
                canvasRef[0].drawText(getStringValue(n, "nombre"), margenIzq + 120, yRef[0], paint);
                canvasRef[0].drawText(getStringValue(n, "proveedor"), margenIzq + 280, yRef[0], paint);
                drawMultilineText(canvasRef[0], getStringValue(n, "mensajeNotificado"), margenIzq + 400, yRef[0], paint, 150);
                yRef[0] += paint.getTextSize() + 4;
                yRef[0] += 18;
            }
            yRef[0] += 10;

            // ---- 2.3 Productos dañados (sin motivo) ----
            canvasRef[0].drawText("2.3 Productos dañados", margenIzq + 10, yRef[0], tituloPaint);
            yRef[0] += 20;
            tituloPaint.setFakeBoldText(true);
            canvasRef[0].drawText("Fecha", margenIzq + 20, yRef[0], tituloPaint);
            canvasRef[0].drawText("Código", margenIzq + 120, yRef[0], tituloPaint);
            canvasRef[0].drawText("Nombre", margenIzq + 250, yRef[0], tituloPaint);
            yRef[0] += 15;
            canvasRef[0].drawLine(margenIzq + 20, yRef[0], 550, yRef[0], paint);
            yRef[0] += 10;
            tituloPaint.setFakeBoldText(false);

            for (Map<String,Object> p : productosDanados) {
                checkPagina.run();
                Date fecha = p.get("fecha_registro") != null ? ((Timestamp)p.get("fecha_registro")).toDate() : new Date();
                canvasRef[0].drawText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fecha), margenIzq + 20, yRef[0], paint);
                canvasRef[0].drawText(getStringValue(p, "Codigo de Producto"), margenIzq + 120, yRef[0], paint);
                canvasRef[0].drawText(getStringValue(p, "nombre"), margenIzq + 250, yRef[0], paint);
                yRef[0] += 18;
            }
            yRef[0] += 10;

            // ---- 2.4 Backups ----
            canvasRef[0].drawText("2.4 Backups generados", margenIzq + 10, yRef[0], tituloPaint);
            yRef[0] += 20;
            tituloPaint.setFakeBoldText(true);
            canvasRef[0].drawText("Fecha", margenIzq + 20, yRef[0], tituloPaint);
            canvasRef[0].drawText("Archivo", margenIzq + 200, yRef[0], tituloPaint);
            canvasRef[0].drawText("Estado", margenIzq + 400, yRef[0], tituloPaint);
            yRef[0] += 15;
            canvasRef[0].drawLine(margenIzq + 20, yRef[0], 550, yRef[0], paint);
            yRef[0] += 10;
            tituloPaint.setFakeBoldText(false);

            for (Map<String,Object> b : backups) {
                checkPagina.run();
                Date fecha = b.get("fecha_registro") != null ? ((Timestamp)b.get("fecha_registro")).toDate() : new Date();
                canvasRef[0].drawText(new SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(fecha), margenIzq + 20, yRef[0], paint);
                canvasRef[0].drawText(getStringValue(b, "nombre"), margenIzq + 200, yRef[0], paint);
                canvasRef[0].drawText("✔ Correcto", margenIzq + 400, yRef[0], paint);
                yRef[0] += 18;
            }

            pdf.finishPage(pageRef[0]);
            pdf.writeTo(new FileOutputStream(archivoPDF));
            pdf.close();

            Toast.makeText(this, "PDF generado en Descargas:\n" + archivoPDF.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            registrarLogError("Error al generar PDF: " + e.getMessage(), null);
        }
    }
    private int drawMultilineText(Canvas canvas, String text, int x, int y, Paint paint, int maxWidth) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String testLine = line + word + " ";
            if (paint.measureText(testLine) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint);
                y += paint.getTextSize() + 4;
                line = new StringBuilder(word + " ");
            } else {
                line.append(word).append(" ");
            }
        }
        canvas.drawText(line.toString(), x, y, paint);

        return y + (int) paint.getTextSize() + 4;
    }


    // Función helper para evitar nulls
    private String getStringValue(Map<String, Object> map, String key) {
        return map.get(key) != null ? map.get(key).toString() : "N/A";
    }
    private void registrarLogError(String mensaje, @Nullable String productoId) {
        Map<String, Object> logError = new HashMap<>();
        logError.put("tipo", "error");
        logError.put("mensaje", mensaje);
        if (productoId != null) {
            logError.put("productoId", productoId);
        }
        logError.put("fecha", FieldValue.serverTimestamp());

        db.collection("logs_sistema")
                .add(logError)
                .addOnSuccessListener(docRef -> Log.d("LOG_ERROR", "Log registrado: " + docRef.getId()))
                .addOnFailureListener(e -> Log.e("LOG_ERROR", "No se pudo registrar log: " + e.getMessage()));
    }


}