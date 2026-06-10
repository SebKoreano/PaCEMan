package paceman.server;

import paceman.communication.ComandoAdministrador;
import paceman.enums.TipoComando;
import paceman.enums.TipoFantasma;
import paceman.game.Fantasma;
import paceman.game.Fruta;
import paceman.game.Partida;
import paceman.game.Pastilla;

public class Administrador {
    private final String nombre;
    private final ServidorJuego servidor;

    public Administrador(String nombre, ServidorJuego servidor) {
        this.nombre = nombre;
        this.servidor = servidor;
    }

    public void crearFantasma(Partida partida, Fantasma fantasma) {
        ComandoAdministrador comando = new ComandoAdministrador(TipoComando.CREAR_FANTASMA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", String.valueOf(fantasma.getId()))
                .agregarDato("x", String.valueOf(fantasma.getPosicion().getX()))
                .agregarDato("y", String.valueOf(fantasma.getPosicion().getY()))
                .agregarDato("tipo", fantasma.getTipo().name())
                .agregarDato("velocidad", String.valueOf(fantasma.getVelocidad()));
        servidor.procesarComando(comando);
    }

    public void crearFruta(Partida partida, Fruta fruta) {
        ComandoAdministrador comando = new ComandoAdministrador(TipoComando.CREAR_FRUTA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", String.valueOf(fruta.getId()))
                .agregarDato("x", String.valueOf(fruta.getPosicion().getX()))
                .agregarDato("y", String.valueOf(fruta.getPosicion().getY()))
                .agregarDato("nombre", fruta.getNombre())
                .agregarDato("valor", String.valueOf(fruta.getValorPuntos()));
        servidor.procesarComando(comando);
    }

    public void crearPastilla(Partida partida, Pastilla pastilla) {
        ComandoAdministrador comando = new ComandoAdministrador(TipoComando.CREAR_PASTILLA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", String.valueOf(pastilla.getId()))
                .agregarDato("x", String.valueOf(pastilla.getPosicion().getX()))
                .agregarDato("y", String.valueOf(pastilla.getPosicion().getY()))
                .agregarDato("valor", String.valueOf(pastilla.getValorPuntos()))
                .agregarDato("duracion", String.valueOf(pastilla.getDuracionEfecto()));
        servidor.procesarComando(comando);
    }

    public void modificarVelocidadFantasma(Fantasma fantasma, int velocidad) {
        ComandoAdministrador comando = new ComandoAdministrador(TipoComando.MODIFICAR_VELOCIDAD_FANTASMA)
                .agregarDato("idFantasma", String.valueOf(fantasma.getId()))
                .agregarDato("velocidad", String.valueOf(velocidad));
        servidor.procesarComando(comando);
    }

    public String getNombre() {
        return nombre;
    }

    public TipoFantasma tipoPorDefecto() {
        return TipoFantasma.ROJO;
    }
}
