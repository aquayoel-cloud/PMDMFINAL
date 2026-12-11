package com.example.listapokemon;

public class Pokemon {
    private int id;
    private String nombre;
    private String tipo;
    private String imagen;

    public Pokemon(int id, String nombre, String tipo, String imagen) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.imagen = imagen;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public String getImagen() {
        return imagen;
    }
}