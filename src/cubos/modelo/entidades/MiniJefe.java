package cubos.modelo.entidades;

import cubos.modelo.Config;

/**
 * Cubo grande y muy resistente que aparece cada pocas oleadas. Es más lento que los
 * cubos normales y no se destruye al chocar con la nave.
 */
public class MiniJefe extends Cubo {
    public static final double LADO = Config.LADO_CUBO * 2;

    public MiniJefe(double x, double y, int vida, double velocidadX, double velocidadY) {
        super(x, y, LADO, vida, velocidadX, velocidadY);
    }

    @Override
    public boolean sobreviveAlChoque() {
        return true;
    }
}
