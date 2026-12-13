package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// reglas del negocio del lado del servidor
// trabaja con los datos en memoria (clase Datos) y cada cambio lo guarda en la base de datos
// HiloCliente siempre llama estos métodos dentro de un synchronized,
// así dos cajas nunca cambian los datos al mismo tiempo
public class GestorServidor {

    // lee todo de la base de datos y lo deja en Datos
    // ****  si la base de datos está vacía se cargan los datos de prueba y se guardan ****
    public static void cargarDatos() throws SQLException, RegistroNoEncontradoException {
        Datos.usuarios = new RegistroUsuarios();
        Datos.clientes = new RegistroClientes();
        Datos.inventario = new Inventario();
        Datos.facturas = new RegistroFacturas();
        List<Usuario> usuarios = UsuarioBD.listar();
        if (usuarios.isEmpty()) {
            Datos.cargarDatosDePrueba();
            guardarDatosDePrueba();
            return;
        }
        for (Usuario u : usuarios) {
            Datos.usuarios.agregar(u);
        }
        for (Cliente c : ClienteBD.listar()) {
            Datos.clientes.agregar(c);
            // para que los clientes nuevos sigan con el siguiente id
            Cliente.actualizarContador(c.getId());
        }
        for (Categoria c : CategoriaBD.listar()) {
            Datos.inventario.agregarCategoria(c);
        }
        ProductoBD.cargar(Datos.inventario);
        // las facturas van de último porque usan los clientes, usuarios y productos
        Datos.facturas = FacturaBD.cargar();
    }

    // la primera vez que se usa la base de datos se guardan los datos de ejemplo
    private static void guardarDatosDePrueba() throws SQLException {
        for (Usuario u : Datos.usuarios.listar()) {
            UsuarioBD.agregar(u);
        }
        for (Cliente c : Datos.clientes.listar()) {
            ClienteBD.agregar(c);
        }
        for (Categoria c : Datos.inventario.getCategorias()) {
            CategoriaBD.agregar(c);
        }
        for (Producto p : Datos.inventario.listarProductos()) {
            ProductoBD.agregar(p);
        }
    }

    public static Usuario iniciarSesion(String nombreUsuario, String contrasena) throws CredencialesInvalidasException {
        return Datos.usuarios.iniciarSesion(nombreUsuario, contrasena);
    }

    // lo que necesitan las cajas para trabajar: clientes, inventario y facturas
    public static Object[] datosParaCaja() {
        return new Object[]{Datos.clientes, Datos.inventario, Datos.facturas};
    }

    // permite devolver la lista de usuarios ordenada como un ArrayList para enviarla a la caja por el socket
    public static ArrayList<Usuario> listarUsuarios() {
        return new ArrayList<>(Datos.usuarios.listar());
    }

