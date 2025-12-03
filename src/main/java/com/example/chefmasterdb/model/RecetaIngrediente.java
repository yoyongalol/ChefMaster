package com.example.chefmasterdb.model;

import com.example.chefmasterdb.dao.IngredienteDAO;
import com.example.chefmasterdb.dao.RecetaIngredienteDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RecetaIngrediente {

    private int recetaId;
    private int ingredienteId;
    private double cantidad; // opcional: gramos, unidades...

    public RecetaIngrediente() {}

    public RecetaIngrediente(int recetaId, int ingredienteId, double cantidad) {
        this.recetaId = recetaId;
        this.ingredienteId = ingredienteId;
        this.cantidad = cantidad;
    }

    public int getRecetaId() { return recetaId; }
    public void setRecetaId(int recetaId) { this.recetaId = recetaId; }

    public int getIngredienteId() { return ingredienteId; }
    public void setIngredienteId(int ingredienteId) { this.ingredienteId = ingredienteId; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }


    public List<Ingrediente> getIngredientes() {
        List<Ingrediente> ingredienteReceta = new ArrayList<>();
        try {
            List<Ingrediente> ingredienteList = RecetaIngredienteDAO.cargarIngredientesReceta(recetaId);
            ingredienteReceta = ingredienteList;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return ingredienteReceta;
    }

}
