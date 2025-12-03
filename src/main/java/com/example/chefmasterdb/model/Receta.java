package com.example.chefmasterdb.model;

import com.example.chefmasterdb.dao.IngredienteDAO;
import com.example.chefmasterdb.dao.RecetaIngredienteDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Receta {

    private int id;
    private String nombre;
    private String instrucciones;
    private int tiempoMinutos; // ya existía
    private String dificultad;  // nuevo
    private Categoria categoria;
    private int usuarioId;
    private String imageUrl;

    // Para cargar ingredientes asociados
    private List<Ingrediente> ingredientes;

    public Receta() {
    }

    public Receta(int id, String nombre, String instrucciones, int tiempoMinutos, String dificultad, Categoria categoria, int usuarioId) {
        this.id = id;
        this.nombre = nombre;
        this.instrucciones = instrucciones;
        this.tiempoMinutos = tiempoMinutos;
        this.dificultad = dificultad;
        this.categoria = categoria;
        this.usuarioId = usuarioId;
    }

    public Receta(int id, String nombre, String instrucciones, int duracion, String dificultad, Categoria cat) {
    }

    // getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    public int getDuracion() {
        return tiempoMinutos;
    }   // coincide con getDuración

    public void setDuracion(int duracion) {
        this.tiempoMinutos = duracion;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public List<Ingrediente> getIngredientes() {
        try {
            List<Ingrediente> ingredienteReceta = new ArrayList<>();
            List<Ingrediente> ingredienteList = IngredienteDAO.listarTodos();

            ingredientes = ingredienteList;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return ingredientes;
    }

    public void setIngredientes(List<Ingrediente> ingredientes) {

        for (Ingrediente ingrediente : ingredientes) {
            try {
                RecetaIngredienteDAO.agregarIngredienteAReceta(id, ingrediente.getId());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        this.ingredientes = ingredientes;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getTiempoMinutos() {
        return tiempoMinutos;
    }

    public void setTiempoMinutos(int tiempoMinutos) {
        this.tiempoMinutos = tiempoMinutos;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    //    @Override
//    public String toString() {
//        return nombre;
//    }
}
