package paceman.server;

import java.io.PrintWriter;
import paceman.communication.EstadoPartida;
import paceman.communication.EventoJuego;
import paceman.communication.Subscriber;

public class ClienteRedSubscriber implements Subscriber {
    private final String nombre;
    private final PrintWriter salida;

    public ClienteRedSubscriber(String nombre, PrintWriter salida) {
        this.nombre = nombre;
        this.salida = salida;
    }

    @Override
    public void update(EventoJuego evento) {
        salida.println(serializar(evento));
    }

    private String serializar(EventoJuego evento) {
        return "EVENTO|"
                + evento.getTipo()
                + "|"
                + limpiar(evento.getDescripcion())
                + "|"
                + serializarEstado(evento.getEstadoPartida());
    }

    private String serializarEstado(EstadoPartida estado) {
        if (estado == null) {
            return "sin_estado";
        }
        return "partida="
                + estado.getIdPartida()
                + ",nivel="
                + estado.getNivel()
                + ",vidas="
                + estado.getVidas()
                + ",puntos="
                + estado.getPuntos()
                + ",consumibles="
                + estado.getConsumiblesRestantes()
                + ",fantasmas="
                + estado.getFantasmasActivos();
    }

    private String limpiar(String texto) {
        return texto.replace("|", "/").replace('\n', ' ');
    }

    @Override
    public String toString() {
        return "ClienteRedSubscriber{" + nombre + "}";
    }
}
