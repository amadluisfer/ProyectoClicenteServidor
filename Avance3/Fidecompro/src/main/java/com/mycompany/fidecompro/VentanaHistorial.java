package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// hereda de JFrame, ventana para consultar las facturas por fechas, cliente y estado
// el administrador también puede anular una factura desde aquí. 
public class VentanaHistorial extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Usuario usuario;
    // facturas que se están mostrando en la tabla, sirve para saber cuál se seleccionó
    private List<Factura> listaActual = new ArrayList<>();
    // clientes del combo, en la misma posición que su nombre (la posición 0 es "Todos")
    private List<Cliente> clientesCombo = new ArrayList<>();

    private JTextField txtDesde, txtHasta;
    private JComboBox<String> cmbCliente;
    private JComboBox<Object> cmbEstado;
    private DefaultTableModel modelo;
    private JTable tabla;
    private JLabel lblTotal;

       // constructor, recibe el usuario que inició sesión
    public VentanaHistorial(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Fidecompro · Historial de facturas");
        setSize(1000, 640);
        setLocationRelativeTo(null); // permite centrar la ventana en la pantalla del usuario
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // al cerrar solo se cierra esta ventana, no el programa
        setLayout(null);
        setResizable(false);
        iniciarComponentes();
        // al abrir pide las facturas al servidor y llena la tabla
        consultar();
    }

    // filtros arriba, tabla de facturas en medio y botones abajo
    private void iniciarComponentes() {
        // panel con borde y título donde van los filtros para buscar facturas
        JPanel filtros = new JPanel(null);
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        filtros.setBounds(12, 10, 965, 75);
        add(filtros);

        // por defecto se muestran las facturas del mes actual
        filtros.add(etiqueta("Desde:", 15, 30, 50));
        txtDesde = new JTextField(LocalDate.now().withDayOfMonth(1).format(FORMATO_FECHA));
        txtDesde.setBounds(65, 30, 95, 25);
        filtros.add(txtDesde);
        filtros.add(etiqueta("Hasta:", 175, 30, 50));
        txtHasta = new JTextField(LocalDate.now().format(FORMATO_FECHA));
        txtHasta.setBounds(220, 30, 95, 25);
        filtros.add(txtHasta);

        filtros.add(etiqueta("Cliente:", 335, 30, 60));
        cmbCliente = new JComboBox<>();
        cmbCliente.setBounds(395, 30, 250, 25);
        filtros.add(cmbCliente);

        filtros.add(etiqueta("Estado:", 660, 30, 55));
        cmbEstado = new JComboBox<>(new Object[]{"Todos", EstadoFactura.EMITIDA, EstadoFactura.ANULADA});
        cmbEstado.setBounds(715, 30, 110, 25);
        filtros.add(cmbEstado);

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.setBounds(840, 30, 110, 25);
        filtros.add(btnConsultar);

         // tabla de facturas con sus columnas sobrescribe *isCellEditabl0e* para que las celdas no se puedan editar
        modelo = new DefaultTableModel(new String[]{"Número", "Fecha", "Cliente", "Vendedor", "Total", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }};
                tabla = new JTable(modelo);
        
        tabla.getColumnModel().getColumn(2).setPreferredWidth(250);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(12, 95, 965, 410);
        add(scroll);

        //   muestra cuántas facturas hay y el total vendido de las facturas de la tabla
        lblTotal = new JLabel();
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setBounds(15, 515, 600, 25);
        add(lblTotal);

        // abre la factura escogida en la ventana de vista, desde ahí se puede volver a generar el archivo .txt
        JButton btnVer = new JButton("Ver / regenerar archivo");
        btnVer.setBounds(620, 550, 180, 30);
        add(btnVer);

        //  botón de anular solo aparece para el admin
        JButton btnAnular = new JButton("Anular factura");
        btnAnular.setBounds(810, 550, 165, 30);
        btnAnular.setBackground(new Color(230, 80, 70));
        btnAnular.setForeground(Color.WHITE);
        btnAnular.setVisible(usuario.esAdministrador());
        add(btnAnular);

        btnConsultar.addActionListener(e -> consultar());
        btnVer.addActionListener(e -> verFactura());
        btnAnular.addActionListener(e -> anular());
    }

     // crea una etiqueta con el texto, la posición y el ancho que recibe
    private JLabel etiqueta(String texto, int x, int y, int ancho) {
        JLabel l = new JLabel(texto);
        l.setBounds(x, y, ancho, 25);
        return l;
    }

    // vuelve a llenar el combo de clientes con los que mandó el servidor, sin perder el que estaba 
    private void cargarClientes() {
        int idElegido = cmbCliente.getSelectedIndex() > 0 ? clientesCombo.get(cmbCliente.getSelectedIndex()).getId() : -1;
        cmbCliente.removeAllItems();
        clientesCombo.clear();
        cmbCliente.addItem("Todos");
        clientesCombo.add(null);
        for (Cliente c : Datos.clientes.listar()) {
            cmbCliente.addItem(c.getNombre());
            clientesCombo.add(c);
            if (c.getId() == idElegido) {
                cmbCliente.setSelectedIndex(clientesCombo.size() - 1);
            }
        }
    }

    // pide los datos al servidor, valida las fechas y muestra las facturas que cumplen los filtros
    private void consultar() {
        ConexionServidor.actualizarDatos();
        cargarClientes();
        LocalDate desde, hasta;
        try {
            desde = LocalDate.parse(txtDesde.getText().trim(), FORMATO_FECHA);
            hasta = LocalDate.parse(txtHasta.getText().trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Las fechas deben tener el formato dd/mm/aaaa.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this, "La fecha inicial no puede ser posterior a la final.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente cliente = clientesCombo.get(Math.max(cmbCliente.getSelectedIndex(), 0));
        EstadoFactura estado = cmbEstado.getSelectedItem() instanceof EstadoFactura ? (EstadoFactura) cmbEstado.getSelectedItem() : null;
        listaActual = Datos.facturas.consultar(desde, hasta, cliente, estado);

        modelo.setRowCount(0);
        double total = 0;
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Factura f : listaActual) {
            modelo.addRow(new Object[]{f.getNumeroFormateado(), f.getFecha().format(formatoHora), f.getCliente().getNombre(),
                f.getVendedor().getNombre(), Factura.formatearMonto(f.calcularTotal()), f.getEstado()});
            // el total del periodo solo suma las emitidas
            if (f.getEstado() == EstadoFactura.EMITIDA) {
                total += f.calcularTotal();
            }
        }
        lblTotal.setText(listaActual.size() + " facturas · Total vendido del periodo: " + Factura.formatearMonto(total));
        if (listaActual.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay facturas para los filtros seleccionados.");
        }
    }

    // devuelve la factura seleccionada o null si no hay ninguna
    private Factura seleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una factura de la tabla.");
            return null;
        }
        return listaActual.get(fila);
    }

    // muestra la factura con los precios del momento de la venta y permite guardar el archivo otra vez
    private void verFactura() {
        Factura f = seleccionada();
        if (f != null) {
            new VentanaVistaFactura(this, f).setVisible(true);
        }
    }

    // pide confirmación y el servidor la anula y devuelve las unidades al inventario
    private void anular() {
        Factura f = seleccionada();
        if (f == null) {
            return;
        }
        if (f.getEstado() == EstadoFactura.ANULADA) {
            JOptionPane.showMessageDialog(this, "La factura ya estaba anulada.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Desea anular la factura " + f.getNumeroFormateado() + "?",
                "Anular factura", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            JOptionPane.showMessageDialog(this, ConexionServidor.enviarCambio(HiloCliente.ANULAR_FACTURA, f.getNumero()));
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Fidecompro", JOptionPane.WARNING_MESSAGE);
        }
        consultar();
    }
}
