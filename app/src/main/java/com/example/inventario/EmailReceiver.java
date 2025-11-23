package com.example.inventario;


import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Properties;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
public class EmailReceiver {

    private static final String TAG = "EmailReceiver";

    // 🔹 Llama este método desde tu Activity principal o en un Worker
    public static void revisarRespuestas(Context context) {
        new Thread(() -> {
            try {
                final String usuario = "zutajose038@gmail.com"; // tu correo Gmail
                final String clave = "oqotizthtyyvdpdm";        // contraseña de aplicación

                Log.d(TAG, "Conectando a IMAP de Gmail...");

                // Configuración IMAP segura
                Properties props = new Properties();
                props.put("mail.store.protocol", "imaps");
                props.put("mail.imaps.host", "imap.gmail.com");
                props.put("mail.imaps.port", "993");
                props.put("mail.imaps.ssl.enable", "true");

                Session session = Session.getInstance(props, null);
                Store store = session.getStore("imaps");
                store.connect("imap.gmail.com", usuario, clave);

                Folder inbox = store.getFolder("INBOX");
                inbox.open(Folder.READ_ONLY);

                Log.d(TAG, "Conectado al buzón. Leyendo mensajes recientes...");

                Message[] mensajes = inbox.getMessages(Math.max(1, inbox.getMessageCount() - 10), inbox.getMessageCount());

                for (Message m : mensajes) {
                    Address[] froms = m.getFrom();
                    String remitente = (froms != null && froms.length > 0) ? ((InternetAddress) froms[0]).getAddress() : "desconocido";
                    String asunto = m.getSubject();

                    if (asunto != null && asunto.contains("Solicitud de garantía del producto")) {
                        String codigoProducto = asunto.replace("Re:", "")
                                .replace("Solicitud de garantía del producto:", "")
                                .trim();

                        Log.d(TAG, "📩 Respuesta detectada de: " + remitente + " | Código de producto: " + codigoProducto);

                        actualizarProductoRespondido(context, codigoProducto);
                    }
                }

                inbox.close(false);
                store.close();

            } catch (Exception e) {
                Log.e(TAG, "Error revisando correos: " + e.getMessage(), e);
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Error revisando correo: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }
        }).start();
    }

    // 🔹 Actualiza Firestore cuando el correo es detectado como respondido
    private static void actualizarProductoRespondido(Context context, String nombreProducto) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String nombreNormalized = nombreProducto.trim().toLowerCase();

        db.collection("productos_dañados")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d(TAG, "Buscando nombre: '" + nombreProducto + "'");

                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        String docNombre = document.getString("nombre");
                        if (docNombre != null && docNombre.trim().toLowerCase().equals(nombreNormalized)) {

                            Boolean respondido = document.getBoolean("respondido");
                            if (respondido != null && respondido) {
                                continue; // ya fue respondido
                            }

                            Map<String, Object> update = new HashMap<>();
                            update.put("estado", "Respondido");
                            update.put("respondido", true);
                            update.put("notificado", true);
                            update.put("fecha_respuesta", new Date());

                            // Actualizamos **usando merge**, sin depender del id del documento
                            db.collection("productos_dañados")
                                    .whereEqualTo("nombre", docNombre)
                                    .get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        for (DocumentSnapshot docToUpdate : querySnapshot.getDocuments()) {
                                            docToUpdate.getReference().update(update)
                                                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Producto actualizado correctamente"))
                                                    .addOnFailureListener(e -> Log.e(TAG, "Error actualizando producto", e));
                                        }
                                    });
                        }
                    }
                });
    }







}
