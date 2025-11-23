package com.example.inventario;

import android.content.Context;
import android.widget.TextView;

import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;

import java.util.List;

class NombreProductoMarkerView extends MarkerView {

    private final TextView tvContent;
    private final List<String> nombres;

    public NombreProductoMarkerView(Context context, int layoutResource, List<String> nombres) {
        super(context, layoutResource);
        this.nombres = nombres;
        tvContent = findViewById(R.id.tvContent);
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        int index = (int) e.getX();
        if (index >= 0 && index < nombres.size()) {
            tvContent.setText(nombres.get(index));
        } else {
            tvContent.setText("");
        }
        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2f), -getHeight()); // Centrar arriba de la barra
    }
}