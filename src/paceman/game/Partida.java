package paceman.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import paceman.client.Jugador;
import paceman.communication.EstadoPartida;
import paceman.enums.Direccion;

public class Partida {
    private final int idPartida;
    private int nivel;
    private int vidas;
    private String estado;
    private final Jugador jugador;
    private final PaCEMan paCEMan;
    private final Laberinto laberinto;
    private final List<Fantasma> fantasmas;
    private final List<Consumible> consumibles;
    private final Puntuacion puntuacion;
    private int turnosPastillaActiva;
    private boolean puntosPequenosCompletados;

    public Partida(int idPartida, Jugador jugador, Laberinto laberinto) {
        this.idPartida = idPartida;
        this.nivel = 1;
        this.vidas = 3;
        this.estado = "CREADA";
        this.jugador = jugador;
        this.paCEMan = new PaCEMan(1, new Posicion(1, 1));
        this.laberinto = laberinto;
        this.fantasmas = new ArrayList<>();
        this.consumibles = new ArrayList<>();
        this.puntuacion = new Puntuacion();
    }

    public void iniciar() {
        estado = "EN_CURSO";
    }

    public void actualizar() {
        if (turnosPastillaActiva > 0) {
            turnosPastillaActiva--;
        }
    }

    public String moverPaCEMan(Direccion direccion) {
        Posicion destino = paCEMan.getPosicion().mover(direccion);
        if (!laberinto.esPosicionValida(destino)) {
            return "Movimiento rechazado hacia " + direccion + ": la posicion " + destino + " no es valida.";
        }

        paCEMan.mover(direccion);
        StringBuilder resultado = new StringBuilder("PaCE Man se movio a " + paCEMan.getPosicion() + ".");
        Consumible consumido = consumirEnPosicionActual();
        if (consumido != null) {
            resultado.append(" Consumio ")
                    .append(consumido.getClass().getSimpleName())
                    .append(" por ")
                    .append(consumido.getValorPuntos())
                    .append(" puntos.");
        }

        String colision = verificarColisiones();
        if (!colision.isEmpty()) {
            resultado.append(" ").append(colision);
        }

        actualizar();
        if (!puntosPequenosCompletados && !laberinto.quedanPuntosPequenos(consumibles)) {
            subirNivel();
            puntosPequenosCompletados = true;
            resultado.append(" Nivel completado; ahora inicia el nivel ").append(nivel).append(".");
        }
        return resultado.toString();
    }

    private Consumible consumirEnPosicionActual() {
        Iterator<Consumible> iterator = consumibles.iterator();
        while (iterator.hasNext()) {
            Consumible consumible = iterator.next();
            if (consumible.getPosicion().equals(paCEMan.getPosicion())) {
                puntuacion.sumar(paCEMan.comer(consumible));
                if (consumible instanceof Pastilla pastilla) {
                    turnosPastillaActiva = pastilla.activarEfecto();
                }
                iterator.remove();
                vidas += puntuacion.contarVidasExtraPendientes();
                return consumible;
            }
        }
        return null;
    }

    public String verificarColisiones() {
        Iterator<Fantasma> iterator = fantasmas.iterator();
        while (iterator.hasNext()) {
            Fantasma fantasma = iterator.next();
            if (fantasma.getPosicion().equals(paCEMan.getPosicion())) {
                if (turnosPastillaActiva > 0) {
                    puntuacion.sumar(200);
                    iterator.remove();
                    return "PaCE Man comio al " + fantasma + " por efecto de la pastilla.";
                }
                perderVida();
                paCEMan.setPosicion(new Posicion(1, 1));
                return "PaCE Man choco con " + fantasma + " y perdio una vida.";
            }
        }
        return "";
    }

    public void subirNivel() {
        nivel++;
    }

    public void perderVida() {
        vidas--;
        if (vidas <= 0) {
            estado = "FINALIZADA";
        }
    }

    public void agregarFantasma(Fantasma fantasma) {
        fantasmas.add(fantasma);
    }

    public void agregarConsumible(Consumible consumible) {
        consumibles.add(consumible);
    }

    public Fantasma buscarFantasma(int idFantasma) {
        for (Fantasma fantasma : fantasmas) {
            if (fantasma.getId() == idFantasma) {
                return fantasma;
            }
        }
        return null;
    }

    public EstadoPartida crearEstado() {
        return new EstadoPartida(
                idPartida,
                nivel,
                vidas,
                puntuacion.getPuntos(),
                consumibles.size(),
                fantasmas.size());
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

    public String getEstado() {
        return estado;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public PaCEMan getPaCEMan() {
        return paCEMan;
    }

    public List<Consumible> getConsumibles() {
        return List.copyOf(consumibles);
    }

    public List<Fantasma> getFantasmas() {
        return List.copyOf(fantasmas);
    }
}
