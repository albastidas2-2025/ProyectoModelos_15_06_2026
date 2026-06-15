package org.arboles;

public class MedidorRendimiento {
    private long tiempoInicio;
    private long tiempoFin;
    private long memoriaAntes;
    private long memoriaDespues;

    private Runtime runtime;

    public MedidorRendimiento() {
        this.runtime = Runtime.getRuntime();
    }
    // ── Control del cronómetro ───────────────────────────────
    //inicio de medicion
    public void iniciar() {
        // Forzar recolección de basura para medición más limpia
        runtime.gc();
        memoriaAntes = runtime.totalMemory() - runtime.freeMemory();
        tiempoInicio = System.nanoTime();
    }
    //detiene medicion,
    public void detener() {
        tiempoFin     = System.nanoTime();
        memoriaDespues = runtime.totalMemory() - runtime.freeMemory();
    }
    // ── Resultados calculados ────────────────────────────────
    //tiempo total en nanosegundos
    public long getTiempoNanos() {
        return tiempoFin - tiempoInicio;
    }
    public double getTiempoMillis() {
        return getTiempoNanos() / 1_000_000.0;
    }
    //MEMORIA ANTES USADA ANTES DE SIMULACIONMB
    public double getMemoriaAntesMB() {
        return memoriaAntes / (1024.0 * 1024.0);
    }
    //MEMORIA USADA EN MB
    public double getMemoriaDespuesMB() {
        return memoriaDespues / (1024.0 * 1024.0);
    }
    //memoria consumida simulacion en MB
    public double getMemoriaConsumidaMB() {
        return (memoriaDespues - memoriaAntes) / (1024.0 * 1024.0);
    }
    //Mostrar resultados en consola por si acaso
    public void mostrarResultados() {
        System.out.println("\n=== RENDIMIENTO DEL SISTEMA ===");
        System.out.printf("Tiempo de simulación : %,d ns%n",    getTiempoNanos());
        System.out.printf("                     : %.4f ms%n",   getTiempoMillis());
        System.out.printf("Memoria antes        : %.2f MB%n",   getMemoriaAntesMB());
        System.out.printf("Memoria después      : %.2f MB%n",   getMemoriaDespuesMB());
        System.out.printf("Memoria consumida    : %.2f MB%n",   getMemoriaConsumidaMB());
    }
}
