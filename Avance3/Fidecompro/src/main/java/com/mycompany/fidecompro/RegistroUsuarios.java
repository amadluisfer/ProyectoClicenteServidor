package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// guarda los usuarios del sistema y valida el inicio de sesión
public class RegistroUsuarios implements Serializable {

    // HashMap que guarda los usuarios usando el nombre de usuario como la llave
    private Map<String, Usuario> usuarios;

    public RegistroUsuarios() {
        usuarios = new HashMap<>();
    }

    public void agregar(Usuario usuario) {
        usuarios.put(usuario.getNombreUsuario(), usuario);
    }

    // busca el usuario por la llave del mapa y valida la contraseña, si falla lanza la excepción
    public Usuario iniciarSesion(String nombreUsuario, String contrasena) throws CredencialesInvalidasException {
        Usuario u = usuarios.get(nombreUsuario);
        if (u == null || !u.validarCredenciales(nombreUsuario, contrasena)) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos.");
        }
        return u;
    }

    public Usuario buscar(String nombreUsuario) {
        return usuarios.get(nombreUsuario);
    }

    public boolean existeUsuario(String nombreUsuario) {
        return usuarios.containsKey(nombreUsuario);
    }

    // revisa si otra cuenta ya tiene esa cédula
    public boolean existeIdentificacion(String identificacion) {
        for (Usuario u : usuarios.values()) {
            if (u.getIdentificacion().equals(identificacion)) {
                return true;
            }
        }
        return false;
    }

    public void eliminar(String nombreUsuario) {
        usuarios.remove(nombreUsuario);
    }

    // devuelve los usuarios ordenados por nombre de usuario
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>(usuarios.values());
        Collections.sort(lista, (a, b) -> a.getNombreUsuario().compareToIgnoreCase(b.getNombreUsuario()));
        return lista;
    }
}
