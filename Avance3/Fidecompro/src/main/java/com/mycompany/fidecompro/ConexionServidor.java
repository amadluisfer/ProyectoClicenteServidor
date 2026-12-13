package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.awt.Window;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.JOptionPane;

// lado de la caja: mantiene la conexión con el servidor por sockets mientras la sesión está abierta
// todas las ventanas le piden los datos y le envían los cambios al servidor por medio de esta clase
public class ConexionServidor {

    private static final int PUERTO = 5000;
    // dirección del servidor, se escoge al abrir la caja (localhost si está en la misma computadora)
    private static String host = "localhost";

    // socket y flujos de la caja, son static porque toda la caja usa la misma conexión con el servidor
    private static Socket socket;
    private static ObjectOutputStream salida;
    private static ObjectInputStream entrada;

    // permite guardar la IP del servidor que se escribe al abrir la caja
    public static void setHost(String nuevoHost) {
        host = nuevoHost;
    }

    // permite obtener la IP del servidor, se usa en el login para mostrarla cuando no se pudo conectar
    public static String getHost() {
        return host;
    }

    // abre la conexión si todavía no está abierta
    public static void conectar() throws IOException {
        // si ya hay un socket abierto se sigue usando el mismo, no se abre otro
        if (socket != null && !socket.isClosed()) {
            return;
        }
        // se conecta al servidor con la IP que se escribió al abrir la caja y el puerto 5000
        socket = new Socket(host, PUERTO);
        // primero se crea la salida y se hace flush, si se crea primero la entrada la caja
        // y el servidor se quedan esperando uno al otro
        salida = new ObjectOutputStream(socket.getOutputStream());
        salida.flush();
        entrada = new ObjectInputStream(socket.getInputStream());
    }
    
    // cierra la conexión, se usa al cerrar sesión
    public static void desconectar() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            // si da error al cerrar es porque la conexión con el servidor ya se había perdido,
            // no se muestra nada porque iual se está cerrando la sesión
        }
        // se deja en null para que la próxima vez que se inicie sesión se abra una conexión nueva
        socket = null;
    }
    
    
    // envía la petición con sus datos y espera la respuesta del servidor
    // si el servidor contesta false se lanza *IllegalArgumentException* con su mensaje, así las ventanas lo muestran
    // es synchronized para que dos ventanas no envíen al mismo tiempo por el mismo socket
    public static synchronized Object enviar(String peticion, Object datos) {
        // si ya se había perdido la conexión no se vuelve a avisar
        if (socket == null) {
            throw new ConexionPerdidaException("No hay conexión con el servidor.");
        }
        try {
            // reset para que se envíe el objeto con los cambios y no una referencia al ya enviado
            salida.reset();
            salida.writeUTF(peticion);
            salida.writeObject(datos);
            salida.flush();
            // el servidor contesta primero si se pudo y después el objeto o el mensaje
            boolean correcto = entrada.readBoolean();
            Object respuesta = entrada.readObject();
            if (!correcto) {
                throw new IllegalArgumentException((String) respuesta);
            }
            return respuesta;
        } catch (IOException | ClassNotFoundException e) {
            // cae aquí si el servidor se apagó o se cayó la red
            perderConexion();
            throw new ConexionPerdidaException("Se perdió la conexión con el servidor.");
        }
    }
    
    // avisa al usuario, cierra todas las ventanas y vuelve al inicio de sesión
    private static void perderConexion() {
        desconectar();
        JOptionPane.showMessageDialog(null, "Se perdió la conexión con el servidor.", "Fidecompro", JOptionPane.ERROR_MESSAGE);
        for (Window w : Window.getWindows()) {
            w.dispose();
        }
        new VentanaLogin().setVisible(true);
    }

    // el servidor revisa usuario y contraseña, si están mal se lanza la excepción propia
    public static Usuario iniciarSesion(String nombreUsuario, String contrasena) throws CredencialesInvalidasException {
        try {
            return (Usuario) enviar(HiloCliente.INICIAR_SESION, new String[]{nombreUsuario, contrasena});
        } catch (IllegalArgumentException e) {
            throw new CredencialesInvalidasException(e.getMessage());
        }
    }

    // pide los clientes, el inventario y las facturas y los deja en Datos para que las ventanas los usen
    public static void actualizarDatos() {
        Object[] datos = (Object[]) enviar(HiloCliente.PEDIR_DATOS, null);
        Datos.clientes = (RegistroClientes) datos[0];
        Datos.inventario = (Inventario) datos[1];
        Datos.facturas = (RegistroFacturas) datos[2];
    }

    // el SuppressWarnings quita la advertencia al convertir lo que llega a una lista de usuarios
    @SuppressWarnings("unchecked")
    public static ArrayList<Usuario> listarUsuarios() {
        return (ArrayList<Usuario>) enviar(HiloCliente.LISTAR_USUARIOS, null);
    }

    // el servidor revisa el stock real, numera la factura y devuelve la factura ya emitida
    public static Factura emitirFactura(Factura factura) {
        return (Factura) enviar(HiloCliente.EMITIR_FACTURA, factura);
    }

    // los demás cambios devuelven el mensaje que contesta el servidor
    public static String enviarCambio(String peticion, Object datos) {
        return (String) enviar(peticion, datos);
    }
}
