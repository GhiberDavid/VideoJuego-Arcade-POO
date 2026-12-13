package cubos.modelo.entidades;

import cubos.modelo.Config;

/** La nave del jugador. Se mueve libremente en todas las direcciones. */
public class Nave extends Entidad {
    private static final double VELOCIDAD_TECLADO = 430;
    private static final double VELOCIDAD_RATON = 1100;
    public static final double DURACION_INVENCIBLE = 1.5;
    /** La zona que cuenta para los choques es algo más chica que el dibujo, para que sea justo. */
    private static final double ANCHO_CHOQUE = 28;
    private static final double ALTO_CHOQUE = 34;

    private double objetivoX;
    private double objetivoY;
    private int direccionX;
    private int direccionY;
    private double invencible;

    public Nave() {
        super(Config.ANCHO / 2.0, Config.Y_NAVE, 40, 46);
        objetivoX = x;
        objetivoY = y;
    }

    /** Dirección del teclado: cada componente vale -1, 0 o 1. */
    public void setDireccion(int dx, int dy) {
        this.direccionX = dx;
        this.direccionY = dy;
    }

    /** Punto al que debe ir la nave (ratón). */
    public void setObjetivo(double ox, double oy) {
        this.objetivoX = limitarX(ox);
        this.objetivoY = limitarY(oy);
    }

    @Override
    public void actualizar(double dt) {
        invencible = Math.max(0, invencible - dt);
        if (direccionX != 0 || direccionY != 0) {
            // En diagonal se normaliza para no ir más rápido que en línea recta.
            double largo = Math.hypot(direccionX, direccionY);
            x = limitarX(x + direccionX / largo * VELOCIDAD_TECLADO * dt);
            y = limitarY(y + direccionY / largo * VELOCIDAD_TECLADO * dt);
            objetivoX = x;
            objetivoY = y;
        } else {
            double dx = objetivoX - x;
            double dy = objetivoY - y;
            double distancia = Math.hypot(dx, dy);
            double paso = VELOCIDAD_RATON * dt;
            if (distancia <= paso) {
                x = objetivoX;
                y = objetivoY;
            } else {
                x += dx / distancia * paso;
                y += dy / distancia * paso;
            }
        }
    }

    /** true si la nave toca la entidad (usa la zona de choque reducida). */
    public boolean toca(Entidad otra) {
        return Math.abs(x - otra.getX()) * 2 < ANCHO_CHOQUE + otra.getAncho()
                && Math.abs(y - otra.getY()) * 2 < ALTO_CHOQUE + otra.getAlto();
    }

    /** Se llama al perder una vida: la nave queda invencible un momento. */
    public void recibirGolpe() {
        invencible = DURACION_INVENCIBLE;
    }

    public boolean esInvencible() { return invencible > 0; }
    public double getTiempoInvencible() { return invencible; }

    private double limitarX(double valor) {
        return Math.max(ancho / 2, Math.min(Config.ANCHO - ancho / 2, valor));
    }

    private double limitarY(double valor) {
        double minimo = Config.ALTO_MARCADOR + alto / 2 + 4;
        double maximo = Config.ALTO - alto / 2 - 4;
        return Math.max(minimo, Math.min(maximo, valor));
    }
}
