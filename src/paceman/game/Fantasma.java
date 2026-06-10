package paceman.game;

import paceman.enums.TipoFantasma;

public class Fantasma extends EntidadJuego {
    private final TipoFantasma tipo;
    private int velocidad;

    public Fantasma(int id, Posicion posicion, TipoFantasma tipo, int velocidad) {
        super(id, posicion);
        this.tipo = tipo;
        this.velocidad = velocidad;
    }

    public TipoFantasma getTipo() {
        return tipo;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void mover() {
        setPosicion(new Posicion(getPosicion().getX(), getPosicion().getY()));
    }

    public void cambiarVelocidad(int velocidad) {
        this.velocidad = velocidad;
    }

    @Override
    public String toString() {
        return "Fantasma{id=" + getId() + ", tipo=" + tipo + ", velocidad=" + velocidad + "}";
    }
}
