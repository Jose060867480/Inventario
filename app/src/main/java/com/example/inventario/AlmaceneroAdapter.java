package com.example.inventario;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AlmaceneroAdapter extends RecyclerView.Adapter<AlmaceneroAdapter.ViewHolder> {

    private Context context;
    private List<Almacenero> almaceneroList;
    private List<Almacenero> listaOriginal;   // Lista completa
    private List<Almacenero> listaFiltrada;

    public AlmaceneroAdapter(Context context, List<Almacenero> almaceneroList) {
        this.context = context;
        this.almaceneroList = almaceneroList;
        this.listaOriginal = new ArrayList<>(almaceneroList);
        this.listaFiltrada = almaceneroList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_almacenero, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Almacenero almacenero = listaFiltrada.get(position);

        holder.tvNombreAlmacenero.setText(almacenero.getNombre_completo());
        holder.tvNumeroAlmacenero.setText("📞 Número: " + (almacenero.getNumero().isEmpty() ? "-" : almacenero.getNumero()));
        holder.tvCorreoAlmacenero.setText("✉️ Correo: " + (almacenero.getCorreo().isEmpty() ? "-" : almacenero.getCorreo()));
        holder.tvDniAlmacenero.setText("🆔 DNI: " + (almacenero.getUsuario().isEmpty() ? "-" : almacenero.getUsuario()));

        // 👉 Acción del botón de contacto
        holder.btnContactarAlmacen.setOnClickListener(v -> {
            String numero = almacenero.getNumero();
            String correo = almacenero.getCorreo();

            String mensaje = "Hola " + almacenero.getNombre_completo() +
                    ", me comunico con usted desde el sistema de inventario.";

            new AlertDialog.Builder(context)
                    .setTitle("Contactar " + almacenero.getNombre_completo())
                    .setMessage("¿Cómo deseas comunicarte?")
                    .setPositiveButton("WhatsApp", (dialog, which) -> {
                        try {
                            if (numero != null && !numero.isEmpty()) {
                                String url = "https://wa.me/" + numero + "?text=" + Uri.encode(mensaje);
                                Intent intent = new Intent(Intent.ACTION_VIEW);
                                intent.setData(Uri.parse(url));
                                intent.setPackage("com.whatsapp");
                                context.startActivity(intent);
                            } else {
                                Toast.makeText(context, "Número no disponible", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Correo", (dialog, which) -> {
                        try {
                            if (correo != null && !correo.isEmpty()) {
                                Intent intent = new Intent(Intent.ACTION_SENDTO);
                                intent.setData(Uri.parse("mailto:" + correo));
                                intent.putExtra(Intent.EXTRA_SUBJECT, "Contacto desde el sistema");
                                intent.putExtra(Intent.EXTRA_TEXT, mensaje);
                                context.startActivity(Intent.createChooser(intent, "Enviar correo con..."));
                            } else {
                                Toast.makeText(context, "Correo no disponible", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(context, "No se pudo abrir el correo", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Cancelar", null)
                    .show();
        });
    }
    public void actualizarLista(List<Almacenero> nuevaLista) {
        listaOriginal.clear();
        listaOriginal.addAll(nuevaLista);

        listaFiltrada.clear();
        listaFiltrada.addAll(nuevaLista);

        notifyDataSetChanged();
    }


    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }
    // Método para filtrar
    public void filter(String texto) {
        texto = texto.toLowerCase().trim();
        listaFiltrada = new ArrayList<>();

        if (texto.isEmpty()) {
            listaFiltrada.addAll(listaOriginal);
        } else {
            for (Almacenero a : listaOriginal) {
                if (a.getNombre_completo().toLowerCase().contains(texto) ||
                        a.getNumero().toLowerCase().contains(texto) ||
                        a.getUsuario().toLowerCase().contains(texto)) {
                    listaFiltrada.add(a);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreAlmacenero, tvNumeroAlmacenero, tvCorreoAlmacenero, tvDniAlmacenero;
        ImageButton btnContactarAlmacen; // 👈 agregado

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreAlmacenero = itemView.findViewById(R.id.tvNombreAlmacenero);
            tvNumeroAlmacenero = itemView.findViewById(R.id.tvNumeroAlmacenero);
            tvCorreoAlmacenero = itemView.findViewById(R.id.tvCorreoAlmacenero);
            tvDniAlmacenero = itemView.findViewById(R.id.tvDniAlmacenero);
            btnContactarAlmacen = itemView.findViewById(R.id.btnContactarAlmacen); // 👈 enlace con el botón en XML
        }
    }
}