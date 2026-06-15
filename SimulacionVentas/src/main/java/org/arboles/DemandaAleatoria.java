package org.arboles;

import java.util.Random;

public class DemandaAleatoria {
    private Random random;
    private int demandaMinima;
    private int demandaMaxima;

    // Constructor por defecto: demanda entre 0 y 5
    public DemandaAleatoria() {
        this.random         = new Random();
        this.demandaMinima  = 0;
        this.demandaMaxima  = 5;
    }
    // Constructor
    public DemandaAleatoria(int minima, int maxima) {
        this.random         = new Random();
        this.demandaMinima  = minima;
        this.demandaMaxima  = maxima;
    }
    //genera demanda aleatoria
    public int generarDemanda() {
        return random.nextInt(demandaMaxima - demandaMinima + 1) + demandaMinima;
    }
    // getters
    public int getDemandaMinima() { return demandaMinima; }
    public int getDemandaMaxima() { return demandaMaxima; }
}
