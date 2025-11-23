package com.example.inventario;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BackupProductosActivity extends AppCompatActivity {

    private RecyclerView rvBackup;
    private Button btnRestaurarTodos;
    private FirebaseFirestore db;
    private List<Map<String, Object>> listaBackup = new ArrayList<>();
    private BackupAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup_productos);

        rvBackup = findViewById(R.id.rvBackup);
        btnRestaurarTodos = findViewById(R.id.btnRestaurarTodos);
        db = FirebaseFirestore.getInstance();

        rvBackup.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BackupAdapter(listaBackup);
        rvBackup.setAdapter(adapter);

        cargarBackup();

        btnRestaurarTodos.setOnClickListener(v -> {
            restaurarProductosSeleccionados();
        });
    }

    private void cargarBackup() {
        db.collection("backup_productos")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    listaBackup.clear();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Map<String, Object> producto = doc.getData();
                        producto.put("documentId", doc.getId());
                        listaBackup.add(producto);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar backup", Toast.LENGTH_SHORT).show());
    }

    private void restaurarProductosSeleccionados() {
        List<Map<String, Object>> seleccionados = adapter.getSeleccionados();
        for (Map<String, Object> producto : seleccionados) {
            String codigo = (String) producto.get("Codigo de Producto");

            db.collection("productos")
                    .document(codigo) // ID = código del producto
                    .set(producto)
                    .addOnSuccessListener(a -> Toast.makeText(this, "Producto restaurado: " + codigo, Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Error al restaurar: " + codigo, Toast.LENGTH_SHORT).show());
        }
    }
}
