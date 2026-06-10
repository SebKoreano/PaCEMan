package paceman.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorSocket {
    private final int puerto;
    private final ServidorJuego servidorJuego;

    public ServidorSocket(int puerto, ServidorJuego servidorJuego) {
        this.puerto = puerto;
        this.servidorJuego = servidorJuego;
    }

    public void iniciar() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor PaCE Man escuchando en puerto " + puerto + ".");
            while (true) {
                Socket socketCliente = serverSocket.accept();
                System.out.println("Cliente conectado desde " + socketCliente.getRemoteSocketAddress() + ".");
                Thread hiloCliente = new Thread(new ManejadorCliente(socketCliente, servidorJuego));
                hiloCliente.start();
            }
        }
    }
}
