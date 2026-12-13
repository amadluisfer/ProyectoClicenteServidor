package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.awt.Color;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// hereda de JFrame, ventana del administrador para crear, editar y eliminar los usuarios del sistema
public class VentanaUsuarios extends JFrame {

    // usuario que inició sesión y el que se escogió en la tabla
    private Usuario usuario;
    private Usuario seleccionado;
    // lista de usuarios que se está mostrando en la tabla
    private List<Usuario> listaActual;

    // componentes del formulario
    private JTextField txtNombre, txtIdentificacion, txtTelefono, txtCorreo, txtUsuario;
    private JPasswordField txtContrasena, txtConfirmar;
    private JComboBox<Rol> cmbRol;
    private JCheckBox chkActivo;
    private DefaultTableModel modelo;
    private JTable tabla;
    private JLabel lblEstado;

    // constructor, recibe el usuario que inició sesión
    public VentanaUsuarios(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Fidecompro · Usuarios del sistema");
        setSize(940, 620);
        setLocationRelativeTo(null); // permite centrar la ventana en la pantalla del usuario
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // al cerrar solo se cierra esta ventana, no el programa
        setLayout(null);
        setResizable(false);
        iniciarComponentes();
        // al abrir pide los usuarios al servidor y llena la tabla
        actualizarLista();
    }
    
    
    
