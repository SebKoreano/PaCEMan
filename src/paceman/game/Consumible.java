package paceman.game;

public abstract class Consumible extends EntidadJuego {
    private final int valorPuntos;

    protected Consumible(int id, Posicion posicion, int valorPuntos) {
        super(id, posicion);
        this.valorPuntos = valorPuntos;
    }

    public int consumir() {
        return valorPuntos;
    }

    public int getValorPuntos() {
        return valorPuntos;
    }
}
