package paceman.communication;

import java.util.HashMap;
import java.util.Map;
import paceman.enums.TipoComando;

public class ComandoAdministrador {
    private final TipoComando tipo;
    private final Map<String, String> datos;

    public ComandoAdministrador(TipoComando tipo) {
        this.tipo = tipo;
        this.datos = new HashMap<>();
    }

    public TipoComando getTipo() {
        return tipo;
    }

    public ComandoAdministrador agregarDato(String clave, String valor) {
        datos.put(clave, valor);
        return this;
    }

    public String getDato(String clave) {
        return datos.get(clave);
    }

    public int getEntero(String clave) {
        return Integer.parseInt(datos.get(clave));
    }

    @Override
    public String toString() {
        return tipo + " " + datos;
    }
}
