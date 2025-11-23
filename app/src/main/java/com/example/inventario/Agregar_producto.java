package com.example.inventario;



import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.ListItem;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Agregar_producto extends AppCompatActivity {

    private static final String TAG = "AgregarProducto";

    private EditText etCodigo, etNombre, etDescripcion, etCategoria, etCantidad, etPrecio, etProveedor;
    private Button btnAgregarProducto, btnScan;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_producto);

        etCodigo = findViewById(R.id.etCodigo);
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etCategoria = findViewById(R.id.etCategoria);
        etCantidad = findViewById(R.id.etCantidad);
        etPrecio = findViewById(R.id.etPrecio);
        etProveedor = findViewById(R.id.etProveedor);
        btnAgregarProducto = findViewById(R.id.btnAgregarProducto);
        btnScan = findViewById(R.id.btnScan);

        db = FirebaseFirestore.getInstance();

        etCodigo.setText(generarCodigoAleatorio());

        // Escaneo QR
        btnScan.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Escanea el código dentro del recuadro");
            options.setBeepEnabled(true);
            options.setOrientationLocked(false);
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            options.setCaptureActivity(CustomScannerActivity.class);
            qrLauncher.launch(options);
        });

        btnAgregarProducto.setOnClickListener(v -> agregarProducto());
    }

    private String generarCodigoAleatorio() {
        int numeroAleatorio = (int) (Math.random() * 90000) + 10000;
        return "1" + numeroAleatorio;
    }

    // 🔹 Escáner QR
    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    String codigoEscaneado = result.getContents().trim()
                            .replace("\n", "")
                            .replace("\r", "")
                            .replace("&#10;", "");

                    etCodigo.setText(codigoEscaneado);

                    db.collection("productos")
                            .whereEqualTo("Codigo de Producto", codigoEscaneado)
                            .get()
                            .addOnSuccessListener(querySnapshot -> {
                                if (!querySnapshot.isEmpty()) {
                                    // ✅ Si el producto ya existe, solo aumenta la cantidad
                                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                                    int cantidadActual = 0;
                                    Object cantidadObj = doc.get("cantidad");

                                    if (cantidadObj instanceof String) {
                                        try { cantidadActual = Integer.parseInt((String) cantidadObj); } catch(Exception ignored) {}
                                    } else if (cantidadObj instanceof Long) {
                                        cantidadActual = ((Long) cantidadObj).intValue();
                                    }

                                    int nuevaCantidad = cantidadActual + 1;
                                    db.collection("productos")
                                            .document(doc.getId())
                                            .update("cantidad", String.valueOf(nuevaCantidad))
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(this, "Cantidad actualizada a " + nuevaCantidad, Toast.LENGTH_SHORT).show();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(this, "Error al actualizar cantidad", Toast.LENGTH_SHORT).show();
                                                registrarLogError("Error al actualizar cantidad del producto: " + codigoEscaneado, codigoEscaneado);
                                            });

                                } else {
                                    // ✅ Si el producto no existe, solo pone el código y te deja llenar los demás campos
                                    Toast.makeText(this, "Código nuevo detectado. Completa los demás campos.", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al buscar producto", Toast.LENGTH_SHORT).show();
                            });
                }
            });


    // 🔹 Agregar producto manualmente
    private void agregarProducto() {
        String codigo = etCodigo.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String categoria = etCategoria.getText().toString().trim();
        String cantidad = etCantidad.getText().toString().trim();
        String precio = etPrecio.getText().toString().trim();
        String proveedor = etProveedor.getText().toString().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || descripcion.isEmpty() || categoria.isEmpty()
                || cantidad.isEmpty() || precio.isEmpty() || proveedor.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> datos = new HashMap<>();
        datos.put("Codigo de Producto", codigo);
        datos.put("nombre", nombre);
        datos.put("descripcion", descripcion);
        datos.put("categoria", categoria);
        datos.put("cantidad", cantidad);
        datos.put("precio", precio);
        datos.put("proveedor", proveedor);
        datos.put("fecha_registro", FieldValue.serverTimestamp());

        db.collection("productos")
                .add(datos)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this, "Producto agregado correctamente", Toast.LENGTH_SHORT).show();

                    // 📌 COPIA AUTOMÁTICA DEL PRODUCTO AL BACKUP
                    db.collection("backup_productos")
                            .document(codigo)  // ID = código del producto
                            .set(datos)
                            .addOnSuccessListener(a -> Log.d("BACKUP", "Backup creado correctamente"))
                            .addOnFailureListener(e -> Log.e("BACKUP", "Error en backup", e));

                    // 🔹 Enviar correo al proveedor
                    buscarYEnviarCorreo(proveedor, nombre, cantidad, "Nuevo producto agregado al inventario");

                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al agregar producto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error Firestore: ", e);
                    registrarLogError("Error al agregar producto: " + e.getMessage(), codigo);
                });

    }

    // 🔹 Buscar correo del proveedor y enviar
    private void buscarYEnviarCorreo(String proveedor, String nombreProducto, String cantidad, String motivo) {
        db.collection("proveedor")
                .whereEqualTo("nombre", proveedor)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        String correoProveedor = querySnapshot.getDocuments().get(0).getString("correo");
                        if (correoProveedor != null && !correoProveedor.isEmpty()) {
                            enviarCorreoProveedor(correoProveedor, proveedor, nombreProducto, cantidad, motivo);
                        }
                    }
                });
    }

    // 🔹 Generar PDF + enviar correo
    // 🔹 Generar PDF + enviar correo
    private void enviarCorreoProveedor(String correoProveedor, String nombreProveedor, String nombreProducto, String cantidad, String motivo) {
        // 📅 Fecha actual
        SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String fechaActual = formatoFecha.format(new Date());

        // 📧 Asunto y cuerpo del correo
        String asunto = "Registro de nuevo producto: " + nombreProducto;
        String mensaje = "Estimado proveedor " + nombreProveedor + ",\n\n" +
                "Se ha registrado correctamente la compra del siguiente producto para el inventario de MABA CYR AUTOPARTES.\n\n" +
                "📦 *Detalles del producto:*\n" +
                "• Producto: " + nombreProducto + "\n" +
                "• Cantidad agregada: " + cantidad + "\n" +
                "• Fecha de registro: " + fechaActual + "\n\n" +
                "Le agradecemos por su atención y cumplimiento con los estándares de calidad acordados.\n\n" +
                "Atentamente,\n" +
                "MABA CYR AUTOPARTES\n" +
                "RUC: 10725261051 | Tel: 955 878 284\n" +
                "Dirección: Jr. Los Ruibares 354, Urb. Naranjal, Los Olivos - S.M.P.\n" +
                "Facebook: https://www.facebook.com/mabaautoboutique/";

        // 📎 Generar y adjuntar PDF
        File contratoPDF = generarContratoPDF(nombreProveedor, nombreProducto, cantidad, motivo);
        Uri pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", contratoPDF);

        // 📨 Intent para correo
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("message/rfc822");
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{correoProveedor});
        intent.putExtra(Intent.EXTRA_SUBJECT, asunto);
        intent.putExtra(Intent.EXTRA_TEXT, mensaje);
        intent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // 🔹 Intent específico para Outlook
        Intent outlookIntent = new Intent(Intent.ACTION_SEND);
        outlookIntent.setType("message/rfc822");
        outlookIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{correoProveedor});
        outlookIntent.putExtra(Intent.EXTRA_SUBJECT, asunto);
        outlookIntent.putExtra(Intent.EXTRA_TEXT, mensaje);
        outlookIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        outlookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        outlookIntent.setPackage("com.microsoft.office.outlook");

        try {
            startActivity(outlookIntent);
        } catch (Exception e) {
            startActivity(Intent.createChooser(intent, "Enviar correo con:"));
            registrarLogError("Error al enviar correo al proveedor: " + e.getMessage(), nombreProducto);
        }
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
    // 🔹 Crear PDF
    private File generarContratoPDF(String nombreProveedor, String nombreProducto, String cantidad, String motivo) {
        File pdfFile = new File(getExternalFilesDir(null), "DocumentoCompra_" + nombreProducto + ".pdf");

        try {
            OutputStream outputStream = new FileOutputStream(pdfFile);
            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, outputStream);
            document.open();

            // 📌 Logo de la empresa
            try {
                Drawable d = getDrawable(R.drawable.logo_usuario);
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

            tabla.addCell(new PdfPCell(new Phrase("Cantidad agregada:", negrita)));
            tabla.addCell(new PdfPCell(new Phrase(cantidad, normal)));

            document.add(tabla);

            // 📜 Cláusulas del contrato de compra
            Paragraph clausulasTitulo = new Paragraph("Cláusulas sobre la compra de productos",
                    new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.DARK_GRAY));
            clausulasTitulo.setAlignment(Element.ALIGN_CENTER);
            document.add(clausulasTitulo);
            document.add(new Paragraph("\n"));

            com.itextpdf.text.List clausulas = new com.itextpdf.text.List(false, 15);
            clausulas.add(new ListItem("El proveedor se compromete a entregar los productos solicitados en buen estado y con las especificaciones acordadas."));
            clausulas.add(new ListItem("MABA CYR AUTOPARTES verificará el estado y la calidad de los productos al momento de la recepción."));
            clausulas.add(new ListItem("Cualquier irregularidad en la entrega deberá ser comunicada por MABA CYR dentro de las 24 horas siguientes."));
            clausulas.add(new ListItem("Los pagos se realizarán según los términos y condiciones previamente establecidos con el proveedor."));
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
}
