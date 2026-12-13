package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

// hereda de JDialog, ventana para registrar entradas de mercadería y ajustes de existencias de un producto
// la cantidad puede ser positiva (entra producto) o negativa (sale producto)
public class VentanaAjusteStock extends JDialog {

    private Producto producto;
    private JComboBox<String> cmbMotivo;
    private JTextField txtCantidad;
    private JLabel lblNuevas;

    // el true hace que no se pueda usar la ventana de productos hasta cerrar esta
    public VentanaAjusteStock(JFrame padre, Producto producto) {
        super(padre, "Ajustar stock", true);
        this.producto = producto;
        setSize(430, 300);
        setLocationRelativeTo(padre);
        setLayout(null);
        setResizable(false);
        iniciarComponentes();
    }

       private void iniciarComponentes() {
        // muestra el código y el nombre del producto que se va a ajustar
        JLabel lblProducto = new JLabel(producto.getCodigo() + " - " + producto.getNombre());
        lblProducto.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblProducto.setBounds(20, 15, 390, 25);
        add(lblProducto);

        JLabel lblActuales = new JLabel("Existencias actuales: " + producto.getExistencias() + " unidades");
        lblActuales.setBounds(20, 45, 390, 25);
        add(lblActuales);

        JLabel lblMotivo = new JLabel("Motivo:");
        lblMotivo.setBounds(20, 85, 100, 25);
        add(lblMotivo);
        // lista con tipos ajuste, la primera opción obliga a escoger uno
        cmbMotivo = new JComboBox<>(new String[]{"(seleccione)", "Compra de mercadería", "Devolución de cliente",
            "Merma o daño", "Producto vencido", "Corrección por conteo"});
        cmbMotivo.setBounds(130, 85, 270, 25);
        add(cmbMotivo);

        // la cantidad puede ser positiva para sumar o negativa para restar
        JLabel lblCantidad = new JLabel("Cantidad (+/-):");
        lblCantidad.setBounds(20, 120, 110, 25);
        add(lblCantidad);
        txtCantidad = new JTextField();
        txtCantidad.setBounds(130, 120, 100, 25);
        add(txtCantidad);

        JLabel lblAyuda = new JLabel("Ej: 50 para una compra, -5 para una merma");
        lblAyuda.setBounds(20, 150, 390, 25);
        add(lblAyuda);

        // empieza vacía, aquí se muestra cómo quedarían las existencias
        lblNuevas = new JLabel("");
        lblNuevas.setBounds(20, 175, 390, 25);
        add(lblNuevas);

        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.setBounds(190, 215, 100, 30);
        add(btnAplicar);
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(300, 215, 100, 30);
        add(btnCancelar);

        // al escribir la cantidad y dar Enter se muestra cómo quedarían las existencias
        txtCantidad.addActionListener(e -> mostrarNuevas());
        btnAplicar.addActionListener(e -> aplicar());
        // dispose cierra solo esta ventana sin guardar nada
        btnCancelar.addActionListener(e -> dispose());}
       
    // muestra cuántas unidades quedarían si se aplica la cantidad escrita, todavía no guarda nada
    private void mostrarNuevas() {
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            lblNuevas.setText("Quedarían " + (producto.getExistencias() + cantidad) + " unidades");
        } catch (NumberFormatException e) {
            // cae aquí si lo que se escribió no es un número, entonces no se muestra nada
            lblNuevas.setText("");
        }
    }

    // valida el motivo y la cantidad, pide confirmación y envía el ajuste al servidor
    private void aplicar() {
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cmbMotivo.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Debe indicar el motivo del ajuste.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cantidad == 0) {
            JOptionPane.showMessageDialog(this, "La cantidad no puede ser 0.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Aplicar " + cmbMotivo.getSelectedItem() + " de " + cantidad + " unidades?",
                "Ajustar stock", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            // se envían el código, la cantidad y el motivo, el servidor revisa que no quede en negativo
            Object[] ajuste = {producto.getCodigo(), cantidad, cmbMotivo.getSelectedItem()};
            JOptionPane.showMessageDialog(this, ConexionServidor.enviarCambio(HiloCliente.AJUSTAR_STOCK, ajuste));
            dispose();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Fidecompro", JOptionPane.WARNING_MESSAGE);
        }
    }
}
