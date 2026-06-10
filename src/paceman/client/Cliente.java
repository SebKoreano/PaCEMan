package paceman.client;

import paceman.communication.EstadoPartida;
import paceman.communication.EventoJuego;
import paceman.communication.Subscriber;

public abstract class Cliente implements Subscriber {
    private final int idCliente;
    private final String nombre;
    private boolean conectado;

    protected Cliente(int idCliente, String nombre) {
        this.idCliente = idCliente;
        this.nombre = nombre;
    }

    public void conectar() {
        conectado = true;
        System.out.println(nombre + " conectado.");
    }

    public void desconectar() {
        conectado = false;
        System.out.println(nombre + " desconectado.");
    }

    public void recibirEstado(EstadoPartida estado) {
        System.out.println(nombre + " recibe estado: " + estado);
    }

    @Override
    public void update(EventoJuego evento) {
        System.out.println(nombre + " recibe evento " + evento);
        if (evento.getEstadoPartida() != null) {
            recibirEstado(evento.getEstadoPartida());
        }
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isConectado() {
        return conectado;
    }
}
