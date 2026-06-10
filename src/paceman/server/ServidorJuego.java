package paceman.server;

import java.util.ArrayList;
import java.util.List;
import paceman.client.Cliente;
import paceman.client.Jugador;
import paceman.communication.ComandoAdministrador;
import paceman.communication.EstadoPartida;
import paceman.communication.EventoJuego;
import paceman.communication.EventoJugador;
import paceman.communication.Publisher;
import paceman.communication.Subscriber;
import paceman.enums.TipoAccionJugador;
import paceman.enums.TipoEventoJuego;
import paceman.enums.TipoFantasma;
import paceman.game.Consumible;
import paceman.game.Fantasma;
import paceman.game.Fruta;
import paceman.game.Laberinto;
import paceman.game.Partida;
import paceman.game.Pastilla;
import paceman.game.Posicion;
import paceman.game.PuntoPequeno;

public class ServidorJuego implements Publisher {
    private final List<Partida> partidas;
    private final List<Cliente> clientes;
    private final List<Subscriber> subscribers;
    private int siguientePartidaId = 1;

    public ServidorJuego() {
        this.partidas = new ArrayList<>();
        this.clientes = new ArrayList<>();
        this.subscribers = new ArrayList<>();
    }

    public synchronized Partida crearPartida(Jugador jugador) {
        Partida partida = new Partida(siguientePartidaId++, jugador, Laberinto.crearDemo());
        partida.agregarConsumible(new PuntoPequeno(100, new Posicion(2, 1)));
        partida.agregarConsumible(new PuntoPequeno(101, new Posicion(3, 1)));
        partida.agregarConsumible(new PuntoPequeno(102, new Posicion(4, 1)));
        partida.agregarConsumible(new PuntoPequeno(103, new Posicion(5, 1)));
        partida.agregarConsumible(new Fruta(200, new Posicion(1, 3), "Cereza", 10000));
        partida.agregarConsumible(new Pastilla(300, new Posicion(3, 3), 50, 3));
        partida.agregarFantasma(new Fantasma(400, new Posicion(5, 3), TipoFantasma.ROJO, 1));
        partida.iniciar();
        partidas.add(partida);
        jugador.asignarPartida(partida);
        notify(new EventoJuego(TipoEventoJuego.PARTIDA_CREADA, "Servidor creo una nueva partida.", partida.crearEstado()));
        return partida;
    }

    public synchronized void registrarCliente(Cliente cliente) {
        clientes.add(cliente);
        subscribe(cliente);
        cliente.conectar();
        if (cliente instanceof Jugador jugador) {
            jugador.asignarServidor(this);
        }
        notify(new EventoJuego(TipoEventoJuego.CLIENTE_REGISTRADO, "Cliente registrado: " + cliente.getNombre()));
    }

    public synchronized void procesarComando(ComandoAdministrador comando) {
        String descripcion = switch (comando.getTipo()) {
            case CREAR_FANTASMA -> crearFantasmaDesdeComando(comando);
            case CREAR_FRUTA -> crearFrutaDesdeComando(comando);
            case CREAR_PASTILLA -> crearPastillaDesdeComando(comando);
            case MODIFICAR_VELOCIDAD_FANTASMA -> modificarVelocidadDesdeComando(comando);
        };
        Partida partida = obtenerPrimeraPartida();
        notify(new EventoJuego(
                TipoEventoJuego.COMANDO_ADMINISTRADOR,
                descripcion,
                partida == null ? null : partida.crearEstado()));
    }

    public synchronized void procesarEvento(EventoJugador evento) {
        if (evento.getAccion() != TipoAccionJugador.MOVER) {
            return;
        }

        Partida partida = buscarPartidaPorJugador(evento.getIdJugador());
        if (partida == null) {
            notify(new EventoJuego(TipoEventoJuego.MOVIMIENTO_JUGADOR, "No existe partida para el jugador " + evento.getIdJugador()));
            return;
        }

        String descripcion = partida.moverPaCEMan(evento.getDireccion());
        notify(new EventoJuego(TipoEventoJuego.MOVIMIENTO_JUGADOR, descripcion, partida.crearEstado()));
    }

