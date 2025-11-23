package com.example.inventario;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class productoQRadapter extends RecyclerView.Adapter<productoQRadapter.ViewHolder> {
    private Context context;
    private List<producto_qr> productos;

    public productoQRadapter(Context context, List<producto_qr> productos) {
        this.context = context;
        this.productos = productos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_qr, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        producto_qr producto = productos.get(position);
        holder.tvNombre.setText(producto.getNombre());

        // Si ya hay URL, cargar desde Storage
        if (producto.getQrUrl() != null && !producto.getQrUrl().isEmpty()) {
            Glide.with(context)
                    .load(producto.getQrUrl())
                    .placeholder(R.drawable.qr_placeholder)
                    .into(holder.ivQR);
        } else {
            // Generar QR en Bitmap y mostrar
            try {
                Bitmap qrBitmap = generarQR(producto.getCodigo());
                holder.ivQR.setImageBitmap(qrBitmap);
                holder.ivQR.setBackgroundColor(Color.TRANSPARENT);

                // Subir a Firebase y guardar URL
                guardarQRenFirebase(producto, qrBitmap);

            } catch (WriterException e) {
                e.printStackTrace();
                holder.ivQR.setImageBitmap(null);
                holder.ivQR.setBackgroundColor(Color.LTGRAY);
            }
        }
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        ImageView ivQR;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            ivQR = itemView.findViewById(R.id.ivQR);
        }
    }

    private Bitmap generarQR(String texto) throws WriterException {
        MultiFormatWriter writer = new MultiFormatWriter();
        BitMatrix bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, 400, 400);
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bmp;
    }

    private void guardarQRenFirebase(producto_qr producto, Bitmap qrBitmap) {
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference()
                .child("qr_productos/" + producto.getCodigo() + ".png");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
        byte[] data = baos.toByteArray();

        storageRef.putBytes(data)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> {
                            String qrUrl = uri.toString();
                            producto.setQrUrl(qrUrl);

                            // Guardar el campo "qr" usando la referencia del documento
                            Map<String, Object> updates = new HashMap<>();
                            updates.put("qr", qrUrl);
                            producto.getDocRef().set(updates, SetOptions.merge())
                                    .addOnSuccessListener(aVoid -> Log.d("QR", "QR guardado en Firestore: " + qrUrl))
                                    .addOnFailureListener(e -> Log.e("QR", "Error guardando QR en Firestore", e));
                        })
                )
                .addOnFailureListener(e -> Log.e("QR", "Error subiendo QR a Storage", e));
    }
}
