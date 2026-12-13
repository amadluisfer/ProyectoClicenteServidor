package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

//cada categoría guarda su propia lista de productos
public class Categoria implements Serializable {

    private String nombre;
    private String descripcion;
    private List<Producto> productos;

    public Categoria(String nombre) {
        this.nombre = nombre;
        this.descripcion = "";
        this.productos = new ArrayList<>();
    }

    public Categoria(String nombre, String descripcion) {
        this(nombre);
        this.descripcion = descripcion;
    }

    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    // permite quitar de la lista de la categoría el producto según el código que se recibe por parámetro
    public void eliminarProducto(String codigo) {
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getCodigo().equalsIgnoreCase(codigo)) {
                productos.remove(i);
                break;
            }
        }
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    // dos categorías son iguales si tienen el mismo nombre
    // hace falta porque cada vez que llegan los datos del servidor son objetos nuevos
    @Override
    public boolean equals(Object otro) {
        return otro instanceof Categoria && nombre.equalsIgnoreCase(((Categoria) otro).nombre);
    }

    @Override
    public int hashCode() {
        return nombre.toLowerCase().hashCode();
    }

    // permite que en las listas de categorías se muestre el nombre de la categoría
    @Override
    public String toString() {
        return nombre;
    }
}
