package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// hilo del servidor que atiende a una caja mientras tenga la sesión abierta
// el servidor crea uno por cada caja que se conecta, así atiende a varias al mismo tiempo
public class HiloCliente implements Runnable {

    // tipos de petición que puede enviar la caja
    public static final String INICIAR_SESION = "INICIAR_SESION";
    public static final String PEDIR_DATOS = "PEDIR_DATOS";
    public static final String LISTAR_USUARIOS = "LISTAR_USUARIOS";
    public static final String AGREGAR_USUARIO = "AGREGAR_USUARIO";
    public static final String ACTUALIZAR_USUARIO = "ACTUALIZAR_USUARIO";
    public static final String ELIMINAR_USUARIO = "ELIMINAR_USUARIO";
    public static final String AGREGAR_CLIENTE = "AGREGAR_CLIENTE";
    public static final String ACTUALIZAR_CLIENTE = "ACTUALIZAR_CLIENTE";
    public static final String ELIMINAR_CLIENTE = "ELIMINAR_CLIENTE";
    public static final String AGREGAR_CATEGORIA = "AGREGAR_CATEGORIA";
    public static final String ACTUALIZAR_CATEGORIA = "ACTUALIZAR_CATEGORIA";
    public static final String ELIMINAR_CATEGORIA = "ELIMINAR_CATEGORIA";
    public static final String AGREGAR_PRODUCTO = "AGREGAR_PRODUCTO";
    public static final String ACTUALIZAR_PRODUCTO = "ACTUALIZAR_PRODUCTO";
    public static final String ELIMINAR_PRODUCTO = "ELIMINAR_PRODUCTO";
    public static final String AJUSTAR_STOCK = "AJUSTAR_STOCK";
    public static final String EMITIR_FACTURA = "EMITIR_FACTURA";
    public static final String ANULAR_FACTURA = "ANULAR_FACTURA";

    private Socket socket;
    private int id;
    private VentanaServidor ventana;
    // usuario que inició sesión en esta caja, null mientras no haya entrado
    private Usuario usuario;
    private String nombreHilo = "";
    private String horaConexion;

