package paceman.game;

import paceman.enums.TipoCelda;

public class Laberinto {
    private final int filas;
    private final int columnas;
    private final Celda[][] celdas;

    public Laberinto(TipoCelda[][] tipos) {
        this.filas = tipos.length;
        this.columnas = tipos[0].length;
        this.celdas = new Celda[filas][columnas];
        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                celdas[y][x] = new Celda(tipos[y][x]);
            }
        }
    }

    public static Laberinto crearDemo() {
        TipoCelda C = TipoCelda.CAMINO;
        TipoCelda M = TipoCelda.MURO;
        return new Laberinto(new TipoCelda[][] {
            {M, M, M, M, M, M, M},
            {M, C, C, C, C, C, M},
            {M, C, M, C, M, C, M},
            {M, C, C, C, C, C, M},
            {M, M, M, M, M, M, M}
        });
    }

    public boolean esPosicionValida(Posicion posicion) {
        int x = posicion.getX();
        int y = posicion.getY();
        return y >= 0
                && y < filas
                && x >= 0
                && x < columnas
                && celdas[y][x].esTransitable();
    }

    public boolean quedanPuntosPequenos(Iterable<Consumible> consumibles) {
        for (Consumible consumible : consumibles) {
            if (consumible instanceof PuntoPequeno) {
                return true;
            }
        }
        return false;
    }
}
