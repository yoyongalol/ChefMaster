package com.example.chefmasterdb.dao;

import com.example.chefmasterdb.database.ConnectionBD;
import com.example.chefmasterdb.model.Ingrediente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetaIngredienteDAO {

    private static final String TABLE = "receta_ingrediente";

    public static void agregarIngredienteAReceta(int idReceta, int idIngrediente ) throws SQLException {
        String sql = "INSERT INTO " + TABLE + " (receta_id, ingrediente_id ) VALUES (?, ? )";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idReceta);
            stmt.setInt(2, idIngrediente);

            stmt.executeUpdate();
        }catch (SQLException e) {
            e.getMessage();
        }
    }

    public void eliminarIngredienteDeReceta(int idReceta, int idIngrediente) throws SQLException {
        String sql = "DELETE FROM " + TABLE + " WHERE receta_id = ? AND ingrediente_id = ?";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idReceta);
            stmt.setInt(2, idIngrediente);

            stmt.executeUpdate();
        }
    }

    public static List<Ingrediente> cargarIngredientesReceta(int idReceta) throws SQLException {
        List<Ingrediente> ingredientes = new ArrayList<>();

        String sql = """
        SELECT i.id, i.nombre, i.es_alergeno
        FROM receta_ingrediente ri
        JOIN ingrediente i ON ri.ingrediente_id = i.id
        WHERE ri.receta_id = ?
    """;

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idReceta);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Ingrediente ingrediente = new Ingrediente();
                ingrediente.setId(rs.getInt("id"));
                ingrediente.setNombre(rs.getString("nombre"));
                ingrediente.setEsAlergeno(rs.getBoolean("es_alergeno"));

                ingredientes.add(ingrediente);
            }
        }

        return ingredientes;
    }
}
