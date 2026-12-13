package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;

// CRUD de la tabla productos y registro de los ajustes de stock, solo la usa el servidor
public class ProductoBD {

    // lee los productos y los mete en su categoría dentro del inventario que recibe
    // según la columna tipo se crea el objeto de la subclase que corresponde
    public static void cargar(Inventario inventario) throws SQLException {
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM productos");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // datos que tienen todos los productos sin importar el tipo
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                Categoria categoria = inventario.buscarCategoria(rs.getString("categoria"));
                double compra = rs.getDouble("valor_compra");
                double venta = rs.getDouble("valor_venta");
                int existencias = rs.getInt("existencias");
                int minimo = rs.getInt("stock_minimo");
                Producto p;
                String tipo = rs.getString("tipo");
                if (tipo.equals("Abarrote")) {
                    p = new Abarrote(codigo, nombre, categoria, compra, venta, existencias, minimo,
                            rs.getDate("fecha_vencimiento").toLocalDate(), rs.getBoolean("canasta_basica"));
                } else if (tipo.equals("Bebida")) {
                    p = new Bebida(codigo, nombre, categoria, compra, venta, existencias, minimo,
                            rs.getInt("volumen_ml"), rs.getBoolean("retornable"));
                } else {
                    p = new ArticuloHogar(codigo, nombre, categoria, compra, venta, existencias, minimo,
                            rs.getString("marca"), rs.getString("presentacion"));
                }
                // el estado activo se pone aparte porque los constructores siempre lo dejan en true
                p.setActivo(rs.getBoolean("activo"));
                inventario.agregarProducto(p);
            }
        }
    }

    // inserta el producto, las columnas que no son de su tipo quedan en NULL
    public static void agregar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (codigo, tipo, nombre, categoria, valor_compra, valor_venta, existencias, "
                + "stock_minimo, activo, fecha_vencimiento, canasta_basica, volumen_ml, retornable, marca, presentacion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.obtenerTipo().equals("Art. hogar") ? "ArticuloHogar" : p.obtenerTipo());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getCategoria().getNombre());
            ps.setDouble(5, p.getValorCompra());
            ps.setDouble(6, p.getValorVenta());
            ps.setInt(7, p.getExistencias());
            ps.setInt(8, p.getStockMinimo());
            ps.setBoolean(9, p.isActivo());
            // primero se dejan en NULL los datos propios y después se llenan los del tipo con instanceof
            for (int i = 10; i <= 15; i++) {
                ps.setNull(i, Types.NULL);
            }
            if (p instanceof Abarrote) {
                Abarrote a = (Abarrote) p;
                ps.setDate(10, Date.valueOf(a.getFechaVencimiento()));
                ps.setBoolean(11, a.isCanastaBasica());
            } else if (p instanceof Bebida) {
                Bebida b = (Bebida) p;
                ps.setInt(12, b.getVolumenMl());
                ps.setBoolean(13, b.isRetornable());
            } else {
                ArticuloHogar h = (ArticuloHogar) p;
                ps.setString(14, h.getMarca());
                ps.setString(15, h.getPresentacion());
            }
            ps.executeUpdate();
        }
    }

    // al editar solo cambian los datos comunes, el tipo y el código no se pueden cambiar
    public static void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, categoria = ?, valor_compra = ?, valor_venta = ?, "
                + "existencias = ?, stock_minimo = ?, activo = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria().getNombre());
            ps.setDouble(3, p.getValorCompra());
            ps.setDouble(4, p.getValorVenta());
            ps.setInt(5, p.getExistencias());
            ps.setInt(6, p.getStockMinimo());
            ps.setBoolean(7, p.isActivo());
            ps.setString(8, p.getCodigo());
            ps.executeUpdate();
        }
    }

    // permite borrar de la tabla productos el producto según el código que se recibe por parámetro
    public static void eliminar(String codigo) throws SQLException {
        // el try cierra solo la conexión y el PreparedStatement al terminar
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM productos WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    // guarda las existencias nuevas y el ajuste con su motivo en una sola transacción
    public static void registrarAjuste(Producto p, int cantidad, String motivo, String usuario) throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            // con setAutoCommit(false) los cambios no se guardan hasta hacer commit
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO ajustes_stock "
                    + "(codigo_producto, cantidad, motivo, fecha, usuario) VALUES (?, ?, ?, ?, ?)")) {
                // primero actualiza las existencias del producto con la misma conexión
                actualizarExistencias(con, p);
                // después guarda el ajuste con la fecha y hora actual y el usuario que lo hizo
                ps.setString(1, p.getCodigo());
                ps.setInt(2, cantidad);
                ps.setString(3, motivo);
                ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(5, usuario);
                ps.executeUpdate();
                // si todo salió bien se guardan los dos cambios juntos
                con.commit();
            } catch (SQLException e) {
                // si algo falla se deshace todo, así no queda guardada solo una parte
                con.rollback();
                throw e;
            }
        }
    }

    // recibe la conexión de afuera para poder usarlo dentro de otra transacción (facturas)
    public static void actualizarExistencias(Connection con, Producto p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE productos SET existencias = ? WHERE codigo = ?")) {
            ps.setInt(1, p.getExistencias());
            ps.setString(2, p.getCodigo());
            ps.executeUpdate();
        }
    }
}
