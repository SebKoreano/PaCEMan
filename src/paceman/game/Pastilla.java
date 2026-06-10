package paceman.game;

public class Pastilla extends Consumible {
    private final int duracionEfecto;

    public Pastilla(int id, Posicion posicion, int valorPuntos, int duracionEfecto) {
        super(id, posicion, valorPuntos);
        this.duracionEfecto = duracionEfecto;
    }

    public int getDuracionEfecto() {
        return duracionEfecto;
    }

    public int activarEfecto() {
        return duracionEfecto;
    }
}
