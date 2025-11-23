package com.example.inventario;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BackupAdapter extends RecyclerView.Adapter<BackupAdapter.ViewHolder> {

    private List<Map<String, Object>> lista;
    private List<Map<String, Object>> seleccionados = new ArrayList<>();

    public BackupAdapter(List<Map<String, Object>> lista) {
        this.lista = lista;
    }

    public List<Map<String, Object>> getSeleccionados() {
        return seleccionados;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usamos nuestro layout item_backup.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_backup, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> producto = lista.get(position);

        String nombre = (String) producto.get("nombre");
        String codigo = (String) producto.get("Codigo de Producto");

        holder.tvNombreBackup.setText(nombre);
        holder.tvCodigoBackup.setText("Código: " + codigo);

        // Evitar que se reutilice el listener
        holder.checkBackup.setOnCheckedChangeListener(null);
        holder.checkBackup.setChecked(seleccionados.contains(producto));

        holder.checkBackup.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!seleccionados.contains(producto)) {
                    seleccionados.add(producto);
                }
            } else {
                seleccionados.remove(producto);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBackup;
        TextView tvNombreBackup, tvCodigoBackup;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBackup = itemView.findViewById(R.id.checkBackup);
            tvNombreBackup = itemView.findViewById(R.id.tvNombreBackup);
            tvCodigoBackup = itemView.findViewById(R.id.tvCodigoBackup);
        }
    }
}
