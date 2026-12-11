package com.portafolio.usuarios.servicio;

import java.util.Collections;
import java.util.List;
import com.portafolio.usuarios.dao.UsuarioDao;
import com.portafolio.usuarios.modelo.Usuario;

public class UsuarioServicio {

    private final UsuarioDao usuarioDao;

    public UsuarioServicio(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public Usuario registrarUsuario(String nombre, String email, String password) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        if (email == null || !email.contains("@")) {
            return null;
        }
        if (password == null || password.length() < 8 || password.length() > 16) {
            return null;
        }

        Usuario previo = usuarioDao.buscarPorEmail(email);
        if (previo != null) {
            return previo;
        }

        Usuario nuevoUsuario = new Usuario(nombre, email, password);
        int idAsignado = usuarioDao.guardar(nuevoUsuario);
        nuevoUsuario.setId(idAsignado);
        return nuevoUsuario;
    }

    public List<Usuario> consultarTodos() {
        List<Usuario> resultados = usuarioDao.obtenerTodos();
        return resultados != null ? resultados : Collections.emptyList();
    }

    public Usuario consultarPorEmail(String email) {
        return usuarioDao.buscarPorEmail(email);
    }

    public Usuario consultarPorId(int id) {
        return usuarioDao.buscarPorId(id);
    }

    public Usuario actualizarPassword(int id, String nuevaPassword) {
        Usuario actual = usuarioDao.buscarPorId(id);
        if (actual == null) {
            throw new IllegalArgumentException("Usuario no encontrado con id: " + id);
        }
        if (nuevaPassword == null || nuevaPassword.length() < 8 || nuevaPassword.length() > 16) {
            throw new IllegalArgumentException("Longitud de password invalida");
        }
        actual.setPassword(nuevaPassword);
        return usuarioDao.actualizar(actual);
    }

    public boolean eliminarUsuario(int id) {
        Usuario existente = usuarioDao.buscarPorId(id);
        if (existente == null) {
            return false;
        }
        return usuarioDao.eliminarPorId(id);
    }
}
