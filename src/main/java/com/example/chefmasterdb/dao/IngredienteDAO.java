package com.example.chefmasterdb.dao;

import com.example.chefmasterdb.database.ConnectionBD;
import com.example.chefmasterdb.model.Ingrediente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredienteDAO {

    private static final String TABLE = "ingrediente";

    public static void insertar(Ingrediente ing) throws SQLException {
        String sql = "INSERT INTO ingrediente (nombre, es_alergeno) VALUES (?, ?)";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ing.getNombre());
            stmt.setBoolean(2, ing.isEsAlergeno());
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) ing.setId(rs.getInt(1));
        }
    }


    public static Ingrediente buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM ingredientes WHERE id = ?";
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Ingrediente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBoolean("es_alergeno")
                );
            }
        }
        return null;
    }

    public static List<Ingrediente> listarTodos() throws SQLException {
        String sql = "SELECT * FROM ingrediente";
        List<Ingrediente> lista = new ArrayList<>();

        try (Connection conn = ConnectionBD.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                lista.add(new Ingrediente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBoolean("es_alergeno")
                ));
            }
        }
        return lista;
    }

    public boolean existeIngrediente(String nombre) throws SQLException {
        String sql = "SELECT id FROM ingredientes WHERE nombre = ?";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // si hay fila, existe
            }
        }
    }
}
