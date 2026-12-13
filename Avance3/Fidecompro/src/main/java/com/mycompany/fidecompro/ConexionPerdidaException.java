package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

// excepción propia que se lanza cuando la caja pierde la conexión con el servidor
// hereda de RuntimeException para no tener que poner try catch en cada una de las ventansa
public class ConexionPerdidaException extends RuntimeException {

    public ConexionPerdidaException(String mensaje) {
        super(mensaje);
    }
}
