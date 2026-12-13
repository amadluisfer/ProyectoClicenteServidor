package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// hereda de Persona, son los tipos de usuario que 
//inician sesión en el sistema (administrador o vendedor)
public class Usuario extends Persona {

    private String nombreUsuario;
    private String contrasena;
    private Rol rol;
    private boolean activo;

    // los usuarios siempre son persona física, por eso el tipo de identificación va fijo
    public Usuario(String nombre, String telefono, String correo, String identificacion,
            String nombreUsuario, String contrasena, Rol rol) {
        
        super(nombre, telefono, correo, TipoIdentificacion.FISICA, identificacion);
        this.nombreUsuario = nombreUsuario;
        // la contraseña se guarda cifrada, nunca el texto tal como lo escribe el usuario
        this.contrasena = cifrar(contrasena);
        this.rol = rol;
        
        this.activo = true;
    }

    // solo deja acceder si el usuario está activo 
    ///y coinciden usuario y contraseña
    public boolean validarCredenciales(String usuario, String clave) {
        return activo && nombreUsuario.equals(usuario) && contrasena.equals(cifrar(clave));
    }

    // cifra el texto con SHA-256 y lo devuelve en hexadecimal
    // es de una sola vía, por eso para validar se cifra lo que se escribe y se comparan los dos cifrados
    public static String cifrar(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            String hex = "";
            for (byte b : bytes) {
                hex += String.format("%02x", b);
            }
            return hex;
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 siempre viene incluido en Java, no debería pasar
            throw new IllegalStateException("No se pudo cifrar la contraseña.");
        }
    }

    public boolean esAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }

    @Override
    public String mostrarInformacion() {
        return "Usuario: " + nombreUsuario + " - " + nombre + " (" + rol + ")";
    }

    // Getters y Setters
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    // recibe la contraseña escrita y la guarda cifrada
    public void setContrasena(String contrasena) {
        this.contrasena = cifrar(contrasena);
    }

    // se usa al leer de la base de datos, porque ahí la contraseña ya viene cifrada
    public void setContrasenaCifrada(String contrasenaCifrada) {
        this.contrasena = contrasenaCifrada;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
