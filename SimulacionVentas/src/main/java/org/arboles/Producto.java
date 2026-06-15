package org.arboles;

public class Producto {
    private String nombre;
    private int stock;
    private int ventasAcumuladas;
    // Constructor
    public Producto(String nombre, int stock) {
        this.nombre           = nombre;
        this.stock            = stock;
        this.ventasAcumuladas = 0;
    }
    //getters
    public String getNombre() {
        return nombre;
    }
    public int getStock() {
        return stock;
    }
    public int getVentasAcumuladas() {
        return ventasAcumuladas;
    }
    // metodos de operacion
    //resta de stock
    public void restarStock(int cantidad) {
        if (cantidad > this.stock) {
            this.stock = 0;
        } else {
            this.stock -= cantidad;
        }
    }
    //suma ventas a los dias acumulados
    public void acumularVenta(int cantidad) {
        this.ventasAcumuladas += cantidad;
    }
    //indica si hay sctock
    public boolean tieneStock() {
        return this.stock > 0;
    }
    //reinicia stock para nuevas ventas
    public void reiniciar(int nuevoStock) {
        this.stock            = nuevoStock;
        this.ventasAcumuladas = 0;
    }
    @Override
    public String toString() {
        return String.format("%-15s | Stock: %4d | Ventas: %4d",
                nombre, stock, ventasAcumuladas);
    }
}
