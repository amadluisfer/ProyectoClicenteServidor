package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// CRUD de la tabla categorias, solo la usa el servidor
public class CategoriaBD {

    // permite leer todas las categorías de la tabla ordenadas por nombre y devolverlas en una lista
    public static List<Categoria> listar() throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM categorias ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            // por cada fila de la tabla se crea una categoría con su nombre y descripción
            while (rs.next()) {
                lista.add(new Categoria(rs.getString("nombre"), rs.getString("descripcion")));
            }
        }
        return lista;
    }

    // permite insertar una categoría nueva, los ? se llenan en el método ejecutar
    public static void agregar(Categoria c) throws SQLException {
        ejecutar("INSERT INTO categorias (descripcion, nombre) VALUES (?, ?)", c);
    }

    // permite cambiar la descripción de la categoría según el nombre, los ? se llenan en el método ejecutar
    public static void actualizar(Categoria c) throws SQLException {
        ejecutar("UPDATE categorias SET descripcion = ? WHERE nombre = ?", c);
    }

    // permite llenar los ? del INSERT y del UPDATE, los dos piden primero la descripción y después el nombre
    private static void ejecutar(String sql, Categoria c) throws SQLException {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getDescripcion());
            ps.setString(2, c.getNombre());
            ps.executeUpdate();
        }
    }

    // permite borrar de la tabla la categoría según el nombre que se recibe por parámetro
    public static void eliminar(String nombre) throws SQLException {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM categorias WHERE nombre = ?")) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }
}
