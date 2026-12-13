package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// ventana del servidor: lo inicia y lo detiene, muestra las cajas conectadas y la bitácora de operaciones
// el servidor es el único que se conecta a la base de datos MySQL
public class VentanaServidor extends JFrame {

    private static final int PUERTO = 5000;

    private ServerSocket servidor;
    // grupo de hilos, cada caja que se conecta se atiende en uno de ellos
    private ExecutorService hilos;
    private int contadorCajas = 0;
    // lista de los hilos que están atendiendo cajas, para poder cerrarlos al detener
    private List<HiloCliente> conexiones = new ArrayList<>();

    private JLabel lblEstado;
    private JButton btnIniciar;
    private JButton btnDetener;
    private DefaultTableModel modeloConexiones;
    private DefaultTableModel modeloBitacora;

    public VentanaServidor() {
        setTitle("Fidecompro · Servidor");
        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setResizable(false);
        iniciarComponentes();
        // el servidor se inicia apenas se abre la ventana
        iniciarServidor();
    }

      // permite crear y acomodar los componentes de la ventana del servidor
    private void iniciarComponentes() {
        // título de la ventana con el puerto en el que escucha el servidor
        JLabel lblTitulo = new JLabel("Servidor Fidecompro · puerto " + PUERTO);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setBounds(20, 10, 400, 30);
        add(lblTitulo);

        // etiqueta que muestra si el servidor está en ejecución o detenido
        lblEstado = new JLabel("Detenido");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblEstado.setBounds(430, 12, 200, 25);
        add(lblEstado);

        // botones para iniciar y detener el servidor, detener empieza desactivado porque el servidor aún no está corriendo
        btnIniciar = new JButton("Iniciar");
        btnIniciar.setBounds(640, 10, 110, 30);
        add(btnIniciar);
        btnDetener = new JButton("Detener");
        btnDetener.setBounds(760, 10, 110, 30);
        btnDetener.setEnabled(false);
        add(btnDetener);

        // tabla de las cajas conectadas
        JPanel pConexiones = new JPanel(null);
        pConexiones.setBorder(BorderFactory.createTitledBorder("Cajas conectadas"));
        pConexiones.setBounds(15, 50, 860, 190);
        add(pConexiones);
        // modelo de la tabla con sus columnas, se sobrescribe isCellEditable para que no se puedan editar las celdas
        modeloConexiones = new DefaultTableModel(new String[]{"Caja", "Hilo", "Equipo", "Usuario", "Conectado desde"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }
        };
        // la tabla va dentro de un scroll para poder bajar cuando hay muchas cajas
        JScrollPane scrollConexiones = new JScrollPane(new JTable(modeloConexiones));
        scrollConexiones.setBounds(10, 20, 840, 160);
        pConexiones.add(scrollConexiones);
        
        // bitácora con una fila por cada operación que atiende el servidor
        JPanel pBitacora = new JPanel(null);
        pBitacora.setBorder(BorderFactory.createTitledBorder("Bitácora de operaciones"));
        pBitacora.setBounds(15, 245, 860, 325);
        add(pBitacora);
        modeloBitacora = new DefaultTableModel(new String[]{"Hora", "Caja", "Hilo", "Operación", "Resultado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }
        };
        JTable tablaBitacora = new JTable(modeloBitacora);
        tablaBitacora.getColumnModel().getColumn(3).setPreferredWidth(200);
        tablaBitacora.getColumnModel().getColumn(4).setPreferredWidth(300);
        JScrollPane scrollBitacora = new JScrollPane(tablaBitacora);
        scrollBitacora.setBounds(10, 20, 840, 295);
        pBitacora.add(scrollBitacora);

        btnIniciar.addActionListener(e -> iniciarServidor());
        btnDetener.addActionListener(e -> detenerServidor());
    }

    // primero revisa la base de datos y carga los datos, si falla el servidor no se inicia
    // después abre el puerto y arranca un hilo que se queda esperando cajas
    private void iniciarServidor() {
        try {
            // crea la base de datos si no existe y carga en memoria todo lo que está en MySQL
            ConexionBD.crearBaseDatos();
            GestorServidor.cargarDatos();
        } catch (SQLException | IOException | RegistroNoEncontradoException e) {
            // si algo falla se anota en la bitácora y se avisa, el servidor no arranca
            registrar(null, "INICIAR", "Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "No se pudo conectar con la base de datos.", "Servidor", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            // abre el puerto donde se van a conectar las cajas deventas
            servidor = new ServerSocket(PUERTO);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir el puerto " + PUERTO + ": " + e.getMessage(),
                    "Servidor", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // pool de hilos - cada caja que se conecta se atiende en un hilo propio
        hilos = Executors.newCachedThreadPool();
        
     
        new Thread(() -> escucharCajas()).start();
        // cambia el estado en la ventana y activa solo el botón de detener
        lblEstado.setText("En ejecución");
        lblEstado.setForeground(new Color(30, 130, 60));
        btnIniciar.setEnabled(false);
        btnDetener.setEnabled(true);
        registrar(null, "INICIAR", "OK - conectado a MySQL y esperando cajas");
    }

    // espera una caja, le crea su HiloCliente y vuelve a esperar
    private void escucharCajas() {
        while (!servidor.isClosed()) {
            try {
                Socket socket = servidor.accept();
                hilos.submit(new HiloCliente(socket, ++contadorCajas, this));
            } catch (IOException e) {
                // al detener el servidor el accept() lanza la excepción y se sale del ciclo
            }
        }
    }

    // pide confirmación, cierra el puerto y las conexiones de las cajas
    private void detenerServidor() {
        int r = JOptionPane.showConfirmDialog(this, "¿Desea detener el servidor? Las cajas conectadas perderán la conexión.", //aviso
                "Detener servidor", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            servidor.close();
        } catch (IOException e) {
            // ya estaba cerrado
        }
        synchronized (conexiones) {
            for (HiloCliente h : conexiones) {
                h.cerrar();
            }
        }
        hilos.shutdown();
        lblEstado.setText("Detenido");
        lblEstado.setForeground(Color.BLACK);
        btnIniciar.setEnabled(true);
        btnDetener.setEnabled(false);
        registrar(null, "DETENER", "OK");
    }

    // estos métodos los llaman los hilos de las cajas
    // por eso las tablas se cambian con invokeLater, dentro del hilo de Swing
    public void agregarConexion(HiloCliente h) {
        synchronized (conexiones) {
            conexiones.add(h);
        }
        SwingUtilities.invokeLater(() -> modeloConexiones.addRow(new Object[]{h.getId(), h.getNombreHilo(),
            h.getEquipo(), h.getNombreUsuario(), h.getHoraConexion()}));
        registrar(h, "CONECTAR", "OK");
    }

    // cuando la caja inicia sesión se pone el usuario en su fila
    public void actualizarConexion(HiloCliente h) {
        SwingUtilities.invokeLater(() -> {
            int fila = buscarFila(h);
            if (fila >= 0) {
                modeloConexiones.setValueAt(h.getNombreUsuario(), fila, 3);
            }
        });
    }

    // permite quitar de la lista y de la tabla la caja que se desconectó
    public void quitarConexion(HiloCliente h) {
        // synchronized para que dos hilos no modifiquen la lista de conexiones al mismo tiempo
        synchronized (conexiones) {
            conexiones.remove(h);
        }
        // la tabla se actualiza en el hilo de Swing porque este método lo llama el hilo de la caja
        SwingUtilities.invokeLater(() -> {
            int fila = buscarFila(h);
            if (fila >= 0) {
                modeloConexiones.removeRow(fila);
            }
        });
        registrar(h, "DESCONECTAR", "OK");
    }
    

    // busca la fila de la caja según su número
    private int buscarFila(HiloCliente h) {
        for (int i = 0; i < modeloConexiones.getRowCount(); i++) {
            if ((int) modeloConexiones.getValueAt(i, 0) == h.getId()) {
                return i;
            }
        }
        return -1;
    }

    // agrega una fila a la bitácora con la hora, la caja, el hilo, la operación y el resultado
    public void registrar(HiloCliente h, String operacion, String resultado) {
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        Object caja = h == null ? "-" : h.getId();
        String hilo = h == null ? Thread.currentThread().getName() : h.getNombreHilo();
        SwingUtilities.invokeLater(() -> modeloBitacora.addRow(new Object[]{hora, caja, hilo, operacion, resultado}));
    }
}
