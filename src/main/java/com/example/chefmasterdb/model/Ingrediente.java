package com.example.chefmasterdb.model;

public class Ingrediente {

    private int id;
    private String nombre;
    private boolean esAlergeno;    // por ejemplo: gluten, lactosa...

    public Ingrediente() {}

    public Ingrediente(int id, String nombre, boolean esAlergeno) {
        this.id = id;
        this.nombre = nombre;
        this.esAlergeno = esAlergeno;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isEsAlergeno() { return esAlergeno; }
    public void setEsAlergeno(boolean esAlergeno) { this.esAlergeno = esAlergeno; }

    @Override
    public String toString() {
        return nombre;
    }
}
