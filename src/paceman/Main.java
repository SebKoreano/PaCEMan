package paceman;

import paceman.client.Jugador;
import paceman.client.Observador;
import paceman.enums.Direccion;
import paceman.enums.TipoFantasma;
import paceman.game.Fantasma;
import paceman.game.Fruta;
import paceman.game.Partida;
import paceman.game.Pastilla;
import paceman.game.Posicion;
import paceman.server.Administrador;
import paceman.server.ServidorJuego;

public class Main {
    public static void main(String[] args) {
        ServidorJuego servidor = new ServidorJuego();
        Administrador administrador = new Administrador("Admin PaCE", servidor);

        Jugador jugador = new Jugador(1, 10, "Jugador Ana");
        Observador observador = new Observador(2, "Observador Luis");

        servidor.registrarCliente(jugador);
        servidor.registrarCliente(observador);

        Partida partida = servidor.crearPartida(jugador);
        observador.observarPartida(partida);

        System.out.println();
        System.out.println("=== Comandos del administrador ===");
        Fantasma fantasmaNaranja = new Fantasma(401, new Posicion(4, 3), TipoFantasma.NARANJA, 1);
        administrador.crearFantasma(partida, fantasmaNaranja);
        administrador.crearFruta(partida, new Fruta(201, new Posicion(1, 3), "Campana", 10000));
        administrador.crearPastilla(partida, new Pastilla(301, new Posicion(3, 3), 50, 4));
        administrador.modificarVelocidadFantasma(fantasmaNaranja, 3);

        System.out.println();
        System.out.println("=== Simulacion del jugador ===");
        jugador.moverPaCEMan(Direccion.DERECHA);
        jugador.moverPaCEMan(Direccion.DERECHA);
        jugador.moverPaCEMan(Direccion.DERECHA);
        jugador.moverPaCEMan(Direccion.DERECHA);

        jugador.moverPaCEMan(Direccion.IZQUIERDA);
        jugador.moverPaCEMan(Direccion.IZQUIERDA);
        jugador.moverPaCEMan(Direccion.ABAJO);
        jugador.moverPaCEMan(Direccion.ABAJO);
        jugador.moverPaCEMan(Direccion.DERECHA);
        jugador.moverPaCEMan(Direccion.DERECHA);

        jugador.moverPaCEMan(Direccion.IZQUIERDA);
        jugador.moverPaCEMan(Direccion.IZQUIERDA);
        jugador.moverPaCEMan(Direccion.IZQUIERDA);
        jugador.moverPaCEMan(Direccion.IZQUIERDA);

        System.out.println();
        System.out.println("=== Estado final consultado por el servidor ===");
        System.out.println(servidor.estadoDe(partida));
    }
}
