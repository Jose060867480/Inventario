package com.example.inventario;

public class Producto {
    private String codigo;
    private String categoria;
    private String nombre;
    private String precio;
    private String cantidad;
    private String proveedor;// 👈 nuevo campo

    public Producto() {
        // Constructor vacío requerido por Firestore
    }

    public Producto(String codigo, String categoria, String nombre, String precio, String cantidad, String proveedor) {
        this.codigo = codigo;
        this.categoria = categoria;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.proveedor = proveedor;
    }

    // Getters
    public String getCodigo() { return codigo; }
    public String getCategoria() { return categoria; }
    public String getNombre() { return nombre; }
    public String getPrecio() { return precio; }
    public String getCantidad() { return cantidad; }
    public String getProveedor() {
        return proveedor;
    }

    // Setters (por si luego quieres actualizar)
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecio(String precio) { this.precio = precio; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
}
