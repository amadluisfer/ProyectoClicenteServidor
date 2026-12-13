package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// CRUD de la tabla clientes, solo la usa el servidor
public class ClienteBD {

    public static List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM clientes");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente(TipoIdentificacion.valueOf(rs.getString("tipo_identificacion")),
                        rs.getString("identificacion"), rs.getString("nombre"), rs.getString("telefono"),
                        rs.getString("correo"), rs.getString("direccion"));
                // se le dejan el id y la fecha que tenía guardados
                c.setId(rs.getInt("id"));
                c.setActivo(rs.getBoolean("activo"));
                c.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
                lista.add(c);
            }
        }
        return lista;
    }

    // permite insertar un cliente nuevo en la tabla clientes, los ? se llenan en el método guardar
    public static void agregar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (tipo_identificacion, identificacion, nombre, telefono, correo, direccion, "
                + "activo, fecha_registro, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        guardar(sql, c);
    }

    // permite actualizar en la tabla clientes los datos del cliente según el id, los ? se llenan en el método guardar
    public static void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET tipo_identificacion = ?, identificacion = ?, nombre = ?, telefono = ?, "
                + "correo = ?, direccion = ?, activo = ?, fecha_registro = ? WHERE id = ?";
        guardar(sql, c);
    }

   // permite llenar los ? del INSERT de agregar y del UPDATE de actualizar, los dos piden los datos
    // en el mismo orden y el id siempre va de último (el ? número 9), por eso sirve el mismo método
    private static void guardar(String sql, Cliente c) throws SQLException {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getTipoIdentificacion().name());
            ps.setString(2, c.getIdentificacion());
            ps.setString(3, c.getNombre());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getDireccion());
            ps.setBoolean(7, c.isActivo());
            ps.setDate(8, Date.valueOf(c.getFechaRegistro()));
            ps.setInt(9, c.getId());
            ps.executeUpdate();
        }
    }

    // permite borrar de la tabla clientes el cliente según el id que se recibe por parámetro
    public static void eliminar(int id) throws SQLException {
        // el try cierra solo la conexión y el PreparedStatement al terminar
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