    // permite agregar un usuario nuevo, primero revisa que no se repita el nombre de usuario ni la identificación
    public static String agregarUsuario(Usuario u) throws SQLException {
        if (Datos.usuarios.existeUsuario(u.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe.");
        }
        if (Datos.usuarios.existeIdentificacion(u.getIdentificacion())) {
            throw new IllegalArgumentException("Ya existe un usuario con esa identificación.");
        }
        // se guarda en la lista en memoria y también en la base de datos
        Datos.usuarios.agregar(u);
        UsuarioBD.agregar(u);
        return "Usuario creado correctamente.";
    }

    // se busca el usuario guardado y se le copian los cambios que mandó la caja
    public static String actualizarUsuario(Usuario cambios) throws SQLException {
        Usuario u = Datos.usuarios.buscar(cambios.getNombreUsuario());
        if (u == null) {
            throw new IllegalArgumentException("El usuario ya no existe.");
        }
        u.setNombre(cambios.getNombre());
        u.setTelefono(cambios.getTelefono());
        u.setCorreo(cambios.getCorreo());
        u.setRol(cambios.getRol());
        u.setActivo(cambios.isActivo());
        u.setContrasenaCifrada(cambios.getContrasena());
        UsuarioBD.actualizar(u);
        return "Usuario actualizado correctamente.";
    }

    // si ya emitió facturas no se borra, se desactiva para no perder el historial
    public static String eliminarUsuario(String nombreUsuario, Usuario quienPide) throws SQLException {
        Usuario u = Datos.usuarios.buscar(nombreUsuario);
        if (u == null) {
            throw new IllegalArgumentException("El usuario ya no existe.");
        }
        // no deja que el administrador se borre a sí mismo
        if (quienPide != null && quienPide.getNombreUsuario().equals(nombreUsuario)) {
            throw new IllegalArgumentException("No puede eliminar el usuario con el que inició sesión.");
        }
        if (Datos.facturas.usuarioTieneFacturas(u)) {
            u.setActivo(false);
            UsuarioBD.actualizar(u);
            return "El usuario tiene facturas registradas, se desactivó para conservar el historial.";
        }
        // si no tiene facturas se borra de la lista en memoria y de la base de datos
        Datos.usuarios.eliminar(nombreUsuario);
        UsuarioBD.eliminar(nombreUsuario);
        return "Usuario eliminado correctamente.";
    }

    // el cliente se crea de nuevo  para que el id lo asigne el servidor y no se repita entre cajas
    public static String agregarCliente(Cliente datos) throws SQLException {
        Cliente nuevo = new Cliente(datos.getTipoIdentificacion(), datos.getIdentificacion(), datos.getNombre(),
                datos.getTelefono(), datos.getCorreo(), datos.getDireccion());
        nuevo.setActivo(datos.isActivo());
        Datos.clientes.agregar(nuevo);
        ClienteBD.agregar(nuevo);
        return "Cliente registrado correctamente.";
    }

    // permite actualizar los datos de un cliente según el id del cliente que llega desde la caja
    public static String actualizarCliente(Cliente cambios) throws SQLException {
        Cliente c = Datos.clientes.buscarPorId(cambios.getId());
        if (c == null) {
            throw new IllegalArgumentException("El cliente ya no existe.");
        }
        // se copian los cambios al cliente que está en memoria y después se guarda en la base de datos
        c.setNombre(cambios.getNombre());
        c.setTelefono(cambios.getTelefono());
        c.setCorreo(cambios.getCorreo());
        c.setDireccion(cambios.getDireccion());
        c.setActivo(cambios.isActivo());
        ClienteBD.actualizar(c);
        return "Cliente actualizado correctamente.";
    }

    // permite eliminar un cliente según el id, 
    //si ya tiene facturas no se borra, se desactiva para no perder el historial
    public static String eliminarCliente(int id) throws SQLException {
        Cliente c = Datos.clientes.buscarPorId(id);
        if (c == null) {
            throw new IllegalArgumentException("El cliente ya no existe.");
        }
        if (Datos.facturas.clienteTieneFacturas(c)) {
            c.setActivo(false);
            ClienteBD.actualizar(c);
            return "El cliente tiene facturas, se desactivó para conservar el historial.";
        }
        // si no tiene facturas se borra de la lista en memoria y de la base de datos
        Datos.clientes.eliminar(c);
        ClienteBD.eliminar(id);
        return "Cliente eliminado correctamente.";
    }

    // permite agregar una categoría nueva, primero revisa que no exista otra con el mismo nombre
    public static String agregarCategoria(Categoria datos) throws SQLException {
        if (Datos.inventario.buscarCategoria(datos.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
        }
        // se crea una categoría nueva con el nombre y la descripción que llegan de la caja, empieza sin productos
        Categoria nueva = new Categoria(datos.getNombre(), datos.getDescripcion());
        // se guarda en el inventario en memoria y también en la base de datos
        Datos.inventario.agregarCategoria(nueva);
        CategoriaBD.agregar(nueva);
        return "Categoría creada correctamente.";
    }

    // permite cambiar la descripción de una categoría, el nombre no se cambia porque es con el que se busca
    public static String actualizarCategoria(Categoria cambios) throws SQLException {
        // si la categoría no existe, buscarCategoria lanza el error
        Categoria c = buscarCategoria(cambios.getNombre());
        c.setDescripcion(cambios.getDescripcion());
        CategoriaBD.actualizar(c);
        return "Categoría actualizada correctamente.";
    }

    // permite eliminar una categoría según el nombre, el inventario no deja borrarla si todavía tiene productos
    public static String eliminarCategoria(String nombre) throws SQLException {
        Categoria c = buscarCategoria(nombre);
        Datos.inventario.eliminarCategoria(c);
        CategoriaBD.eliminar(nombre);
        return "Categoría eliminada correctamente.";
    }

    // permite buscar una categoría por nombre, si no existe lanza un error para avisarle a la caja
    private static Categoria buscarCategoria(String nombre) {
        Categoria c = Datos.inventario.buscarCategoria(nombre);
        if (c == null) {
            throw new IllegalArgumentException("La categoría ya no existe.");
        }
        return c;
    }

    // el producto llega con una copia de la categoría, se cambia por la categoría del servidor
    public static String agregarProducto(Producto p) throws SQLException {
        if (Datos.inventario.existeCodigo(p.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto con ese código.");
        }
        p.setCategoria(buscarCategoria(p.getCategoria().getNombre()));
        Datos.inventario.agregarProducto(p);
        ProductoBD.agregar(p);
        return "Producto registrado correctamente.";
    }

    // permite actualizar un producto según el código, si el producto no existe buscarProducto lanza RegistroNoEncontradoException
    public static String actualizarProducto(Producto cambios) throws SQLException, RegistroNoEncontradoException {
        Producto p = Datos.inventario.buscarProducto(cambios.getCodigo());
        Categoria categoria = buscarCategoria(cambios.getCategoria().getNombre());
        // si cambia de categoría se pasa a la lista de la nueva
        if (!p.getCategoria().equals(categoria)) {
            Datos.inventario.eliminarProducto(p);
            p.setCategoria(categoria);
            Datos.inventario.agregarProducto(p);
        }
        // se copian los cambios al producto que está en memoria y después se guarda en la base de datos
        p.setNombre(cambios.getNombre());
        p.setValorCompra(cambios.getValorCompra());
        p.setValorVenta(cambios.getValorVenta());
        p.setExistencias(cambios.getExistencias());
        p.setStockMinimo(cambios.getStockMinimo());
        p.setActivo(cambios.isActivo());
        ProductoBD.actualizar(p);
        return "Producto actualizado correctamente.";
    }

    // permite eliminar un producto según el código, si ya aparece en facturas no se borra, se desactiva para no perder el historial
    public static String eliminarProducto(String codigo) throws SQLException, RegistroNoEncontradoException {
        Producto p = Datos.inventario.buscarProducto(codigo);
        if (Datos.facturas.productoEnFacturas(p)) {
            p.setActivo(false);
            ProductoBD.actualizar(p);
            return "El producto ya aparece en facturas, se desactivó para que no se pueda vender.";
        }
        // si no está en ninguna factura se borra del inventario en memoria y de la base de datos
        Datos.inventario.eliminarProducto(p);
        ProductoBD.eliminar(codigo);
        return "Producto eliminado correctamente.";
    }

    // suma o resta la cantidad a las existencias, nunca las deja en negativo
    public static String ajustarStock(String codigo, int cantidad, String motivo, String usuario)
            throws SQLException, RegistroNoEncontradoException {
        Producto p = Datos.inventario.buscarProducto(codigo);
        int nuevas = p.getExistencias() + cantidad;
        if (nuevas < 0) {
            throw new IllegalArgumentException("El ajuste dejaría las existencias en negativo.");
        }
        p.setExistencias(nuevas);
        ProductoBD.registrarAjuste(p, cantidad, motivo, usuario);
        return "Existencias actualizadas: " + nuevas + " unidades.";
    }

    // la factura de la caja trae copias de los objetos, aquí se arma otra con los objetos del servidor
    // al agregar cada línea se revisa el stock real, si otra caja ya vendió las unidades salta la excepción
    public static Factura emitirFactura(Factura deCaja) throws SQLException, RegistroNoEncontradoException,
            StockInsuficienteException {
        if (deCaja.getCliente() == null || deCaja.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un cliente y agregar al menos un producto.");
        }
        Factura f = new Factura(Datos.usuarios.buscar(deCaja.getVendedor().getNombreUsuario()));
        f.setCliente(Datos.clientes.buscarPorIdentificacion(deCaja.getCliente().getIdentificacion()));
        f.setMetodoPago(deCaja.getMetodoPago());
        f.setPorcentajeDescuento(deCaja.getPorcentajeDescuento());
        for (DetalleFactura d : deCaja.getDetalles()) {
            f.agregarDetalle(Datos.inventario.buscarProducto(d.getProducto().getCodigo()), d.getCantidad());
        }
        // el registro valida, descuenta las existencias y le da el número consecutivo
        Datos.facturas.emitir(f);
        FacturaBD.insertar(f);
        return f;
    }

    // permite anular una factura según el número, primero se anula en memoria y se devuelven las existencias de los productos,
    // después se guarda en la base de datos el nuevo estado de la factura y las existencias
    public static String anularFactura(int numero) throws SQLException, RegistroNoEncontradoException {
        Datos.facturas.anular(numero);
        FacturaBD.anular(Datos.facturas.buscar(numero));
        return "Factura anulada, las existencias volvieron al inventario.";
    }}