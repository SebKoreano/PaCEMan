package paceman.game;

import java.util.Objects;
import paceman.enums.Direccion;

public class Posicion {
    private final int x;
    private final int y;

    public Posicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Posicion mover(Direccion direccion) {
        return switch (direccion) {
            case ARRIBA -> new Posicion(x, y - 1);
            case ABAJO -> new Posicion(x, y + 1);
            case IZQUIERDA -> new Posicion(x - 1, y);
            case DERECHA -> new Posicion(x + 1, y);
        };
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Posicion posicion)) {
            return false;
        }
        return x == posicion.x && y == posicion.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
