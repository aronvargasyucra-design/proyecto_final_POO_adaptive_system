package com.tuuniversidad.domain;

public class Documento {
    private String nombre;
    private String contenido;
    private long tamanoKB;

    public Documento(String nombre, String contenido) {
        this.nombre = nombre;
        this.contenido = contenido;
        this.tamanoKB = contenido.length() / 1024; // Cálculo aproximado
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getContenido() { return contenido; }
    public long getTamanoKB() { return tamanoKB; }
}