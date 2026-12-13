package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// CRUD de la tabla usuarios, solo la usa el servidor
public class UsuarioBD {

    public static List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM usuarios");
             ResultSet rs = ps.executeQuery()) {
             while (rs.next()) {
                // en la tabla la contraseña ya está cifrada, por eso al constructor se le manda vacía
                // (el constructor la cifraría otra vez) y después se le pone la de la tabla tal cual
                Usuario u = new Usuario(rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo"),
                        rs.getString("identificacion"), rs.getString("nombre_usuario"), "", Rol.valueOf(rs.getString("rol")));
                u.setContrasenaCifrada(rs.getString("contrasena"));
                u.setActivo(rs.getBoolean("activo"));
                lista.add(u);
            }
        }
        return lista;
    }

    // permite insertar un usuario nuevo en la base de datos, los ? se llenan en el método guardar
    public static void agregar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, telefono, correo, identificacion, contrasena, rol, activo, nombre_usuario) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        guardar(sql, u);
    }

     // permite actualizar en la base de datos los datos del usuario según el nombre de usuario,
    // el nombre de usuario va de último en el ? del WHERE para usar el mismo método guardar que el INSERT
    public static void actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, telefono = ?, correo = ?, identificacion = ?, contrasena = ?, "
                + "rol = ?, activo = ? WHERE nombre_usuario = ?";
        guardar(sql, u);
    }
    
    // el INSERT y el UPDATE llevan los mismos datos en el mismo orden, por eso usan el mismo método
    private static void guardar(String sql, Usuario u) throws SQLException {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getTelefono());
            ps.setString(3, u.getCorreo());
            ps.setString(4, u.getIdentificacion());
            ps.setString(5, u.getContrasena());
            ps.setString(6, u.getRol().name());
            ps.setBoolean(7, u.isActivo());
            ps.setString(8, u.getNombreUsuario());
            ps.executeUpdate();
        }
    }

    // permite borrar de la tabla usuarios el usuario según el nombre de usuario que se recibe por parámetro
    public static void eliminar(String nombreUsuario) throws SQLException {
        // el try cierra solo la conexión y el PreparedStatement al terminar
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM usuarios WHERE nombre_usuario = ?")) {
            ps.setString(1, nombreUsuario);
            ps.executeUpdate();
        }
    }
}
