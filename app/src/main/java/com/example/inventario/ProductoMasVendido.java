package com.example.inventario;


public class ProductoMasVendido {

    private String codigoProducto;
    private String año;
    private String mes;
    private String cantidad_vendida;
    private String nombre;
    private String proveedor;

    // 🔹 Constructor vacío (Firestore lo necesita)
    public ProductoMasVendido() {

    }

    // 🔹 Constructor completo
    public ProductoMasVendido(String codigoProducto, String año, String mes, String cantidad_vendida, String nombre, String proveedor) {
        this.codigoProducto = codigoProducto;
        this.año = año;
        this.mes = mes;
        this.cantidad_vendida = cantidad_vendida;
        this.nombre = nombre;
        this.proveedor = proveedor;
    }

    // 🔹 Getters y Setters
    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getAño() {
        return año;
    }

    public void setAño(String año) {
        this.año = año;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public String getCantidad_vendida() {
        return cantidad_vendida;
    }

    public void setCantidad_vendida(String cantidad_vendida) {
        this.cantidad_vendida = cantidad_vendida;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }
}
