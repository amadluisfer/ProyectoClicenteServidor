package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// clase que abre la conexión con la base de datos MySQL
// solo la usa el servidor, las cajas nunca se conectan directo a la base de datos
public class ConexionBD {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    // MySQL en la misma computadora del servidor, puerto 3306, base de datos fidecompro
    private static final String URL = "jdbc:mysql://localhost:3306/fidecompro";
    // sin el nombre de la base de datos, para poder crearla si no existe
    private static final String URL_SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String SCRIPT = "fidecompro.sql";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "parrot";

    // devuelve una conexión nueva, cada operación abre la suya y la cierra al terminar
    public static Connection conectar() throws SQLException {
        cargarDriver();
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    // corre el script fidecompro.sql para crear la base de datos y las tablas
    // si la base de datos ya existe no hace nada, así no se pierde lo guardado
    public static void crearBaseDatos() throws SQLException, IOException {
        cargarDriver();
        // se conecta al servidor MySQL sin elegir base de datos, porque todavía puede que no exista
        try (Connection con = DriverManager.getConnection(URL_SERVIDOR, USUARIO, CONTRASENA);
             Statement st = con.createStatement()) {
            // revisa si la base de datos fidecompro ya está creada
            try (ResultSet rs = st.executeQuery("SHOW DATABASES LIKE 'fidecompro'")) {
                if (rs.next()) {
                    return;
                }
            }
            // lee todo el archivo del script como texto
            String script = new String(Files.readAllBytes(Paths.get(SCRIPT)), StandardCharsets.UTF_8);
            // se quitan las líneas de comentario para que no corten las instrucciones
            StringBuilder sql = new StringBuilder();
            for (String linea : script.split("\n")) {
                if (!linea.trim().startsWith("--")) {
                    sql.append(linea).append("\n");
                }
            }
            // cada instrucción del script termina en ; y se ejecuta una por una
            for (String instruccion : sql.toString().split(";")) {
                if (!instruccion.trim().isEmpty()) {
                    st.execute(instruccion);
                }
            }
        }
    }

    // carga el driver del jar mysql-connector-j, si no está lanza la excepción
    private static void cargarDriver() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de MySQL.");
        }
    }
}
