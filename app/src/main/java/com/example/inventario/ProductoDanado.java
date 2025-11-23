package com.example.inventario;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.Timestamp;


public class ProductoDanado {

    private String codigo;
    private String nombre;
    private String categoria;
    private String precio;
    private String cantidad;
    private String proveedor;
    private String descripcion;
    private String motivo;
    private String estado;
    private Timestamp fecha_registro;
    private Boolean respondido;
    private Boolean notificado;

    public ProductoDanado() { }

    @PropertyName("fecha_registro")
    public Timestamp getFecha_registro() { return fecha_registro; }

    @PropertyName("fecha_registro")
    public void setFecha_registro(Timestamp fecha_registro) { this.fecha_registro = fecha_registro; }

    public ProductoDanado(String codigo, String nombre, String categoria, String precio,
                          String cantidad, String proveedor, String descripcion,
                          String motivo, String estado, Timestamp fecha_registro,
                          Boolean respondido, Boolean notificado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.cantidad = cantidad;
        this.proveedor = proveedor;
        this.descripcion = descripcion;
        this.motivo = motivo;
        this.estado = estado;
        this.fecha_registro = fecha_registro;
        this.respondido = respondido;
        this.notificado = notificado;
    }

    @PropertyName("Codigo de Producto")
    public String getCodigo() { return codigo; }

    @PropertyName("Codigo de Producto")
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getPrecio() { return precio; }
    public void setPrecio(String precio) { this.precio = precio; }

    public String getCantidad() { return cantidad; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Boolean getRespondido() { return respondido != null ? respondido : false; }
    public void setRespondido(Boolean respondido) { this.respondido = respondido; }

    public Boolean getNotificado() { return notificado != null ? notificado : false; }
    public void setNotificado(Boolean notificado) { this.notificado = notificado; }

}


