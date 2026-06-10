package paceman.communication;

public class EstadoPartida {
    private final int idPartida;
    private final int nivel;
    private final int vidas;
    private final int puntos;
    private final int consumiblesRestantes;
    private final int fantasmasActivos;

    public EstadoPartida(
            int idPartida,
            int nivel,
            int vidas,
            int puntos,
            int consumiblesRestantes,
            int fantasmasActivos) {
        this.idPartida = idPartida;
        this.nivel = nivel;
        this.vidas = vidas;
        this.puntos = puntos;
        this.consumiblesRestantes = consumiblesRestantes;
        this.fantasmasActivos = fantasmasActivos;
    }

    public int getIdPartida() {
        return idPartida;
    }

    public int getNivel() {
        return nivel;
    }

    public int getVidas() {
        return vidas;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getConsumiblesRestantes() {
        return consumiblesRestantes;
    }

    public int getFantasmasActivos() {
        return fantasmasActivos;
    }

    @Override
    public String toString() {
        return "Partida "
                + idPartida
                + " | nivel="
                + nivel
                + " | vidas="
                + vidas
                + " | puntos="
                + puntos
                + " | consumibles="
                + consumiblesRestantes
                + " | fantasmas="
                + fantasmasActivos;
    }
}