    // formulario arriba y la tabla de usuarios abajo
    private void iniciarComponentes() {
        // panel con borde y título donde va el formulario
        JPanel datos = new JPanel(null);
        datos.setBorder(BorderFactory.createTitledBorder("Datos del usuario"));
        datos.setBounds(12, 10, 905, 240);
        add(datos);

        //Componentes del formulario
        datos.add(etiqueta("Nombre completo:", 20, 30));
        txtNombre = campo(150, 30, datos);
        datos.add(etiqueta("Cédula:", 470, 30));
        txtIdentificacion = campo(590, 30, datos);
        datos.add(etiqueta("Teléfono:", 20, 65));
        txtTelefono = campo(150, 65, datos);
        datos.add(etiqueta("Correo:", 470, 65));
        txtCorreo = campo(590, 65, datos);
        datos.add(etiqueta("Usuario:", 20, 100));
        txtUsuario = campo(150, 100, datos);
        datos.add(etiqueta("Rol:", 470, 100));
        // el combo se llena con los valores del enum Rol
        cmbRol = new JComboBox<>(Rol.values());
        cmbRol.setBounds(590, 100, 290, 25);
        datos.add(cmbRol);
        datos.add(etiqueta("Contraseña:", 20, 135));
        // JPasswordField para que la contraseña no se vea al escribirla
        txtContrasena = new JPasswordField();
        txtContrasena.setBounds(150, 135, 290, 25);
        datos.add(txtContrasena);
        datos.add(etiqueta("Confirmar:", 470, 135));
        txtConfirmar = new JPasswordField();
        txtConfirmar.setBounds(590, 135, 290, 25);
        datos.add(txtConfirmar);
        chkActivo = new JCheckBox("Activo (puede iniciar sesión)", true);
        chkActivo.setBounds(20, 165, 300, 25);
        datos.add(chkActivo);
            // texto para el administrador, al editar un usuario si deja la contraseña vacía se queda la que tenía
        JLabel ayuda = new JLabel("Al editar, deje la contraseña vacía para no cambiarla.");
        ayuda.setBounds(470, 165, 400, 25);
        datos.add(ayuda);

        // botones del CRUD
        JButton btnNuevo = boton("Nuevo", 25, 200, datos);
        JButton btnGuardar = boton("Guardar", 135, 200, datos);
        JButton btnEliminar = boton("Eliminar", 245, 200, datos);
        btnEliminar.setBackground(new Color(230, 80, 70));
        btnEliminar.setForeground(Color.WHITE);
        JButton btnActualizar = boton("Actualizar lista", 355, 200, datos);
        btnActualizar.setSize(140, 28);

        // tabla de usuarios, las celdas no se pueden editar
        modelo = new DefaultTableModel(new String[]{"Usuario", "Nombre", "Cédula", "Teléfono", "Rol", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(12, 260, 905, 280);
        add(scroll);

        // barra de abajo donde se muestran los mensajes
        lblEstado = new JLabel();
        lblEstado.setOpaque(true);
        lblEstado.setBackground(new Color(225, 230, 240));
        lblEstado.setBounds(0, 555, 940, 25);
        add(lblEstado);

        // acciones de los botones
        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnActualizar.addActionListener(e -> actualizarLista());
        // al escoger una fila de la tabla se cargan los datos de ese usuario en el formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                cargarFormulario(listaActual.get(tabla.getSelectedRow()));
            }
        });
    }
    
    // métodos de ayuda para crear los componentes del formulario sin repetir tanto código

    // crea una etiqueta con el texto y la posición que recibe
    private JLabel etiqueta(String texto, int x, int y) {
        JLabel l = new JLabel(texto);
        l.setBounds(x, y, 130, 25);
        return l;
    }

    // crea un campo de texto en la posición que recibe y lo agrega al panel
    private JTextField campo(int x, int y, JPanel panel) {
        JTextField t = new JTextField();
        t.setBounds(x, y, 290, 25);
        panel.add(t);
        return t;
    }

    // crea un botón con el texto y la posición que recibe y lo agrega al panel
    private JButton boton(String texto, int x, int y, JPanel panel) {
        JButton b = new JButton(texto);
        b.setBounds(x, y, 100, 28);
        panel.add(b);
        return b;
    }
  
    
    // pide los usuarios al servidor y llena la tabla
    private void actualizarLista() {
        listaActual = ConexionServidor.listarUsuarios();
        modelo.setRowCount(0);
        for (Usuario u : listaActual) {
            modelo.addRow(new Object[]{u.getNombreUsuario(), u.getNombre(), u.getIdentificacion(), u.getTelefono(),
                u.getRol(), u.isActivo() ? "Activo" : "Inactivo"});
        }
        lblEstado.setText(" " + listaActual.size() + " usuarios registrados");
    }
    // pone en el formulario los datos del usuario escogido en la tabla para poder editarlo
    private void cargarFormulario(Usuario u) {
        seleccionado = u;
        txtNombre.setText(u.getNombre());
        txtIdentificacion.setText(u.getIdentificacion());
        txtTelefono.setText(u.getTelefono());
        txtCorreo.setText(u.getCorreo());
        txtUsuario.setText(u.getNombreUsuario());
        cmbRol.setSelectedItem(u.getRol());
        chkActivo.setSelected(u.isActivo());
        // la contraseña no se muestra porque está cifrada
        txtContrasena.setText("");
        txtConfirmar.setText("");
        // el nombre de usuario y la cédula no se cambian al editar
        txtUsuario.setEditable(false);
        txtIdentificacion.setEditable(false);
    }

    // deja el formulario en blanco para crear un usuario nuevo
    private void limpiar() {
        seleccionado = null;
        // recorre todos los campos, los deja vacíos y les quita el color rojo
        for (JTextField t : new JTextField[]{txtNombre, txtIdentificacion, txtTelefono, txtCorreo, txtUsuario, txtContrasena, txtConfirmar}) {
            t.setText("");
            t.setBackground(Color.WHITE);
        } txtUsuario.setEditable(true);
        txtIdentificacion.setEditable(true);
        cmbRol.setSelectedIndex(0);
        chkActivo.setSelected(true);
        tabla.clearSelection();
    }

    // valida los datos y crea el usuario nuevo o guarda los cambios del seleccionado
    private void guardar() {
        Color rojo = new Color(255, 220, 220);
        for (JTextField t : new JTextField[]{txtNombre, txtIdentificacion, txtUsuario, txtContrasena}) {
            t.setBackground(Color.WHITE);
        }
        String nombre = txtNombre.getText().trim();
        String identificacion = txtIdentificacion.getText().trim();
        String nombreUsuario = txtUsuario.getText().trim();
        String clave = new String(txtContrasena.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());
        if (nombre.isEmpty() || identificacion.isEmpty() || nombreUsuario.isEmpty()) {
            txtNombre.setBackground(nombre.isEmpty() ? rojo : Color.WHITE);
            txtIdentificacion.setBackground(identificacion.isEmpty() ? rojo : Color.WHITE);
            txtUsuario.setBackground(nombreUsuario.isEmpty() ? rojo : Color.WHITE);
            JOptionPane.showMessageDialog(this, "Debe completar los campos obligatorios.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // al crear la contraseña es obligatoria, al editar solo se revisa si se escribió una nueva
        if (seleccionado == null || !clave.isEmpty()) {
            if (clave.length() < 8 || !clave.equals(confirmar)) {
                txtContrasena.setBackground(rojo);
                JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 8 caracteres y coincidir con la confirmación.",
                        "Datos inválidos", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        try {
            String mensaje;
            // si no hay usuario escogido en la tabla se crea uno nuevo y se envía al servidor
            if (seleccionado == null) {
                Usuario nuevo = new Usuario(nombre, txtTelefono.getText().trim(), txtCorreo.getText().trim(), identificacion,
                        nombreUsuario, clave, (Rol) cmbRol.getSelectedItem());
                nuevo.setActivo(chkActivo.isSelected());
                mensaje = ConexionServidor.enviarCambio(HiloCliente.AGREGAR_USUARIO, nuevo);
            } else {
                // si hay uno escogido se le ponen los cambios y se envía al servidor para actualizarlo
                seleccionado.setNombre(nombre);
                seleccionado.setTelefono(txtTelefono.getText().trim());
                seleccionado.setCorreo(txtCorreo.getText().trim());
                seleccionado.setRol((Rol) cmbRol.getSelectedItem());
                seleccionado.setActivo(chkActivo.isSelected());
                if (!clave.isEmpty()) {
                    seleccionado.setContrasena(clave);
                }
                mensaje = ConexionServidor.enviarCambio(HiloCliente.ACTUALIZAR_USUARIO, seleccionado);
            }
            // muestra lo que contestó el servidor y recarga la tabla
            JOptionPane.showMessageDialog(this, mensaje);
            limpiar();
            actualizarLista();
        } catch (IllegalArgumentException ex) {
            // si el servidor dice que el usuario o la cédula ya existen se marca el campo
            if (ex.getMessage().startsWith("El nombre de usuario")) {
                txtUsuario.setBackground(rojo);
            } else if (ex.getMessage().startsWith("Ya existe")) {
                txtIdentificacion.setBackground(rojo);
            }
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    // si el usuario ya emitió facturas el servidor lo desactiva en vez de borrarlo
    private void eliminar() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Desea eliminar el usuario " + seleccionado.getNombreUsuario() + "?",
                "Eliminar usuario", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            JOptionPane.showMessageDialog(this, ConexionServidor.enviarCambio(HiloCliente.ELIMINAR_USUARIO, seleccionado.getNombreUsuario()));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Fidecompro", JOptionPane.WARNING_MESSAGE);
        }
        limpiar();
        actualizarLista();
    }
}
