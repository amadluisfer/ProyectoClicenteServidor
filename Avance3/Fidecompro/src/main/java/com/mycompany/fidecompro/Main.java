package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// clase principal, permite escoger si se abre el servidor o una caja (cliente)
// primero se abre una vez como servidor y después las cajas que se quieran
public class Main {

    public static void main(String[] args) {
        // cuando se pierde la conexión ya se le avisó al usuario, por eso esa excepción no se imprime
        Thread.setDefaultUncaughtExceptionHandler((hilo, e) -> {
            if (!(e instanceof ConexionPerdidaException)) {
                e.printStackTrace();
            }
        });
        SwingUtilities.invokeLater(() -> {
            String[] opciones = {"Servidor", "Caja (cliente)"};
            int opcion = JOptionPane.showOptionDialog(null, "¿Qué desea abrir?", "Fidecompro",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[1]);
            if (opcion == 0) {
                new VentanaServidor().setVisible(true);
            } else if (opcion == 1) {
                // si el servidor está en otra computadora se escribe su IP
                String host = JOptionPane.showInputDialog(null, "Dirección del servidor:", "localhost");
                if (host == null) {
                    return;
                }
                if (!host.trim().isEmpty()) {
                    ConexionServidor.setHost(host.trim());
                }
                // la caja empieza en el inicio de sesión
                new VentanaLogin().setVisible(true);
            }
        });
    }
}
