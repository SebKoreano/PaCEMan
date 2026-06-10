package paceman.server;

import java.io.IOException;

public class ServidorMain {
    private static final int PUERTO_DEFAULT = 5000;

    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : PUERTO_DEFAULT;
        ServidorJuego servidorJuego = new ServidorJuego();
        new ServidorSocket(puerto, servidorJuego).iniciar();
    }
}
