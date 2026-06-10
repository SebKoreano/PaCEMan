package paceman.communication;

import paceman.enums.Direccion;
import paceman.enums.TipoAccionJugador;

public class EventoJugador {
    private final int idJugador;
    private final TipoAccionJugador accion;
    private final Direccion direccion;

    public EventoJugador(int idJugador, TipoAccionJugador accion, Direccion direccion) {
        this.idJugador = idJugador;
        this.accion = accion;
        this.direccion = direccion;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public TipoAccionJugador getAccion() {
        return accion;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