    // constructor que recibe el socket de la caja, su número y la ventana del servidor para escribir en la bitácora
    public HiloCliente(Socket socket, int id, VentanaServidor ventana) {
        this.socket = socket;
        this.id = id;
        this.ventana = ventana;
        // guarda la hora en que se conectó la caja con formato de horas, minutos y segundos
        this.horaConexion = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Override
    public void run() {
        nombreHilo = Thread.currentThread().getName();
        ventana.agregarConexion(this);
        // primero se crea la salida, si no la caja y el servidor se quedan esperando
        try (Socket s = socket;
             ObjectOutputStream salida = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(s.getInputStream())) {
            // se repite hasta que la caja cierre la sesión o se pierda la conexión
            while (true) {
                // la caja siempre envía el tipo de petición y después un objeto con los datos
                String peticion = entrada.readUTF();
                Object datos = entrada.readObject();
                // solo un hilo a la vez puede tocar los datos, así dos cajas no venden la misma unidad
                synchronized (GestorServidor.class) {
                    atender(peticion, datos, salida);
                }
            }
        } catch (EOFException e) {
            // la caja cerró la conexión de forma normal
        } catch (IOException | ClassNotFoundException e) {
            if (!socket.isClosed()) {
                ventana.registrar(this, "CONEXION", "Error: " + e.getMessage());
            }
        }
        ventana.quitarConexion(this);
    }

    //ejecucion de las acciones del cliente 
    // hace lo que pide la caja y le contesta: primero true o false y después la respuesta
    // si algo falla la respuesta es el mensaje del error
    private void atender(String peticion, Object datos, ObjectOutputStream salida) throws IOException {
        boolean correcto = true;
        Object respuesta;
        try {
            switch (peticion) {
                case INICIAR_SESION:
                    String[] credenciales = (String[]) datos;
                    usuario = GestorServidor.iniciarSesion(credenciales[0], credenciales[1]);
                    ventana.actualizarConexion(this);
                    respuesta = usuario;
                    break;
                case PEDIR_DATOS:
                    respuesta = GestorServidor.datosParaCaja();
                    break;
                case LISTAR_USUARIOS:
                    respuesta = GestorServidor.listarUsuarios();
                    break;
                case AGREGAR_USUARIO:
                    respuesta = GestorServidor.agregarUsuario((Usuario) datos);
                    break;
                case ACTUALIZAR_USUARIO:
                    respuesta = GestorServidor.actualizarUsuario((Usuario) datos);
                    break;
                case ELIMINAR_USUARIO:
                    respuesta = GestorServidor.eliminarUsuario((String) datos, usuario);
                    break;
                case AGREGAR_CLIENTE:
                    respuesta = GestorServidor.agregarCliente((Cliente) datos);
                    break;
                case ACTUALIZAR_CLIENTE:
                    respuesta = GestorServidor.actualizarCliente((Cliente) datos);
                    break;
                case ELIMINAR_CLIENTE:
                    respuesta = GestorServidor.eliminarCliente((Integer) datos);
                    break;
                case AGREGAR_CATEGORIA:
                    respuesta = GestorServidor.agregarCategoria((Categoria) datos);
                    break;
                case ACTUALIZAR_CATEGORIA:
                    respuesta = GestorServidor.actualizarCategoria((Categoria) datos);
                    break;
                case ELIMINAR_CATEGORIA:
                    respuesta = GestorServidor.eliminarCategoria((String) datos);
                    break;
                case AGREGAR_PRODUCTO:
                    respuesta = GestorServidor.agregarProducto((Producto) datos);
                    break;
                case ACTUALIZAR_PRODUCTO:
                    respuesta = GestorServidor.actualizarProducto((Producto) datos);
                    break;
                case ELIMINAR_PRODUCTO:
                    respuesta = GestorServidor.eliminarProducto((String) datos);
                    break;
                case AJUSTAR_STOCK:
                    // llega el código, la cantidad y el motivo en un arreglo
                    Object[] ajuste = (Object[]) datos;
                    respuesta = GestorServidor.ajustarStock((String) ajuste[0], (Integer) ajuste[1], (String) ajuste[2],
                            usuario.getNombreUsuario());
                    break;
                case EMITIR_FACTURA:
                    Factura emitida = GestorServidor.emitirFactura((Factura) datos);
                    respuesta = emitida;
                    peticion += " " + emitida.getNumeroFormateado();
                    break;
                case ANULAR_FACTURA:
                    respuesta = GestorServidor.anularFactura((Integer) datos);
                    break;
                default:
                    throw new IllegalArgumentException("Petición no válida.");
            }
        } catch (SQLException e) {
            correcto = false;
            respuesta = "Error en la base de datos: " + e.getMessage();
            // se vuelve a leer todo de la base de datos para que la memoria quede igual que las tablas
            recargarDatos();
        } catch (Exception e) {
            // errores de validación: stock insuficiente, datos repetidos, credenciales, etc.
            correcto = false;
            respuesta = e.getMessage();
        }
        // reset para que se envíe el objeto actualizado 
        salida.reset();
        salida.writeBoolean(correcto);
        salida.writeObject(respuesta);
        salida.flush();
        ventana.registrar(this, peticion, correcto ? "OK" : (String) respuesta);
    }

    // permite volver a cargar los datos desde MySQL cuando falló un cambio en la base de datos,
    //// así las listas que el servidor tiene en memoria quedan con los mismos datos que hay en la base de datos
    private void recargarDatos() {
        try {
            GestorServidor.cargarDatos();
        } catch (SQLException | RegistroNoEncontradoException e) {
            // si tampoco se pudo recargar, solo se anota el error en la bitácora del servidor
            ventana.registrar(this, "RECARGAR DATOS", "Error: " + e.getMessage());
        }
    }
    
    // cierra la conexión, se usa cuando se detiene el servidor
    public void cerrar() {
        try {
            socket.close();
        } catch (IOException e) {
            // ya estaba cerrado
        } }

    // Getters que usa la ventana del servidor
    public int getId() {
        return id;
    }

    public String getNombreHilo() {
        return nombreHilo;
    }

    public String getEquipo() {
        return socket.getInetAddress().getHostAddress();
    }

    public String getNombreUsuario() {
        return usuario == null ? "(sin iniciar sesión)" : usuario.getNombreUsuario();
    }

    public String getHoraConexion() {
        return horaConexion;
    }
}
