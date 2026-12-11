package com.portafolio.usuarios.dao;

import java.util.List;
import com.portafolio.usuarios.modelo.Usuario;

public interface UsuarioDao {

    Usuario buscarPorEmail(String email);

    Usuario buscarPorNombre(String nombre);

    int guardar(Usuario usuario);

    List<Usuario> obtenerTodos();

    Usuario buscarPorId(int id);

    boolean eliminarPorId(int id);

    Usuario actualizar(Usuario usuario);
}
