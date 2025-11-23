package com.example.inventario;

import com.google.firebase.firestore.DocumentReference;

public class producto_qr {
    private String nombre;
    private String codigo; // Código de producto
    private String qrUrl;
    private DocumentReference docRef;

    // Constructor vacío requerido por Firebase
    public producto_qr() {}

    // Constructor con todos los parámetros
    public producto_qr(String nombre, String codigo, String qrUrl, DocumentReference docRef) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.qrUrl = qrUrl;
        this.docRef = docRef;
    }

    // Getters y setters
    public String getNombre() { return nombre; }
    public String getCodigo() { return codigo; }
    public String getQrUrl() { return qrUrl; }
    public void setQrUrl(String qrUrl) { this.qrUrl = qrUrl; }
    public DocumentReference getDocRef() { return docRef; }
}