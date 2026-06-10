package paceman.game;

public abstract class EntidadJuego {
    private final int id;
    private Posicion posicion;

    protected EntidadJuego(int id, Posicion posicion) {
        this.id = id;
        this.posicion = posicion;
    }

    public int getId() {
        return id;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }
}
