package paceman.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteSocket {
    private final String host;
    private final int puerto;

    public ClienteSocket(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
    }

    public void iniciar(String registro, boolean permiteEnviarComandos) throws IOException {
        try (
                Socket socket = new Socket(host, puerto);
                BufferedReader servidor = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                BufferedReader consola = new BufferedReader(new InputStreamReader(System.in));
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {

            Thread lectorServidor = new Thread(() -> leerServidor(servidor));
            lectorServidor.setDaemon(true);
            lectorServidor.start();

            salida.println(registro);
            imprimirAyuda(permiteEnviarComandos);

            if (!permiteEnviarComandos) {
                esperarSalidaObservador(consola, salida);
                return;
            }

            String linea;
            while ((linea = consola.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                salida.println(traducirEntradaJugador(linea));
                if (linea.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }
        }
    }

    private void leerServidor(BufferedReader servidor) {
        try {
            String linea;
            while ((linea = servidor.readLine()) != null) {
                System.out.println(linea);
            }
        } catch (IOException excepcion) {
            System.out.println("Conexion con servidor finalizada.");
        }
    }

    private void esperarSalidaObservador(BufferedReader consola, PrintWriter salida) throws IOException {
        String linea;
        while ((linea = consola.readLine()) != null) {
            if (linea.equalsIgnoreCase("SALIR")) {
                salida.println("SALIR");
                break;
            }
            System.out.println("El observador solo visualiza eventos. Escriba SALIR para cerrar.");
        }
    }

    private String traducirEntradaJugador(String linea) {
        String comando = linea.trim().toUpperCase();
        if (comando.equals("W")) {
            return "MOVER ARRIBA";
        }
        if (comando.equals("S")) {
            return "MOVER ABAJO";
        }
        if (comando.equals("A")) {
            return "MOVER IZQUIERDA";
        }
        if (comando.equals("D")) {
            return "MOVER DERECHA";
        }
        return linea;
    }

    private void imprimirAyuda(boolean permiteEnviarComandos) {
        System.out.println("Conectado. Escriba SALIR para cerrar.");
        if (permiteEnviarComandos) {
            System.out.println("Jugador: use W/A/S/D o comandos como MOVER DERECHA.");
            System.out.println("Admin opcional: ADMIN CREAR_FANTASMA 401 4 3 NARANJA 1");
        } else {
            System.out.println("Observador: recibira eventos del servidor; no puede mover a PaCE Man.");
        }
    }
}
