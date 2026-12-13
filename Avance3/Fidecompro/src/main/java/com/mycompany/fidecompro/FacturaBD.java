package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

// guarda y lee las facturas con sus líneas, solo la usa el servidor
public class FacturaBD {

       // lee las facturas y las arma con los clientes, usuarios y productos que ya están en memoria
    // primero se tienen que haber cargado los usuarios, clientes y productos, porque la factura los busca ahí
    public static RegistroFacturas cargar() throws SQLException, RegistroNoEncontradoException {
        RegistroFacturas registro = new RegistroFacturas();
        // se preparan dos consultas: una para todas las facturas y otra para las líneas de una factura según su número
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM facturas ORDER BY numero");
             PreparedStatement psDetalles = con.prepareStatement("SELECT * FROM detalles_factura WHERE numero_factura = ?");
             ResultSet rs = ps.executeQuery()) {
            // por cada fila de la tabla facturas se arma un objeto Factura
            while (rs.next()) {
                // el vendedor se busca en la lista de usuarios con el nombre de usuario guardado en la tabla
                Factura f = new Factura(Datos.usuarios.buscar(rs.getString("vendedor")));
                // se le ponen los datos guardados, así queda con el mismo número y fecha que cuando se emitió
                f.setNumero(rs.getInt("numero"));
                f.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                // el cliente se busca en la lista de clientes con el id guardado en la tabla
                f.setCliente(Datos.clientes.buscarPorId(rs.getInt("id_cliente")));
                // el método de pago y el estado se guardan como texto, valueOf los convierte otra vez al enum
                f.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago")));
                f.setEstado(EstadoFactura.valueOf(rs.getString("estado")));
                f.setPorcentajeDescuento(rs.getDouble("porcentaje_descuento"));
                // las líneas de la factura con el precio que tenían al vender
                psDetalles.setInt(1, f.getNumero());
                try (ResultSet rsDetalles = psDetalles.executeQuery()) {
                    while (rsDetalles.next()) {
                        Producto p = Datos.inventario.buscarProducto(rsDetalles.getString("codigo_producto"));
                        // se agregan directo a la lista y no con agregarDetalle, porque ese método revisa el stock
                        /// y aquí solo se está leyendo una venta que ya se hizo
                        f.getDetalles().add(new DetalleFactura(p, rsDetalles.getInt("cantidad"),
                                rsDetalles.getDouble("precio_unitario")));
                    }
                }
                // la factura ya armada se guarda en el registro según su número
                registro.agregar(f);
            }
        }
        return registro;
    }
     // guarda la factura, sus líneas y las existencias nuevas en una sola transacción
    // si algo falla se hace rollback y no queda nada a medias
    public static void insertar(Factura f) throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            // con setAutoCommit(false) los cambios no se guardan hasta hacer commit
            con.setAutoCommit(false);
            // se preparan dos INSERT: uno para la factura y otro para cada línea de la factura
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO facturas (numero, fecha, id_cliente, vendedor, "
                    + "metodo_pago, estado, porcentaje_descuento) VALUES (?, ?, ?, ?, ?, ?, ?)");
                 PreparedStatement psDetalle = con.prepareStatement("INSERT INTO detalles_factura (numero_factura, "
                    + "codigo_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)")) {
                // datos de la factura, del cliente se guarda el id y del vendedor el nombre de usuario
                // el método de pago y el estado se guardan como texto con name()
                ps.setInt(1, f.getNumero());
                ps.setTimestamp(2, Timestamp.valueOf(f.getFecha()));
                ps.setInt(3, f.getCliente().getId());
                ps.setString(4, f.getVendedor().getNombreUsuario());
                ps.setString(5, f.getMetodoPago().name());
                ps.setString(6, f.getEstado().name());
                ps.setDouble(7, f.getPorcentajeDescuento());
                ps.executeUpdate();
                // por cada línea se guarda el producto, la cantidad y el precio al que se vendió,
                // y se actualizan las existencias del producto con la misma conexión
                for (DetalleFactura d : f.getDetalles()) {
                    psDetalle.setInt(1, f.getNumero());
                    psDetalle.setString(2, d.getProducto().getCodigo());
                    psDetalle.setInt(3, d.getCantidad());
                    psDetalle.setDouble(4, d.getPrecioUnitario());
                    psDetalle.executeUpdate();
                    ProductoBD.actualizarExistencias(con, d.getProducto());
                }
                // si todo salió bien se guarda todo junto
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
    // cambia el estado a ANULADA y devuelve las existencias, también en una transacción
    public static void anular(Factura f) throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            // con setAutoCommit(false) los cambios no se guardan hasta hacer commit
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("UPDATE facturas SET estado = ? WHERE numero = ?")) {
                // la factura ya viene anulada desde memoria, aquí solo se guarda su estado en la tabla
                ps.setString(1, f.getEstado().name());
                ps.setInt(2, f.getNumero());
                ps.executeUpdate();
                // las existencias de cada producto ya se devolvieron en memoria, aquí se guardan en la tabla
                for (DetalleFactura d : f.getDetalles()) {
                    ProductoBD.actualizarExistencias(con, d.getProducto());
                }
                // si todo salió bien se guarda todo junto
                con.commit();
            } catch (SQLException e) {
                // si algo falla se deshace todo, así no queda la factura anulada sin devolver las existencias
                con.rollback();
                throw e;
            }
        }
    }
}