    public synchronized void actualizarPartida(Partida partida) {
        partida.actualizar();
        notify(new EventoJuego(TipoEventoJuego.ESTADO_ACTUALIZADO, "Partida actualizada.", partida.crearEstado()));
    }

    private String crearFantasmaDesdeComando(ComandoAdministrador comando) {
        Partida partida = buscarPartida(comando.getEntero("idPartida"));
        Fantasma fantasma = new Fantasma(
                comando.getEntero("id"),
                new Posicion(comando.getEntero("x"), comando.getEntero("y")),
                TipoFantasma.valueOf(comando.getDato("tipo")),
                comando.getEntero("velocidad"));
        partida.agregarFantasma(fantasma);
        return "Administrador creo " + fantasma + ".";
    }

    private String crearFrutaDesdeComando(ComandoAdministrador comando) {
        Partida partida = buscarPartida(comando.getEntero("idPartida"));
        Consumible fruta = new Fruta(
                comando.getEntero("id"),
                new Posicion(comando.getEntero("x"), comando.getEntero("y")),
                comando.getDato("nombre"),
                comando.getEntero("valor"));
        partida.agregarConsumible(fruta);
        return "Administrador creo fruta " + comando.getDato("nombre") + ".";
    }

    private String crearPastillaDesdeComando(ComandoAdministrador comando) {
        Partida partida = buscarPartida(comando.getEntero("idPartida"));
        Consumible pastilla = new Pastilla(
                comando.getEntero("id"),
                new Posicion(comando.getEntero("x"), comando.getEntero("y")),
                comando.getEntero("valor"),
                comando.getEntero("duracion"));
        partida.agregarConsumible(pastilla);
        return "Administrador creo una pastilla.";
    }

    private String modificarVelocidadDesdeComando(ComandoAdministrador comando) {
        int idFantasma = comando.getEntero("idFantasma");
        for (Partida partida : partidas) {
            Fantasma fantasma = partida.buscarFantasma(idFantasma);
            if (fantasma != null) {
                fantasma.cambiarVelocidad(comando.getEntero("velocidad"));
                return "Administrador modifico la velocidad de " + fantasma + ".";
            }
        }
        return "No se encontro el fantasma " + idFantasma + ".";
    }

    private Partida buscarPartida(int idPartida) {
        for (Partida partida : partidas) {
            if (partida.getIdPartida() == idPartida) {
                return partida;
            }
        }
        throw new IllegalArgumentException("No existe la partida " + idPartida);
    }

    private Partida buscarPartidaPorJugador(int idJugador) {
        for (Partida partida : partidas) {
            if (partida.getJugador().getIdJugador() == idJugador) {
                return partida;
            }
        }
        return null;
    }

    private Partida obtenerPrimeraPartida() {
        return partidas.isEmpty() ? null : partidas.get(0);
    }

    public synchronized Partida obtenerPartidaPrincipal() {
        return obtenerPrimeraPartida();
    }

    public synchronized Partida obtenerOCrearPartidaPrincipal(Jugador jugador) {
        Partida partida = obtenerPrimeraPartida();
        if (partida == null) {
            return crearPartida(jugador);
        }
        jugador.asignarPartida(partida);
        return partida;
    }

    @Override
    public void subscribe(Subscriber subscriber) {
        if (!subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }

    @Override
    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
    }

    @Override
    public void notify(EventoJuego evento) {
        List<Subscriber> copiaSubscribers = List.copyOf(subscribers);
        for (Subscriber subscriber : copiaSubscribers) {
            subscriber.update(evento);
        }
    }

    public List<Partida> getPartidas() {
        return List.copyOf(partidas);
    }

    public List<Cliente> getClientes() {
        return List.copyOf(clientes);
    }

    public EstadoPartida estadoDe(Partida partida) {
        return partida.crearEstado();
    }
}
