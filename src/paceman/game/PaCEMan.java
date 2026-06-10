package paceman.game;

import paceman.enums.Direccion;

public class PaCEMan extends EntidadJuego {
    private Direccion direccionActual;

    public PaCEMan(int id, Posicion posicion) {
        super(id, posicion);
        this.direccionActual = Direccion.DERECHA;
    }

    public Direccion getDireccionActual() {
        return direccionActual;
    }

    public void mover(Direccion direccion) {
        this.direccionActual = direccion;
        setPosicion(getPosicion().mover(direccion));
    }

    public int comer(Consumible consumible) {
        return consumible.consumir();
    }
}
