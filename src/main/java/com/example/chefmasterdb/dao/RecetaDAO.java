package com.example.chefmasterdb.dao;

import com.example.chefmasterdb.database.ConnectionBD;
import com.example.chefmasterdb.model.Categoria;
import com.example.chefmasterdb.model.Ingrediente;
import com.example.chefmasterdb.model.Receta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetaDAO {

    /** ============================
     *  LISTAR TODAS LAS RECETAS
     *  ============================ */
    public List<Receta> listarTodas() throws SQLException {
        List<Receta> recetas = new ArrayList<>();
        String sql = """
                SELECT r.id, r.nombre, r.instrucciones, r.duracion, r.dificultad,
                       c.id AS cat_id, c.nombre AS cat_nombre, c.descripcion AS cat_desc,
                       r.usuario_id
                FROM receta r
                LEFT JOIN categoria c ON r.categoria_id = c.id
                """;

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Receta receta = new Receta();
                receta.setId(rs.getInt("id"));
                receta.setNombre(rs.getString("nombre"));
                receta.setInstrucciones(rs.getString("instrucciones"));
                receta.setDuracion(rs.getInt("duracion"));
                receta.setDificultad(rs.getString("dificultad"));
                receta.setUsuarioId(rs.getInt("usuario_id"));

                int catId = rs.getInt("cat_id");
                if (!rs.wasNull()) {
                    Categoria categoria = new Categoria();
                    categoria.setId(catId);
                    categoria.setNombre(rs.getString("cat_nombre"));
                    categoria.setDescripcion(rs.getString("cat_desc"));
                    receta.setCategoria(categoria);
                }

                recetas.add(receta);
            }
        }

        return recetas;
    }

    /** ============================
     *  LISTAR RECETAS POR USUARIO
     *  ============================ */
    public List<Receta> listarPorUsuario(int usuarioId) throws SQLException {
        List<Receta> recetas = new ArrayList<>();
        String sql = "SELECT * FROM receta WHERE usuario_id = ?";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Receta r = new Receta();
                    r.setId(rs.getInt("id"));
                    r.setNombre(rs.getString("nombre"));
                    r.setInstrucciones(rs.getString("instrucciones"));
                    r.setDificultad(rs.getString("dificultad"));
                    r.setDuracion(rs.getInt("duracion"));
                    r.setUsuarioId(rs.getInt("usuario_id"));
                    recetas.add(r);
                }
            }
        }
        return recetas;
    }


    /** ============================
     * INSERTAR NUEVA RECETA CON INGREDIENTES
     * ============================ */
    public void insertar(Receta receta, List<Ingrediente> ingredientes) throws SQLException {
        String sql = "INSERT INTO receta (nombre, instrucciones, duracion, categoria_id, imagen_url) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, receta.getNombre());
            stmt.setString(2, receta.getInstrucciones());
            stmt.setInt(3, receta.getTiempoMinutos());
            stmt.setInt(4, receta.getCategoria().getId());
            stmt.setString(5, receta.getImageUrl());
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) receta.setId(rs.getInt(1));
            receta.setIngredientes(ingredientes);
        }
    }


    /** ============================
     * ACTUALIZAR RECETA CON INGREDIENTES
     * ============================ */
    private static final String SQL_ACTUALIZAR = "UPDATE receta SET nombre = ?, dificultad = ?, duracion = ?, instrucciones = ?, image_url=?, categoria_id = ? WHERE id = ?";
    public static void actualizar(Receta receta) {
        try (Connection con = ConnectionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, receta.getNombre());
            ps.setString(2, receta.getDificultad());
            ps.setInt(3, receta.getDuracion());
            ps.setString(4, receta.getInstrucciones());
            ps.setInt(5, receta.getCategoria().getId());
            ps.setInt(6, receta.getId());
            ps.setString(7, receta.getImageUrl());
            ps.setInt(8, receta.getId());

            int filasActualizadas = ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** ============================
     *  ELIMINAR RECETA
     *  ============================ */
    public void eliminar(int recetaId) throws SQLException {
        try (Connection conn = ConnectionBD.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM receta_ingrediente WHERE receta_id = ?")) {
                stmt.setInt(1, recetaId);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM receta WHERE id = ?")) {
                stmt.setInt(1, recetaId);
                stmt.executeUpdate();
            }
        }
    }
    /** ============================
     * GUARDAR INGREDIENTES DE LA RECETA
     * ============================ */
    private void guardarIngredientes(Receta receta, Connection conn) throws SQLException {
        if (receta.getIngredientes() == null || receta.getIngredientes().isEmpty()) return;

        // Primero borramos los ingredientes existentes para evitar duplicados
        try (PreparedStatement deleteStmt = conn.prepareStatement(
                "DELETE FROM receta_ingrediente WHERE receta_id = ?")) {
            deleteStmt.setInt(1, receta.getId());
            deleteStmt.executeUpdate();
        }

        String sql = "INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Ingrediente ing : receta.getIngredientes()) {
                if (ing == null) continue;

                stmt.setInt(1, receta.getId());
                stmt.setInt(2, ing.getId());
                stmt.setString(3, "valorPorDefecto"); // reemplaza con la cantidad real

                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }





    /** ============================
     *  CARGAR INGREDIENTES
     *  ============================ */
    private List<Ingrediente> cargarIngredientesReceta(int idReceta, Connection conn) throws SQLException {
        List<Ingrediente> ingredientes = new ArrayList<>();

        String sql = """
            SELECT i.id, i.nombre, i.es_alergeno
            FROM receta_ingrediente ri
            JOIN ingrediente i ON ri.ingrediente_id = i.id
            WHERE ri.receta_id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idReceta);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ingredientes.add(new Ingrediente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBoolean("es_alergeno")
                ));
            }
        }

        return ingredientes;
    }

    /** ============================
     *  LISTAR NOMBRES DE CATEGORÍAS
     *  ============================ */
    public List<String> listarNombresCategorias() throws SQLException {
        List<String> categorias = new ArrayList<>();
        String sql = "SELECT nombre FROM categoria ORDER BY nombre";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categorias.add(rs.getString("nombre"));
            }
        }
        return categorias;
    }

    public List<Receta> buscarFiltrando(String texto, String categoria, String dificultad, int duracionMax) throws SQLException {
        List<Receta> recetas = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
        SELECT DISTINCT r.id, r.nombre, r.instrucciones, r.duracion, r.dificultad,
               c.id AS cat_id, c.nombre AS cat_nombre, c.descripcion AS cat_desc,
               r.usuario_id
        FROM receta r
        LEFT JOIN categoria c ON r.categoria_id = c.id
        LEFT JOIN receta_ingrediente ri ON r.id = ri.receta_id
        LEFT JOIN ingrediente i ON ri.ingrediente_id = i.id
        WHERE r.duracion <= ?
    """);

        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (r.nombre LIKE ? OR i.nombre LIKE ?)");
        }
        if (categoria != null && !categoria.equalsIgnoreCase("Todas")) {
            sql.append(" AND c.nombre = ?");
        }
        if (dificultad != null && !dificultad.equalsIgnoreCase("Todas")) {
            sql.append(" AND r.dificultad = ?");
        }

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int index = 1;
            stmt.setInt(index++, duracionMax);

            if (texto != null && !texto.isBlank()) {
                stmt.setString(index++, "%" + texto + "%");
                stmt.setString(index++, "%" + texto + "%");
            }
            if (categoria != null && !categoria.equalsIgnoreCase("Todas")) {
                stmt.setString(index++, categoria);
            }
            if (dificultad != null && !dificultad.equalsIgnoreCase("Todas")) {
                stmt.setString(index++, dificultad);
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                // Crear receta
                Receta receta = new Receta();
                receta.setId(rs.getInt("id"));
                receta.setNombre(rs.getString("nombre"));
                receta.setInstrucciones(rs.getString("instrucciones"));
                receta.setDuracion(rs.getInt("duracion"));
                receta.setDificultad(rs.getString("dificultad"));
                receta.setUsuarioId(rs.getInt("usuario_id"));

                // Crear categorÃ­a (si existe)
                int catId = rs.getInt("cat_id");
                if (!rs.wasNull()) {
                    Categoria c = new Categoria();
                    c.setId(catId);
                    c.setNombre(rs.getString("cat_nombre"));
                    c.setDescripcion(rs.getString("cat_desc"));
                    receta.setCategoria(c);
                } else {
                    receta.setCategoria(null);
                }

                recetas.add(receta);
            }
        }

        return recetas;
    }

    /** ============================
     *  LISTAR CATEGORÍAS
     *  ============================ */
    public List<Categoria> listarCategorias() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion FROM categoria ORDER BY nombre";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria c = new Categoria();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                c.setDescripcion(rs.getString("descripcion"));
                categorias.add(c);
            }
        }

        return categorias;
    }

    /** ============================
     *  OBTENER INGREDIENTE POR NOMBRE
     *  ============================ */
    public Ingrediente obtenerIngredientePorNombre(String nombre) throws SQLException {
        String sql = "SELECT id, nombre, es_alergeno FROM ingrediente WHERE nombre = ?";
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Ingrediente ing = new Ingrediente();
                    ing.setId(rs.getInt("id"));
                    ing.setNombre(rs.getString("nombre"));
                    ing.setEsAlergeno(rs.getBoolean("es_alergeno"));
                    return ing;
                }
            }
        }
        return null;
    }

    private void borrarIngredientes(int recetaId, Connection conn) throws SQLException {
        String sql = "DELETE FROM receta_ingrediente WHERE receta_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, recetaId);
            stmt.executeUpdate();
        }
    }

    private void guardarReceta(Receta receta, boolean esNueva) throws SQLException {
        if (receta.getIngredientes() == null) {
            receta.setIngredientes(new ArrayList<>());
        }

        String sql;
        if (esNueva) {
            sql = "INSERT INTO receta (nombre, instrucciones, duracion, dificultad, categoria_id) VALUES (?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE receta SET nombre=?, instrucciones=?, duracion=?, dificultad=?, categoria_id=? WHERE id=?";
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionBD.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, receta.getNombre());
            stmt.setString(2, receta.getInstrucciones());
            stmt.setInt(3, receta.getDuracion());
            stmt.setString(4, receta.getDificultad());

            if (receta.getCategoria() != null) {
                stmt.setInt(5, receta.getCategoria().getId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            if (!esNueva) {
                stmt.setInt(6, receta.getId());
            }

            stmt.executeUpdate();

            if (esNueva) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    receta.setId(rs.getInt(1));
                }
            }

            // Guardar ingredientes en la misma conexión
            guardarIngredientes(receta, conn);

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null && !conn.isClosed()) conn.close();
        }
    }
}
