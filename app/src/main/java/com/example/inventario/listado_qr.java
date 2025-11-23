package com.example.inventario;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
public class listado_qr extends AppCompatActivity {
    private RecyclerView rvListadoQR;
    private productoQRadapter adapter;
    private List<producto_qr> listaProductos = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_qr);

        rvListadoQR = findViewById(R.id.rvListadoQR);
        rvListadoQR.setLayoutManager(new LinearLayoutManager(this));

        adapter = new productoQRadapter(this, listaProductos);
        rvListadoQR.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        cargarProductos();
    }

    private void cargarProductos() {
        listaProductos.clear();

        db.collection("productos")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            String nombre = doc.getString("nombre");
                            String codigo = doc.getString("Codigo de Producto");
                            String qrUrl = doc.getString("qr"); // puede ser null

                            if (nombre != null && codigo != null) {
                                producto_qr producto = new producto_qr(nombre, codigo, qrUrl, doc.getReference());
                                listaProductos.add(producto);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}