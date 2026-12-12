package cubos.modelo;

/** Algo que ocurrió en el juego y que la vista puede representar con efectos. */
public class Evento {
    public enum Tipo { IMPACTO, DESTRUIDO, EXPLOSION, TEXTO, DANO }

    private final Tipo tipo;
    private final double x;
    private final double y;
    private final String texto;

    public Evento(Tipo tipo, double x, double y, String texto) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.texto = texto;
    }

    public Tipo getTipo() { return tipo; }
    public double getX() { return x; }
    public double getY() { return y; }
    public String getTexto() { return texto; }
}
