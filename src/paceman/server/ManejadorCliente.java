package paceman.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import paceman.client.Jugador;
import paceman.communication.ComandoAdministrador;
import paceman.communication.EventoJuego;
import paceman.communication.EventoJugador;
import paceman.enums.Direccion;
import paceman.enums.TipoAccionJugador;
import paceman.enums.TipoComando;
import paceman.enums.TipoEventoJuego;
import paceman.game.Partida;

public class ManejadorCliente implements Runnable {
    private static int siguienteIdCliente = 1000;
    private static int siguienteIdJugador = 100;

    private final Socket socket;
    private final ServidorJuego servidor;
    private ClienteRedSubscriber subscriber;
    private Jugador jugador;
    private String tipoCliente = "SIN_REGISTRO";
    private String nombre = "cliente";

    public ManejadorCliente(Socket socket, ServidorJuego servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {
        try (
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {
            salida.println("SERVIDOR|Conectado. Use REGISTRAR JUGADOR nombre o REGISTRAR OBSERVADOR nombre.");

            String linea;
            while ((linea = entrada.readLine()) != null) {
                if (linea.equalsIgnoreCase("SALIR")) {
                    salida.println("SERVIDOR|Conexion cerrada.");
                    break;
                }
                procesarLinea(linea.trim(), salida);
            }
        } catch (IOException excepcion) {
            System.out.println("Cliente desconectado: " + excepcion.getMessage());
        } finally {
            if (subscriber != null) {
                servidor.unsubscribe(subscriber);
            }
            cerrarSocket();
        }
    }

    private void procesarLinea(String linea, PrintWriter salida) {
        if (linea.isBlank()) {
            return;
        }

        String[] partes = linea.split("\\s+");
        try {
            switch (partes[0].toUpperCase()) {
                case "REGISTRAR" -> registrar(partes, salida);
                case "MOVER" -> mover(partes, salida);
                case "ADMIN" -> administrar(partes, salida);
                default -> salida.println("ERROR|Comando no reconocido: " + linea);
            }
        } catch (RuntimeException excepcion) {
            salida.println("ERROR|" + excepcion.getMessage());
        }
    }

    private void registrar(String[] partes, PrintWriter salida) {
        if (partes.length < 3) {
            throw new IllegalArgumentException("Formato: REGISTRAR JUGADOR nombre o REGISTRAR OBSERVADOR nombre");
        }

        tipoCliente = partes[1].toUpperCase();
        nombre = unirDesde(partes, 2);
        subscriber = new ClienteRedSubscriber(nombre, salida);
        servidor.subscribe(subscriber);

        if (tipoCliente.equals("JUGADOR")) {
            jugador = new Jugador(siguienteIdCliente++, siguienteIdJugador++, nombre);
            jugador.asignarServidor(servidor);
            Partida partida = servidor.obtenerOCrearPartidaPrincipal(jugador);
            salida.println("SERVIDOR|Jugador registrado con id " + jugador.getIdJugador() + " en partida " + partida.getIdPartida() + ".");
            servidor.notify(new EventoJuego(TipoEventoJuego.CLIENTE_REGISTRADO, "Jugador remoto registrado: " + nombre, partida.crearEstado()));
            return;
        }

        if (tipoCliente.equals("OBSERVADOR")) {
            Partida partida = servidor.obtenerPartidaPrincipal();
            salida.println("SERVIDOR|Observador registrado" + (partida == null ? ". Esperando partida." : " en partida " + partida.getIdPartida() + "."));
            servidor.notify(new EventoJuego(
                    TipoEventoJuego.CLIENTE_REGISTRADO,
                    "Observador remoto registrado: " + nombre,
                    partida == null ? null : partida.crearEstado()));
            return;
        }

        throw new IllegalArgumentException("Tipo de cliente invalido: " + tipoCliente);
    }

    private void mover(String[] partes, PrintWriter salida) {
        if (jugador == null) {
            throw new IllegalStateException("Solo un cliente registrado como JUGADOR puede mover a PaCE Man.");
        }
        if (partes.length != 2) {
            throw new IllegalArgumentException("Formato: MOVER ARRIBA|ABAJO|IZQUIERDA|DERECHA");
        }

        Direccion direccion = Direccion.valueOf(partes[1].toUpperCase());
        servidor.procesarEvento(new EventoJugador(jugador.getIdJugador(), TipoAccionJugador.MOVER, direccion));
    }

    private void administrar(String[] partes, PrintWriter salida) {
        if (partes.length < 2) {
            throw new IllegalArgumentException("Formato: ADMIN accion parametros...");
        }
        Partida partida = servidor.obtenerPartidaPrincipal();
        if (partida == null) {
            throw new IllegalStateException("No existe una partida para aplicar comandos de administrador.");
        }

        String accion = partes[1].toUpperCase();
        ComandoAdministrador comando = switch (accion) {
            case "CREAR_FANTASMA" -> comandoCrearFantasma(partes, partida);
            case "CREAR_FRUTA" -> comandoCrearFruta(partes, partida);
            case "CREAR_PASTILLA" -> comandoCrearPastilla(partes, partida);
            case "VELOCIDAD_FANTASMA" -> comandoVelocidadFantasma(partes);
            default -> throw new IllegalArgumentException("Accion ADMIN no reconocida: " + accion);
        };
        servidor.procesarComando(comando);
    }

    private ComandoAdministrador comandoCrearFantasma(String[] partes, Partida partida) {
        if (partes.length != 7) {
            throw new IllegalArgumentException("Formato: ADMIN CREAR_FANTASMA id x y tipo velocidad");
        }
        return new ComandoAdministrador(TipoComando.CREAR_FANTASMA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", partes[2])
                .agregarDato("x", partes[3])
                .agregarDato("y", partes[4])
                .agregarDato("tipo", partes[5].toUpperCase())
                .agregarDato("velocidad", partes[6]);
    }

    private ComandoAdministrador comandoCrearFruta(String[] partes, Partida partida) {
        if (partes.length != 7) {
            throw new IllegalArgumentException("Formato: ADMIN CREAR_FRUTA id x y nombre valor");
        }
        return new ComandoAdministrador(TipoComando.CREAR_FRUTA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", partes[2])
                .agregarDato("x", partes[3])
                .agregarDato("y", partes[4])
                .agregarDato("nombre", partes[5])
                .agregarDato("valor", partes[6]);
    }

    private ComandoAdministrador comandoCrearPastilla(String[] partes, Partida partida) {
        if (partes.length != 7) {
            throw new IllegalArgumentException("Formato: ADMIN CREAR_PASTILLA id x y valor duracion");
        }
        return new ComandoAdministrador(TipoComando.CREAR_PASTILLA)
                .agregarDato("idPartida", String.valueOf(partida.getIdPartida()))
                .agregarDato("id", partes[2])
                .agregarDato("x", partes[3])
                .agregarDato("y", partes[4])
                .agregarDato("valor", partes[5])
                .agregarDato("duracion", partes[6]);
    }

    private ComandoAdministrador comandoVelocidadFantasma(String[] partes) {
        if (partes.length != 4) {
            throw new IllegalArgumentException("Formato: ADMIN VELOCIDAD_FANTASMA idFantasma velocidad");
        }
        return new ComandoAdministrador(TipoComando.MODIFICAR_VELOCIDAD_FANTASMA)
                .agregarDato("idFantasma", partes[2])
                .agregarDato("velocidad", partes[3]);
    }

    private String unirDesde(String[] partes, int inicio) {
        StringBuilder resultado = new StringBuilder();
        for (int i = inicio; i < partes.length; i++) {
            if (i > inicio) {
                resultado.append(' ');
            }
            resultado.append(partes[i]);
        }
        return resultado.toString();
    }

    private void cerrarSocket() {
        try {
            socket.close();
        } catch (IOException excepcion) {
            System.out.println("No se pudo cerrar el socket: " + excepcion.getMessage());
        }
    }
}
