package com.example.inventario;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;
import android.app.Activity;


import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class EmailSender {

    private static final String TAG = "EmailSender";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void enviarCorreo(Context context, String destinatario, String asunto, String cuerpo, String rutaAdjunto) {

        final String remitente = "zutajose038@gmail.com"; // tu correo Gmail
        final String clave = "oqotizthtyyvdpdm";          // tu contraseña de aplicación de Gmail
        final String nombreRemitente = "Inventario MABA CYR";

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); // servidor oficial de Gmail
        props.put("mail.smtp.port", "587");            // puerto TLS
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // activa STARTTLS

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(remitente, clave);
            }
        });

        executor.execute(() -> {
            try {
                Log.d(TAG, "Preparando correo a enviar a " + destinatario);

                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(remitente, nombreRemitente));
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(destinatario));
                message.setSubject(asunto);

                MimeBodyPart cuerpoParte = new MimeBodyPart();
                cuerpoParte.setText(cuerpo, "utf-8");

                MimeMultipart multipart = new MimeMultipart();
                multipart.addBodyPart(cuerpoParte);

                if (rutaAdjunto != null) {
                    File file = new File(rutaAdjunto);
                    if (file.exists()) {
                        Log.d(TAG, "Adjuntando archivo: " + rutaAdjunto);
                        MimeBodyPart adjunto = new MimeBodyPart();
                        adjunto.attachFile(file);
                        multipart.addBodyPart(adjunto);
                    } else {
                        Log.w(TAG, "Archivo adjunto no encontrado: " + rutaAdjunto);
                    }
                }

                message.setContent(multipart);

                Log.d(TAG, "Enviando correo...");
                Transport.send(message);
                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "canal_envio")
                        .setSmallIcon(R.drawable.email_enviado)
                        .setContentTitle("Correo enviado exitosamente")
                        .setContentText("El mensaje fue enviado al proveedor: " + destinatario)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    NotificationChannel channel = new NotificationChannel(
                            "canal_envio", "Notificaciones de correo", NotificationManager.IMPORTANCE_HIGH);
                    NotificationManager manager = context.getSystemService(NotificationManager.class);
                    manager.createNotificationChannel(channel);
                }

                notificationManager.notify(1, builder.build());
                Log.d(TAG, "Correo enviado correctamente a " + destinatario);

                if (context instanceof Activity) {

                    ((Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Correo enviado correctamente a " + destinatario, Toast.LENGTH_LONG).show()
                    );
                }

            } catch (MessagingException e) {
                Log.e(TAG, "Error de mensajería: " + e.getMessage(), e);
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Error de mensajería: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            } catch (Exception e) {
                Log.e(TAG, "Error inesperado: " + e.getMessage(), e);
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Error al enviar correo: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }
        });
    }
}
