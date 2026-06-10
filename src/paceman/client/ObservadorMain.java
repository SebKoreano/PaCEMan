package paceman.client;

import java.io.IOException;

public class ObservadorMain {
    private static final String HOST_DEFAULT = "localhost";
    private static final int PUERTO_DEFAULT = 5000;

    public static void main(String[] args) throws IOException {
        String nombre = args.length > 0 ? args[0] : "Observador";
        String host = args.length > 1 ? args[1] : HOST_DEFAULT;
        int puerto = args.length > 2 ? Integer.parseInt(args[2]) : PUERTO_DEFAULT;

        ClienteSocket clienteSocket = new ClienteSocket(host, puerto);
        clienteSocket.iniciar("REGISTRAR OBSERVADOR " + nombre, false);
    }
}
