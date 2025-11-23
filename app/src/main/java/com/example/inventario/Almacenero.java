package com.example.inventario;

public class Almacenero {

    private String apellido;
    private String contraseña;
    private String correo;
    private String nombre;
    private String nombre_completo;
    private String numero;
    private String usuario; // este es el DNI

    // 🔹 Constructor vacío (Firebase lo necesita para hacer la conversión)
    public Almacenero() {
    }

    // 🔹 Constructor con parámetros
    public Almacenero(String nombre_completo, String numero, String correo, String usuario) {
        this.nombre_completo = nombre_completo;
        this.numero = numero;
        this.correo = correo;
        this.usuario = usuario;
    }

    // 🔹 Getters y setters
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getContraseña() { return contraseña; }
    public void setContraseña(String contraseña) { this.contraseña = contraseña; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNombre_completo() { return nombre_completo; }
    public void setNombre_completo(String nombre_completo) { this.nombre_completo = nombre_completo; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}