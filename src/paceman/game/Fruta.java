package paceman.game;

public class Fruta extends Consumible {
    private final String nombre;

    public Fruta(int id, Posicion posicion, String nombre, int valorPuntos) {
        super(id, posicion, valorPuntos);
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
