package cubos.modelo.puntajes;

/** Una fila de la tabla de puntajes. */
public class Puntaje implements Comparable<Puntaje> {
    private final String nombre;
    private final int puntos;
    private final int oleada;
    private final long fecha;

    public Puntaje(String nombre, int puntos, int oleada, long fecha) {
        this.nombre = nombre;
        this.puntos = puntos;
        this.oleada = oleada;
        this.fecha = fecha;
    }

    /** Orden: primero el mayor puntaje; en empate, el más antiguo. */
    @Override
    public int compareTo(Puntaje otro) {
        int porPuntos = Integer.compare(otro.puntos, puntos);
        return porPuntos != 0 ? porPuntos : Long.compare(fecha, otro.fecha);
    }

    public String getNombre() { return nombre; }
    public int getPuntos() { return puntos; }
    public int getOleada() { return oleada; }
    public long getFecha() { return fecha; }
}
