package org.arboles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Inventario {
    public static final String[] NOMBRES_FIJOS = {
            "Chocolate",
            "Galletas Ritz",
            "Chupetes",
            "Gaseosas",
            "Frituras",
            "Chicles"
    };

    private List<Producto> productos;
    private List<Producto> productosOrdenados; // para búsqueda binaria
    // Constructor
    public Inventario(int[] stocks) {
        productos = new ArrayList<>();
        for (int i = 0; i < NOMBRES_FIJOS.length; i++) {
            productos.add(new Producto(NOMBRES_FIJOS[i], stocks[i]));
        }
        ordenarParaBinaria();
    }
    //Ordenamiento para búsqueda binaria
    private void ordenarParaBinaria() {
        productosOrdenados = new ArrayList<>(productos);
        Collections.sort(productosOrdenados,
                Comparator.comparing(p -> p.getNombre().toLowerCase()));
    }
    // getters
    public List<Producto> getProductos() {
        return productos;
    }
    public List<Producto> getProductosOrdenados() {
        return productosOrdenados;
    }
    //Listar productos
    public void listarProductos() {
        System.out.println("\n=== INVENTARIO ===");
        for (Producto p : productos) {
            System.out.println(p);
        }
    }
    //Búsqueda LINEAL
    public ResultadoBusqueda buscarLineal(String nombre) {
        List<String> pasos = new ArrayList<>();
        long inicio = System.nanoTime();

        for (int i = 0; i < productos.size(); i++) {
            String actual = productos.get(i).getNombre();
            pasos.add("Paso " + (i + 1) + ": Revisando \"" + actual + "\"...");

            if (actual.equalsIgnoreCase(nombre)) {
                long fin = System.nanoTime();
                pasos.add(" ¡Encontrado en posición " + (i + 1) + "!");
                return new ResultadoBusqueda(productos.get(i), pasos,
                        fin - inicio, i + 1);
            }
        }
        long fin = System.nanoTime();
        pasos.add(" Producto no encontrado.");
        return new ResultadoBusqueda(null, pasos, fin - inicio, productos.size());
    }
    //Búsqueda BINARIA
    public ResultadoBusqueda buscarBinaria(String nombre) {
        List<String> pasos = new ArrayList<>();
        long inicio = System.nanoTime();
        int bajo = 0;
        int alto = productosOrdenados.size() - 1;
        int comparaciones = 0;
        while (bajo <= alto) {
            int medio = (bajo + alto) / 2;
            String nombreMedio = productosOrdenados.get(medio).getNombre();
            comparaciones++;
            int cmp = nombre.compareToIgnoreCase(nombreMedio);
            pasos.add("Paso " + comparaciones + ": Medio = \"" + nombreMedio + "\"");
            if (cmp == 0) {
                long fin = System.nanoTime();
                pasos.add(" ¡Encontrado en posición " + (medio + 1) + " (lista ordenada)!");
                return new ResultadoBusqueda(productosOrdenados.get(medio),
                        pasos, fin - inicio, comparaciones);
            } else if (cmp > 0) {
                pasos.add("  → \"" + nombre + "\" > \"" + nombreMedio
                        + "\" → buscar en mitad derecha");
                bajo = medio + 1;
            } else {
                pasos.add("  → \"" + nombre + "\" < \"" + nombreMedio
                        + "\" → buscar en mitad izquierda");
                alto = medio - 1;
            }
        }

        long fin = System.nanoTime();
        pasos.add(" Producto no encontrado.");
        return new ResultadoBusqueda(null, pasos, fin - inicio, comparaciones);
    }
    //Reiniciar stocks para nueva simulación
    public void reiniciar(int[] nuevosStocks) {
        for (int i = 0; i < productos.size(); i++) {
            productos.get(i).reiniciar(nuevosStocks[i]);
        }
        ordenarParaBinaria();
    }
}
