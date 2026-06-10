package paceman.game;

import paceman.enums.TipoCelda;

public class Celda {
    private final TipoCelda tipo;
    private final boolean transitable;

    public Celda(TipoCelda tipo) {
        this.tipo = tipo;
        this.transitable = tipo != TipoCelda.MURO;
    }

    public TipoCelda getTipo() {
        return tipo;
    }

    public boolean esTransitable() {
        return transitable;
    }
}
