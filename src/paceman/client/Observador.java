package paceman.client;

import paceman.game.Partida;

public class Observador extends Cliente {
    private Partida partidaObservada;

    public Observador(int idCliente, String nombre) {
        super(idCliente, nombre);
    }

    public void observarPartida(Partida partida) {
        this.partidaObservada = partida;
        System.out.println(getNombre() + " observa la partida " + partida.getIdPartida() + ".");
    }

    public Partida getPartidaObservada() {
        return partidaObservada;
    }
}
