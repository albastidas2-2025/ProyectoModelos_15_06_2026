package org.arboles;

import java.util.List;

public class SimuladosProbabilidad {
    private Inventario      inventario;
    private DemandaAleatoria demanda;
    private int             totalDias;
    // Listener para notificar a la interfaz gráfica día a día
    private ProgresoListener listener;
    // Interface para actualizar la UI en tiempo real
    public interface ProgresoListener {
        void onDiaSimulado(int dia, int totalDias, List<Producto> productos);
        void onSimulacionTerminada(List<Producto> productos);
    }
    // Constructor
    public SimuladosProbabilidad(Inventario inventario,
                                 DemandaAleatoria demanda,
                                 int totalDias) {
        this.inventario = inventario;
        this.demanda    = demanda;
        this.totalDias  = totalDias;
    }
    public void setListener(ProgresoListener listener) {
        this.listener = listener;
    }
    //Simulación principal
    //corre simulacion de N dias
    public void simular() {
        List<Producto> productos = inventario.getProductos();
        for (int dia = 1; dia <= totalDias; dia++) {
            for (Producto producto : productos) {
                if (producto.tieneStock()) {
                    int demandaHoy = demanda.generarDemanda();
                    if (demandaHoy > 0) {
                        // Vender lo que se puede (respeta el stock)
                        int vendido = Math.min(demandaHoy, producto.getStock());
                        producto.restarStock(vendido);
                        producto.acumularVenta(vendido);
                    }
                }
            }
            // Notificar a la interfaz gráfica el avance del día
            if (listener != null) {
                final int diaActual = dia;
                listener.onDiaSimulado(diaActual, totalDias, productos);
            }
        }
        // Notifica que terminó
        if (listener != null) {
            listener.onSimulacionTerminada(productos);
        }
    }
    //Cálculo de probabilidades
    public double calcularProbabilidad(Producto producto) {
        if (totalDias == 0) return 0.0;
        return (double) producto.getVentasAcumuladas() / totalDias;
    }
    //devuelve numero de mayor ventas
    public Producto productoMasVendido() {
        List<Producto> productos = inventario.getProductos();
        Producto mejor = productos.get(0);
        for (Producto p : productos) {
            if (p.getVentasAcumuladas() > mejor.getVentasAcumuladas()) {
                mejor = p;
            }
        }
        return mejor;
    }
    // Getters
    public int getTotalDias()          { return totalDias; }
    public Inventario getInventario()  { return inventario; }
}
