package paceman.client;

import paceman.communication.EventoJugador;
import paceman.enums.Direccion;
import paceman.enums.TipoAccionJugador;
import paceman.game.Partida;
import paceman.server.ServidorJuego;

public class Jugador extends Cliente {
    private final int idJugador;
    private Partida partidaActual;
    private ServidorJuego servidor;

    public Jugador(int idCliente, int idJugador, String nombre) {
        super(idCliente, nombre);
        this.idJugador = idJugador;
    }

    public void asignarServidor(ServidorJuego servidor) {
        this.servidor = servidor;
    }

    public void asignarPartida(Partida partidaActual) {
        this.partidaActual = partidaActual;
    }

    public void moverPaCEMan(Direccion direccion) {
        enviarEvento(new EventoJugador(idJugador, TipoAccionJugador.MOVER, direccion));
    }

    public void enviarEvento(EventoJugador evento) {
        if (servidor == null) {
            throw new IllegalStateException("El jugador no esta conectado a un servidor.");
        }
        servidor.procesarEvento(evento);
    }

    public int getIdJugador() {
        return idJugador;
    }

    public Partida getPartidaActual() {
        return partidaActual;
    }
}
