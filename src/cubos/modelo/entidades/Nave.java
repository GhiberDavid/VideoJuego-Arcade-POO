package cubos.modelo.entidades;

import cubos.modelo.Config;

/** La nave del jugador. Solo se mueve en horizontal. */
public class Nave extends Entidad {
    private static final double VELOCIDAD_TECLADO = 430;
    private static final double VELOCIDAD_RATON = 1100;

    private double objetivoX;
    private int direccion;

    public Nave() {
        super(Config.ANCHO / 2.0, Config.Y_NAVE, 40, 46);
        objetivoX = x;
    }

    /** -1 izquierda, 0 quieta, 1 derecha (teclado). */
    public void setDireccion(int direccion) {
        this.direccion = direccion;
    }

    /** Posición a la que debe ir la nave (ratón). */
    public void setObjetivoX(double objetivo) {
        this.objetivoX = limitar(objetivo);
    }

    @Override
    public void actualizar(double dt) {
        if (direccion != 0) {
            x = limitar(x + direccion * VELOCIDAD_TECLADO * dt);
            objetivoX = x;
        } else {
            double paso = VELOCIDAD_RATON * dt;
            double diferencia = objetivoX - x;
            x = Math.abs(diferencia) <= paso ? objetivoX : x + Math.signum(diferencia) * paso;
        }
    }

    private double limitar(double valor) {
        return Math.max(ancho / 2, Math.min(Config.ANCHO - ancho / 2, valor));
    }
}
