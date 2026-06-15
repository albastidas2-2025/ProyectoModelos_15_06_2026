package org.arboles;

import java.util.List;

public class ResultadoBusqueda {
    private Producto     productoEncontrado; // null si no se encontró
    private List<String> pasos;              // log de cada comparación
    private long         tiempoNanos;        // duración en nanosegundos
    private int          comparaciones;      // cuántos pasos tomó

    public ResultadoBusqueda(Producto productoEncontrado,
                             List<String> pasos,
                             long tiempoNanos,
                             int comparaciones) {
        this.productoEncontrado = productoEncontrado;
        this.pasos              = pasos;
        this.tiempoNanos        = tiempoNanos;
        this.comparaciones      = comparaciones;
    }
    //Getters
    public Producto getProductoEncontrado() { return productoEncontrado; }
    public List<String> getPasos()          { return pasos; }
    public long getTiempoNanos()            { return tiempoNanos; }
    public int getComparaciones()           { return comparaciones; }
    public boolean fueEncontrado()          { return productoEncontrado != null; }
}
