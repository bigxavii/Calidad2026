package com.portafolio.usuarios.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.portafolio.usuarios.modelo.Usuario;

public class UsuarioDaoDBC implements UsuarioDao {

    private final String urlConexion;
    private final String usuarioBd;
    private final String claveBd;

    public UsuarioDaoDBC(String urlConexion, String usuarioBd, String claveBd) {
        this.urlConexion = urlConexion;
        this.usuarioBd = usuarioBd;
        this.claveBd = claveBd;
    }

    private Connection abrirConexion() throws SQLException {
        return DriverManager.getConnection(urlConexion, usuarioBd, claveBd);
    }

    private Usuario mapearRegistro(ResultSet rs) throws SQLException {
        Usuario registro = new Usuario();
        registro.setId(rs.getInt("id"));
        registro.setNombre(rs.getString("nombre"));
        registro.setEmail(rs.getString("email"));
        registro.setPassword(rs.getString("password"));
        return registro;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        String consulta = "SELECT id, nombre, email, password FROM Usuario WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearRegistro(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar usuario por email", e);
        }
    }

    @Override
    public Usuario buscarPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        String consulta = "SELECT id, nombre, email, password FROM Usuario WHERE LOWER(nombre) = LOWER(?)";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearRegistro(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar usuario por nombre", e);
        }
    }

    @Override
    public int guardar(Usuario usuario) {
        String consulta = "INSERT INTO Usuario (nombre, email, password) VALUES (?, ?, ?)";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    int idGenerado = llaves.getInt(1);
                    usuario.setId(idGenerado);
                    return idGenerado;
                }
            }
            throw new IllegalStateException("No se obtuvo el identificador generado");
        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar el usuario", e);
        }
    }

    @Override
    public List<Usuario> obtenerTodos() {
        String consulta = "SELECT id, nombre, email, password FROM Usuario ORDER BY id ASC";
        List<Usuario> listaUsuarios = new ArrayList<>();
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listaUsuarios.add(mapearRegistro(rs));
            }
            return listaUsuarios;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar todos los usuarios", e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) {
        String consulta = "SELECT id, nombre, email, password FROM Usuario WHERE id = ?";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearRegistro(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar usuario por id", e);
        }
    }

    @Override
    public boolean eliminarPorId(int id) {
        String consulta = "DELETE FROM Usuario WHERE id = ?";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al eliminar usuario por id", e);
        }
    }

    @Override
    public Usuario actualizar(Usuario usuario) {
        String consulta = "UPDATE Usuario SET nombre = ?, email = ?, password = ? WHERE id = ?";
        try (Connection conn = abrirConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.setInt(4, usuario.getId());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                return null;
            }
            return buscarPorId(usuario.getId());
        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar el usuario", e);
        }
    }
}
