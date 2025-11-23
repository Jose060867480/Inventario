package com.example.inventario;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.inventario.EmailSender;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.*;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.ListItem;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

import com.example.inventario.EmailReceiver;

public class productos_danados extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayoutDanados;
    private Toolbar toolbarDanados;
    private NavigationView navigationViewDanados;

    private RecyclerView rvProductosDanados;
    private List<ProductoDanado> listaDanados; // ✅ ahora usa ProductoDanado
    private ProductoDanadoAdapter productoDanadoAdapter; // 👈 tu adapter personalizado

    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productos_danados);
        Button btnAgregarDanado = findViewById(R.id.btnAgregarDanado);

        // 🔹 Inicializar Drawer, Toolbar y Navigation
        drawerLayoutDanados = findViewById(R.id.drawerLayoutDanados);
        toolbarDanados = findViewById(R.id.toolbarDanados);
        navigationViewDanados = findViewById(R.id.navigationViewDanados);
        EditText etBuscarProducto = findViewById(R.id.etBuscarDanado);


        etBuscarProducto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarProductos(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        setSupportActionBar(toolbarDanados);

        // 🔹 Configurar botón hamburguesa
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutDanados,
                toolbarDanados,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayoutDanados.addDrawerListener(toggle);
        toggle.syncState();
        navigationViewDanados.setNavigationItemSelectedListener(this);

        // 🔹 Inicializar Firestore
        db = FirebaseFirestore.getInstance();
        // 🔹 Código temporal para eliminar "pantalla digitel"

        // 🔹 Mostrar nombre del admin
        String nombreAdmin = getIntent().getStringExtra("nombreAdmin");
        if (nombreAdmin != null && !nombreAdmin.isEmpty()) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Bienvenido - " + nombreAdmin);
            }
            View headerView = navigationViewDanados.getHeaderView(0);
            TextView tvHeaderNombre = headerView.findViewById(R.id.tvHeaderNombre);
            if (tvHeaderNombre != null) {
                tvHeaderNombre.setText("👋 Hola, " + nombreAdmin);
            }
        }

        // 🔹 Configurar RecyclerView
        rvProductosDanados = findViewById(R.id.rvProductosDanados);
        rvProductosDanados.setLayoutManager(new LinearLayoutManager(this));
        listaDanados = new ArrayList<>();
        productoDanadoAdapter = new ProductoDanadoAdapter(this, listaDanados);
        rvProductosDanados.setAdapter(productoDanadoAdapter);
        btnAgregarDanado.setOnClickListener(v -> {
            String[] opciones = {"Agregar por código", "Agregar por QR"};

            new AlertDialog.Builder(productos_danados.this)
                    .setTitle("Agregar producto dañado")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {mostrarDialogoCodigo();
                        } else {
                            Intent intent = new Intent(productos_danados.this, ScannerQRdanados.class);
                            startActivityForResult(intent, 2001);
                        }
                    })
                    .show();
        });

        // 🔹 Cargar productos dañados desde Firestore
        cargarProductosDanados();
        EmailReceiver.revisarRespuestas(this);
        PeriodicWorkRequest revisarCorreosRequest =
                new PeriodicWorkRequest.Builder(EmailWorker.class, 1, TimeUnit.MINUTES)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "RevisarCorreosWorker",
                ExistingPeriodicWorkPolicy.UPDATE,
                revisarCorreosRequest
        );

        // 🔹 Cerrar Drawer al presionar atrás
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutDanados.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutDanados.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // 🔹 Método para obtener los productos dañados de Firestore
    private void cargarProductosDanados() {
        db.collection("productos_dañados")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Log.e("ADAPTER_DEBUG", "Error al escuchar cambios: " + e.getMessage());
                        Toast.makeText(this, "Error al escuchar cambios", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshots != null) {
                        listaDanados.clear();
                        Date ahora = new Date();

                        for (QueryDocumentSnapshot doc : snapshots) {
                            if (!doc.exists()) {
                                Log.w("ADAPTER_DEBUG", "Documento eliminado: " + doc.getId());
                                continue;
                            }

                            // 🔹 Manejar campos booleanos manualmente
                            Object notificadoObj = doc.get("notificado");
                            Boolean notificado = false;
                            if (notificadoObj instanceof Boolean) {
                                notificado = (Boolean) notificadoObj;
                            } else if (notificadoObj instanceof String) {
                                notificado = Boolean.parseBoolean((String) notificadoObj);
                            } else if (notificadoObj instanceof Number) {
                                notificado = ((Number) notificadoObj).intValue() != 0;
                            }

                            Object respondidoObj = doc.get("respondido");
                            Boolean respondido = false;
                            if (respondidoObj instanceof Boolean) {
                                respondido = (Boolean) respondidoObj;
                            } else if (respondidoObj instanceof String) {
                                respondido = Boolean.parseBoolean((String) respondidoObj);
                            } else if (respondidoObj instanceof Number) {
                                respondido = ((Number) respondidoObj).intValue() != 0;
                            }

                            // 🔹 Obtener estado actual desde Firestore
                            String estadoActual = doc.getString("estado");

                            // 🔹 Crear objeto ProductoDanado
                            ProductoDanado producto = new ProductoDanado(
                                    doc.getString("Codigo de Producto"),
                                    doc.getString("nombre"),
                                    doc.getString("categoria"),
                                    doc.getString("precio"),
                                    doc.getString("cantidad"),
                                    doc.getString("proveedor"),
                                    doc.getString("descripcion"),
                                    doc.getString("motivo"),
                                    estadoActual,
                                    doc.get("fecha_registro") instanceof com.google.firebase.Timestamp ?
                                            (com.google.firebase.Timestamp) doc.get("fecha_registro") : null,
                                    respondido,
                                    notificado
                            );

                            // 🔹 Solo cambiar a “Respondido” si antes era Pendiente o Alerta
                            if (Boolean.TRUE.equals(respondido) && Boolean.TRUE.equals(notificado)
                                    && ("Pendiente".equalsIgnoreCase(estadoActual) || "Alerta".equalsIgnoreCase(estadoActual))) {
                                producto.setEstado("Respondido");
                            }

                            // 🔹 Logs de depuración
                            Log.d("ADAPTER_DEBUG", "Producto: " + producto.getNombre() +
                                    " | Estado: " + producto.getEstado() +
                                    " | Respondido: " + producto.getRespondido() +
                                    " | Notificado: " + producto.getNotificado() +
                                    " | Fecha registro: " + (producto.getFecha_registro() != null ? producto.getFecha_registro().toDate() : "null"));

                            // 🔹 Cambiar a “Alerta” si no respondió tras 1 min
                            if ("Pendiente".equalsIgnoreCase(estadoActual)
                                    && !Boolean.TRUE.equals(producto.getRespondido())) {

                                Object timestampObj = doc.get("fecha_registro");
                                if (timestampObj instanceof com.google.firebase.Timestamp) {
                                    com.google.firebase.Timestamp timestamp = (com.google.firebase.Timestamp) timestampObj;
                                    Date fechaRegistro = timestamp.toDate();
                                    long diff = ahora.getTime() - fechaRegistro.getTime();

                                    Log.d("ALERTA_DEBUG", "Producto: " + producto.getNombre() +
                                            " | Respondido: " + producto.getRespondido() +
                                            " | Diff(ms): " + diff);

                                    if (diff >= 60 * 1000) { // 1 minuto
                                        producto.setEstado("Alerta");
                                        Map<String, Object> update = new HashMap<>();
                                        update.put("estado", "Alerta");

                                        db.collection("productos_dañados")
                                                .whereEqualTo("Codigo de Producto", producto.getCodigo())
                                                .get()
                                                .addOnSuccessListener(query -> {
                                                    for (DocumentSnapshot d : query) {
                                                        d.getReference().set(update, SetOptions.merge());
                                                    }
                                                });
                                    }
                                }
                            }

                            listaDanados.add(producto);
                        }

                        Log.d("ADAPTER_DEBUG", "Lista actualizada. Total productos en listaDanados: " + listaDanados.size());
                        productoDanadoAdapter.notifyDataSetChanged();
                    }
                });
    }






    private void filtrarProductos(String texto) {
        List<ProductoDanado> listaFiltrada = new ArrayList<>();

        for (ProductoDanado p : listaDanados) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                    p.getCodigo().toLowerCase().contains(texto.toLowerCase()) ||
                    String.valueOf(p.getCantidad()).toLowerCase().contains(texto.toLowerCase())) {
                listaFiltrada.add(p);
            }
        }

        productoDanadoAdapter = new ProductoDanadoAdapter(this, listaFiltrada);
        rvProductosDanados.setAdapter(productoDanadoAdapter);
    }
    private void mostrarDialogoCodigo() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_agregar_codigo, null);
        EditText etCodigo = view.findViewById(R.id.etCodigo);
        EditText etCantidad = view.findViewById(R.id.etCantidad);
        EditText etMotivo = view.findViewById(R.id.etMotivo);

        new AlertDialog.Builder(this)
                .setTitle("Agregar por código")
                .setView(view)
                .setPositiveButton("Agregar", (dialog, which) -> {
                    String codigo = etCodigo.getText().toString().trim();
                    String cantidad = etCantidad.getText().toString().trim();
                    String motivo = etMotivo.getText().toString().trim();

                    if (!codigo.isEmpty() && !cantidad.isEmpty() && !motivo.isEmpty()) {
                        buscarProductoPorCodigo(codigo, cantidad, motivo);
                    } else {
                        Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    private void buscarProductoPorCodigo(String codigo, String cantidad, String motivo) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 📍 Paso 1: verificar si ya existe el producto dañado con ese código
        db.collection("productos_dañados")
                .whereEqualTo("Codigo de Producto", codigo)
                .get()
                .addOnSuccessListener(existingDocs -> {
                    if (!existingDocs.isEmpty()) {
                        // ⚠️ Ya existe
                        Toast.makeText(this, "Este producto ya fue registrado como dañado", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // 📍 Paso 2: buscar producto en la colección principal
                    db.collection("productos")
                            .whereEqualTo("Codigo de Producto", codigo)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (!queryDocumentSnapshots.isEmpty()) {
                                    DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);

                                    final String nombre = document.getString("nombre");
                                    final String descripcion = document.getString("descripcion");
                                    final String categoria = document.getString("categoria");
                                    final String proveedor = document.getString("proveedor");
                                    final String precio = document.getString("precio");
                                    final String cantidadActual = document.getString("cantidad");
                                    final String cantidadReducirStr = cantidad;

                                    Map<String, Object> productoDanado = new HashMap<>();
                                    productoDanado.put("Codigo de Producto", codigo);
                                    productoDanado.put("nombre", nombre != null ? nombre : "");
                                    productoDanado.put("descripcion", descripcion != null ? descripcion : "");
                                    productoDanado.put("categoria", categoria != null ? categoria : "");
                                    productoDanado.put("proveedor", proveedor != null ? proveedor : "");
                                    productoDanado.put("precio", precio != null ? precio : "");
                                    productoDanado.put("cantidad", cantidad);
                                    productoDanado.put("motivo", motivo);
                                    productoDanado.put("fecha_registro", new Date());
                                    productoDanado.put("estado", "Pendiente");
                                    productoDanado.put("notificado", false);
                                    productoDanado.put("respondido", false);

                                    // 📍 Paso 3: agregar producto dañado si no existe duplicado
                                    db.collection("productos_dañados")
                                            .add(productoDanado)
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(this, "Producto dañado agregado correctamente", Toast.LENGTH_SHORT).show();

                                                // 🔹 Buscar correo del proveedor
                                                db.collection("proveedor")
                                                        .whereEqualTo("nombre", proveedor)
                                                        .get()
                                                        .addOnSuccessListener(proveedorDocs -> {
                                                            if (!proveedorDocs.isEmpty()) {
                                                                String correoProveedor = proveedorDocs.getDocuments().get(0).getString("correo");

                                                                if (correoProveedor != null && !correoProveedor.isEmpty()) {
                                                                    Date fechaRegistro = (Date) productoDanado.get("fecha_registro"); // obtienes la fecha exacta
                                                                    enviarCorreoProveedor(
                                                                            correoProveedor,
                                                                            proveedor,
                                                                            nombre,
                                                                            cantidad,
                                                                            motivo,
                                                                            codigo,          // 🔹 código del producto
                                                                            fechaRegistro    // 🔹 fecha de registro para identificar el doc
                                                                    );
                                                                } else {
                                                                    Toast.makeText(this, "No se encontró correo del proveedor.", Toast.LENGTH_SHORT).show();
                                                                }
                                                            } else {
                                                                Toast.makeText(this, "Proveedor no encontrado.", Toast.LENGTH_SHORT).show();
                                                            }
                                                        });

                                                // 🔹 Actualizar cantidad del producto general
                                                try {
                                                    int cantidadTotal = Integer.parseInt(cantidadActual);
                                                    int cantidadReducir = Integer.parseInt(cantidadReducirStr);
                                                    final int nuevaCantidad = Math.max(cantidadTotal - cantidadReducir, 0);

                                                    Map<String, Object> update = new HashMap<>();
                                                    update.put("cantidad", String.valueOf(nuevaCantidad));

                                                    db.collection("productos")
                                                            .document(document.getId())
                                                            .update(update)
                                                            .addOnSuccessListener(unused -> {
                                                                Toast.makeText(this, "Cantidad actualizada: " + nuevaCantidad, Toast.LENGTH_SHORT).show();
                                                            })
                                                            .addOnFailureListener(e -> {
                                                                Toast.makeText(this, "Error al actualizar cantidad: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                            });

                                                } catch (NumberFormatException e) {
                                                    Toast.makeText(this, "Error: cantidad no válida en Firestore", Toast.LENGTH_SHORT).show();
                                                }

                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(this, "Error al registrar producto dañado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            });

                                } else {
                                    Toast.makeText(this, "No se encontró el producto con código: " + codigo, Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al buscar producto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al verificar duplicados: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private File generarContratoPDF(String nombreProveedor, String nombreProducto, String cantidad, String motivo) {
        File pdfFile = new File(getExternalFilesDir(null), "DocumentoCompra_" + nombreProducto + ".pdf");

        try {
            OutputStream outputStream = new FileOutputStream(pdfFile);
            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, outputStream);
            document.open();

            // 📌 Logo de la empresa
            try {
                Drawable d = getDrawable(R.drawable.logo_usuario); // Asegúrate de tener maba_logo.png en drawable
                Bitmap bmp = ((BitmapDrawable) d).getBitmap();
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
                Image logo = Image.getInstance(stream.toByteArray());
                logo.scaleToFit(100, 100);
                logo.setAlignment(Image.ALIGN_LEFT);
                document.add(logo);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 🏢 Título principal
            Paragraph titulo = new Paragraph("DOCUMENTO DE COMPRA - MABA CYR AUTOPARTES",
                    new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.BLACK));
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            // Línea divisoria
            document.add(new Paragraph("──────────────────────────────────────────────\n",
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.GRAY)));

            document.add(new Paragraph("Fecha de emisión: " +
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())));
            document.add(new Paragraph("\n\n"));

            // 📋 Tabla con datos principales
            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(100);
            tabla.setSpacingBefore(10f);
            tabla.setSpacingAfter(10f);

            Font negrita = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            tabla.addCell(new PdfPCell(new Phrase("Proveedor:", negrita)));
            tabla.addCell(new PdfPCell(new Phrase(nombreProveedor, normal)));

            tabla.addCell(new PdfPCell(new Phrase("Producto:", negrita)));
            tabla.addCell(new PdfPCell(new Phrase(nombreProducto, normal)));

            tabla.addCell(new PdfPCell(new Phrase("Cantidad:", negrita)));
            tabla.addCell(new PdfPCell(new Phrase(cantidad, normal)));

            tabla.addCell(new PdfPCell(new Phrase("Motivo de observación:", negrita)));
            tabla.addCell(new PdfPCell(new Phrase(motivo, normal)));

            document.add(tabla);

            // ⚠️ Cláusulas
            Paragraph clausulasTitulo = new Paragraph("Cláusulas sobre productos dañados",
                    new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.DARK_GRAY));
            clausulasTitulo.setAlignment(Element.ALIGN_CENTER);
            document.add(clausulasTitulo);
            document.add(new Paragraph("\n"));

            com.itextpdf.text.List clausulas = new com.itextpdf.text.List(false, 15);
            clausulas.add(new ListItem("En caso de que un producto entregado presente daños o defectos de fábrica, el proveedor deberá reemplazarlo o emitir una nota de crédito en un plazo máximo de 3 días hábiles."));
            clausulas.add(new ListItem("Si el proveedor incumple con el reemplazo o la compensación en el tiempo establecido, se aplicará una penalización del 10% sobre el valor del lote afectado."));
            clausulas.add(new ListItem("En caso de reincidencia o entrega reiterada de productos dañados, la empresa MABA CYR podrá suspender temporalmente las compras con dicho proveedor."));
            document.add(clausulas);

            document.add(new Paragraph("\n\n──────────────────────────────────────────────\n"));

            // 🖋️ Firmas
            PdfPTable firmas = new PdfPTable(2);
            firmas.setWidthPercentage(100);

            PdfPCell firma1 = new PdfPCell(new Phrase("\n\n_________________________\nFirma Proveedor"));
            PdfPCell firma2 = new PdfPCell(new Phrase("\n\n_________________________\nRepresentante MABA CYR"));

            firma1.setHorizontalAlignment(Element.ALIGN_CENTER);
            firma2.setHorizontalAlignment(Element.ALIGN_CENTER);
            firma1.setBorder(Rectangle.NO_BORDER);
            firma2.setBorder(Rectangle.NO_BORDER);

            firmas.addCell(firma1);
            firmas.addCell(firma2);

            document.add(firmas);

            // 📞 Pie de página corporativo
            document.add(new Paragraph("\n\n"));
            Paragraph footer = new Paragraph(
                    "MABA CYR AUTOPARTES\n" +
                            "RUC: 10725261051 | Teléfono: 955 878 284\n" +
                            "Dirección: Jr. Los Ruibares 354, Urb. Naranjal, Los Olivos - San Martín de Porres\n" +
                            "Facebook: https://www.facebook.com/mabaautoboutique/",
                    new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.DARK_GRAY)
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            outputStream.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pdfFile;
    }



    private void enviarCorreoProveedor(String correoProveedor, String nombreProveedor,
                                       String nombreProducto, String cantidad, String motivo,
                                       String codigoProducto, Date fechaRegistro) {

        new Thread(() -> {
            try {
                File contratoPDF = generarContratoPDF(nombreProveedor, nombreProducto, cantidad, motivo);
                EmailSender.enviarCorreo(
                        this,
                        correoProveedor,
                        "Solicitud de garantía del producto: " + nombreProducto,
                        generarMensajeCorreo(nombreProducto, codigoProducto, cantidad, motivo, fechaRegistro),
                        contratoPDF.getAbsolutePath()
                );

                // 🔹 Actualizar notificado...
                long fechaMillis = fechaRegistro.getTime();
                long margen = 1000;
                db.collection("productos_dañados")
                        .whereEqualTo("Codigo de Producto", codigoProducto)
                        .get()
                        .addOnSuccessListener(querySnapshot -> {
                            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                Object tsObj = doc.get("fecha_registro");
                                if (tsObj instanceof com.google.firebase.Timestamp) {
                                    Date docFecha = ((com.google.firebase.Timestamp) tsObj).toDate();
                                    if (Math.abs(docFecha.getTime() - fechaMillis) <= margen) {
                                        doc.getReference().update("notificado", true);
                                        break;
                                    }
                                }
                            }
                        });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error enviando correo: " + e.getMessage(), Toast.LENGTH_LONG).show());
                // 🔹 Registrar error en Firestore
                registrarLogError("No se pudo enviar correo al proveedor: " + e.getMessage(), codigoProducto);
            }
        }).start();
    }
    private String generarMensajeCorreo(String nombreProducto, String codigoProducto,
                                        String cantidad, String motivo, Date fechaRegistro) {

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        String fechaRegistroStr = sdf.format(fechaRegistro);

        // Fecha máxima = 48 horas después (puede ser 3 días si quieres)
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fechaRegistro);
        calendar.add(Calendar.HOUR, 48);

        String fechaLimite = sdf.format(calendar.getTime());

        return  "Estimado proveedor,\n\n" +
                "Se ha detectado un inconveniente con un producto suministrado.\n\n" +
                "📌 *DETALLES DEL PRODUCTO:*\n" +
                "• Nombre: " + nombreProducto + "\n" +
                "• Código: " + codigoProducto + "\n" +
                "• Cantidad afectada: " + cantidad + "\n" +
                "• Motivo del reporte: " + motivo + "\n" +
                "• Fecha del reporte: " + fechaRegistroStr + "\n\n" +
                "⏳ *Fecha límite para responder:* " + fechaLimite + "\n\n" +
                "Se adjunta un documento PDF con la solicitud formal de garantía.\n" +
                "Por favor responda a este correo dentro del plazo establecido.\n\n" +
                "Atentamente,\n" +
                "MABA CYR AUTOPARTES";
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
    public void reenviarCorreo(ProductoDanado producto) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("proveedor")
                .whereEqualTo("nombre", producto.getProveedor())
                .get()
                .addOnSuccessListener(proveedorDocs -> {
                    if (!proveedorDocs.isEmpty()) {
                        String correoProveedor = proveedorDocs.getDocuments().get(0).getString("correo");

                        if (correoProveedor != null && !correoProveedor.isEmpty()) {
                            // Reenviar correo con los datos del producto
                            enviarCorreoProveedor(
                                    correoProveedor,
                                    producto.getProveedor(),
                                    producto.getNombre(),
                                    String.valueOf(producto.getCantidad()),
                                    producto.getMotivo(),
                                    producto.getCodigo(),         // 🔹 Código del producto
                                    producto.getFecha_registro().toDate()
                            );

                            Toast.makeText(this,
                                    "📧 Correo reenviado a " + producto.getProveedor(),
                                    Toast.LENGTH_LONG).show();

                            // Opcional: mostrar notificación
                            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "canal_envio")
                                    .setSmallIcon(R.drawable.email_enviado)
                                    .setContentTitle("Correo reenviado correctamente")
                                    .setContentText("Se reenvió el correo al proveedor: " + producto.getProveedor())
                                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                                    .setAutoCancel(true);

                            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                NotificationChannel channel = new NotificationChannel(
                                        "canal_envio",
                                        "Notificaciones de correo",
                                        NotificationManager.IMPORTANCE_HIGH
                                );
                                notificationManager.createNotificationChannel(channel);
                            }

                            notificationManager.notify(2, builder.build());
                        } else {
                            Toast.makeText(this, "⚠️ El proveedor no tiene correo registrado.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "⚠️ Proveedor no encontrado en la base de datos.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(this, "❌ Error al buscar proveedor: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 2001 && resultCode == RESULT_OK && data != null) {
            String codigoQR = data.getStringExtra("codigoQR");

            if (codigoQR != null && !codigoQR.isEmpty()) {
                mostrarDialogoQR(codigoQR);
            } else {
                Toast.makeText(this, "No se detectó código QR válido", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void mostrarDialogoQR(String codigo) {
        codigo = codigo.trim()
                .replace("Código:", "")
                .replace("codigo:", "")
                .replace("Codigo:", "")
                .replace(" ", "")
                .replace("\n", "")
                .replace("\r", "");

        final String codigoFinal = codigo; // 🔹 solución: variable final

        Log.d("QR_DEBUG", "Código limpio: '" + codigoFinal + "'");

        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_agregar_codigo, null);
        EditText etCodigo = view.findViewById(R.id.etCodigo);
        EditText etCantidad = view.findViewById(R.id.etCantidad);
        EditText etMotivo = view.findViewById(R.id.etMotivo);

        etCodigo.setText(codigoFinal);
        etCodigo.setEnabled(false);

        new AlertDialog.Builder(this)
                .setTitle("Agregar por QR")
                .setView(view)
                .setPositiveButton("Agregar", (dialog, which) -> {
                    String cantidad = etCantidad.getText().toString().trim();
                    String motivo = etMotivo.getText().toString().trim();

                    if (!cantidad.isEmpty() && !motivo.isEmpty()) {
                        buscarProductoPorCodigo(codigoFinal, cantidad, motivo);
                    } else {
                        Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }


    // 🔹 Navegación entre pantallas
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
            // Ya estás en esta pantalla, solo cerrar el menú lateral
            drawerLayoutDanados.closeDrawer(GravityCompat.START);
            return true;
        } else if (id == R.id.nav_almaceneros) {
            intent = new Intent(this, lista_almaceneros.class);
        }else if (id == R.id.nav_control_respuestas) {
            // 🔹 Aquí abres la Activity de tu gráfico de control de respuestas
            intent = new Intent(productos_danados.this, GraficoActivity.class);
        }


        // ✅ Si hay destino, pasa el nombre del admin
        if (intent != null) {
            intent.putExtra("nombreAdmin", nombreAdmin);
            startActivity(intent);
        }

        drawerLayoutDanados.closeDrawer(GravityCompat.START);
        return true;
    }


}

