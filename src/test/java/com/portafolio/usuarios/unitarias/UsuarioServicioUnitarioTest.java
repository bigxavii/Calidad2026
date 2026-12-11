package com.portafolio.usuarios.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portafolio.usuarios.dao.UsuarioDao;
import com.portafolio.usuarios.modelo.Usuario;
import com.portafolio.usuarios.servicio.UsuarioServicio;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioUnitarioTest {

    @Mock
    private UsuarioDao usuarioDao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Test
    void crearUsuarioCaminoFeliz() {
        String nombre = "Valeria Campos";
        String email = "valeria.campos@dominio.com";
        String clave = "ClaveSegura2026";

        when(usuarioDao.buscarPorEmail(email)).thenReturn(null);
        when(usuarioDao.guardar(any(Usuario.class))).thenReturn(10);

        Usuario resultado = usuarioServicio.registrarUsuario(nombre, email, clave);

        assertNotNull(resultado);
        assertEquals(10, resultado.getId());
        assertEquals(nombre, resultado.getNombre());
        assertEquals(email, resultado.getEmail());
        assertEquals(clave, resultado.getPassword());

        verify(usuarioDao, times(1)).buscarPorEmail(email);
        verify(usuarioDao, times(1)).guardar(any(Usuario.class));
    }

    @Test
    void crearUsuarioCorreoYaExisteNoFeliz() {
        String emailRepetido = "rodrigo.silva@dominio.com";
        Usuario registradoPreviamente = new Usuario("Rodrigo Silva", emailRepetido, "Original99");
        registradoPreviamente.setId(4);

        when(usuarioDao.buscarPorEmail(emailRepetido)).thenReturn(registradoPreviamente);

        Usuario resultado = usuarioServicio.registrarUsuario("Otro Nombre", emailRepetido, "NuevaClave88");

        assertNotNull(resultado);
        assertEquals(4, resultado.getId());
        assertEquals("Rodrigo Silva", resultado.getNombre());

        verify(usuarioDao, times(1)).buscarPorEmail(emailRepetido);
        verify(usuarioDao, never()).guardar(any(Usuario.class));
    }

    @Test
    void borrarUsuarioCaminoFeliz() {
        int idObjetivo = 7;
        Usuario usuarioActivo = new Usuario("Fernanda Ortiz", "fer.ortiz@dominio.com", "PassValida1");
        usuarioActivo.setId(idObjetivo);

        when(usuarioDao.buscarPorId(idObjetivo)).thenReturn(usuarioActivo);
        when(usuarioDao.eliminarPorId(idObjetivo)).thenReturn(true);

        boolean borrado = usuarioServicio.eliminarUsuario(idObjetivo);

        assertTrue(borrado);
        verify(usuarioDao, times(1)).buscarPorId(idObjetivo);
        verify(usuarioDao, times(1)).eliminarPorId(idObjetivo);
    }

    @Test
    void borrarUsuarioNoExisteNoFeliz() {
        int idInexistente = 808;
        when(usuarioDao.buscarPorId(idInexistente)).thenReturn(null);

        boolean borrado = usuarioServicio.eliminarUsuario(idInexistente);

        assertFalse(borrado);
        verify(usuarioDao, times(1)).buscarPorId(idInexistente);
        verify(usuarioDao, never()).eliminarPorId(anyInt());
    }

    @Test
    void actualizarPasswordCaminoFeliz() {
        int idUsuario = 3;
        Usuario usuarioActual = new Usuario("Hector Paredes", "hector.p@dominio.com", "ClaveVieja1");
        usuarioActual.setId(idUsuario);

        Usuario usuarioActualizado = new Usuario("Hector Paredes", "hector.p@dominio.com", "ClaveNueva2");
        usuarioActualizado.setId(idUsuario);

        when(usuarioDao.buscarPorId(idUsuario)).thenReturn(usuarioActual);
        when(usuarioDao.actualizar(any(Usuario.class))).thenReturn(usuarioActualizado);

        Usuario respuesta = usuarioServicio.actualizarPassword(idUsuario, "ClaveNueva2");

        assertNotNull(respuesta);
        assertEquals("ClaveNueva2", respuesta.getPassword());
        assertEquals("Hector Paredes", respuesta.getNombre());

        verify(usuarioDao, times(1)).buscarPorId(idUsuario);
        verify(usuarioDao, times(1)).actualizar(any(Usuario.class));
    }

    @Test
    void actualizarPasswordNoExisteNoFeliz() {
        int idDesconocido = 404;
        when(usuarioDao.buscarPorId(idDesconocido)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            usuarioServicio.actualizarPassword(idDesconocido, "ClaveNueva99");
        });

        verify(usuarioDao, times(1)).buscarPorId(idDesconocido);
        verify(usuarioDao, never()).actualizar(any(Usuario.class));
    }

    @Test
    void buscarPorEmail() {
        String correoBuscado = "sofia.navarro@dominio.com";
        Usuario esperado = new Usuario("Sofia Navarro", correoBuscado, "Acceso2026");
        esperado.setId(12);

        when(usuarioDao.buscarPorEmail(correoBuscado)).thenReturn(esperado);
        when(usuarioDao.buscarPorEmail("nadie@dominio.com")).thenReturn(null);

        Usuario encontrado = usuarioServicio.consultarPorEmail(correoBuscado);
        Usuario noEncontrado = usuarioServicio.consultarPorEmail("nadie@dominio.com");

        assertNotNull(encontrado);
        assertEquals(12, encontrado.getId());
        assertNull(noEncontrado);
    }

    @Test
    void buscarPorId() {
        int idBuscado = 15;
        Usuario esperado = new Usuario("Mateo Rios", "mateo.rios@dominio.com", "Acceso9876");
        esperado.setId(idBuscado);

        when(usuarioDao.buscarPorId(idBuscado)).thenReturn(esperado);
        when(usuarioDao.buscarPorId(999)).thenReturn(null);

        Usuario encontrado = usuarioServicio.consultarPorId(idBuscado);
        Usuario noEncontrado = usuarioServicio.consultarPorId(999);

        assertNotNull(encontrado);
        assertEquals("Mateo Rios", encontrado.getNombre());
        assertNull(noEncontrado);
    }

    @Test
    void buscarTodos() {
        Usuario primero = new Usuario("Elena Cruz", "elena@dominio.com", "Pass12345");
        Usuario segundo = new Usuario("Diego Luna", "diego@dominio.com", "Pass67890");
        List<Usuario> listado = Arrays.asList(primero, segundo);

        when(usuarioDao.obtenerTodos()).thenReturn(listado);

        List<Usuario> resultado = usuarioServicio.consultarTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Elena Cruz", resultado.get(0).getNombre());
        verify(usuarioDao, times(1)).obtenerTodos();
    }
}
