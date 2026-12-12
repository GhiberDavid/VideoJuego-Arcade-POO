package cubos.modelo.entidades;

/** Clase base de todo lo que tiene posición en el mundo. (x, y) es el centro. */
public abstract class Entidad {
    protected double x;
    protected double y;
    protected final double ancho;
    protected final double alto;
    private boolean viva = true;

    protected Entidad(double x, double y, double ancho, double alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    /** Avanza la simulación dt segundos. */
    public abstract void actualizar(double dt);

    public boolean colisionaCon(Entidad otra) {
        return Math.abs(x - otra.x) * 2 < ancho + otra.ancho
                && Math.abs(y - otra.y) * 2 < alto + otra.alto;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getAncho() { return ancho; }
    public double getAlto() { return alto; }
    public boolean estaViva() { return viva; }
    public void eliminar() { viva = false; }
}
