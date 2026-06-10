package paceman.game;

public class Puntuacion {
    private int puntos;
    private int siguienteVidaExtra = 10000;

    public void sumar(int cantidad) {
        puntos += cantidad;
    }

    public boolean verificarVidaExtra() {
        if (puntos >= siguienteVidaExtra) {
            siguienteVidaExtra += 10000;
            return true;
        }
        return false;
    }

    public int contarVidasExtraPendientes() {
        int vidasExtra = 0;
        while (verificarVidaExtra()) {
            vidasExtra++;
        }
        return vidasExtra;
    }

    public int getPuntos() {
        return puntos;
    }
}
