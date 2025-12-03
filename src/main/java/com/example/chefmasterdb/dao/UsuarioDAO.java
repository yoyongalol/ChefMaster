package com.example.chefmasterdb.dao;

import com.example.chefmasterdb.database.ConnectionBD;
import com.example.chefmasterdb.model.Usuario;

import java.sql.*;

public class UsuarioDAO {

    public boolean registrar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nombre, email, password) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getPassword());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public Usuario login(String email, String password) {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND password = ?";

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public Usuario obtenerPorNombre(String nombre) {
        String sql = "SELECT id, nombre, password, email FROM usuarios WHERE nombre = ?";
        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setNombre(rs.getString("nombre"));
                    u.setPassword(rs.getString("password"));
                    u.setEmail(rs.getString("email")); // si existe
                    return u;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // método alternativo útil: validar login (opcional)
    public boolean validarCredenciales(String nombre, String password) {
        Usuario u = obtenerPorNombre(nombre);
        if (u == null) return false;
        // si guardas hashes, aquí comparas hashes; si no, compara texto plano (no recomendado para producción)
        return password.equals(u.getPassword());
    }

    public boolean actualizar(Usuario usuario) {
        // Si la contraseña es vacía o null, no la actualizamos
        String sql;
        if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
            sql = "UPDATE usuarios SET nombre = ?, email = ? WHERE id = ?";
        } else {
            sql = "UPDATE usuarios SET nombre = ?, email = ?, password = ? WHERE id = ?";
        }

        try (Connection conn = ConnectionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());

            if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
                stmt.setInt(3, usuario.getIdUsuario());
            } else {
                stmt.setString(3, usuario.getPassword());
                stmt.setInt(4, usuario.getIdUsuario());
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

