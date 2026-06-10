package paceman.communication;

import paceman.enums.TipoEventoJuego;

public class EventoJuego {
    private final TipoEventoJuego tipo;
    private final String descripcion;
    private final EstadoPartida estadoPartida;

    public EventoJuego(TipoEventoJuego tipo, String descripcion) {
        this(tipo, descripcion, null);
    }

    public EventoJuego(TipoEventoJuego tipo, String descripcion, EstadoPartida estadoPartida) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estadoPartida = estadoPartida;
    }

    public TipoEventoJuego getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    @Override
    public String toString() {
        if (estadoPartida == null) {
            return "[" + tipo + "] " + descripcion;
        }
        return "[" + tipo + "] " + descripcion + " -> " + estadoPartida;
    }
}
