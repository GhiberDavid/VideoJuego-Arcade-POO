package cubos.modelo;

import cubos.modelo.entidades.Cubo;
import cubos.modelo.entidades.MiniJefe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Prepara los cubos de cada oleada. Los cubos no se ponen en fila: el juego suelta una
 * tanda grande al empezar y luego grupos desde arriba, en posiciones al azar.
 */
public class GeneradorOleadas {
    /** Cuánto se multiplica la vida de los cubos de una oleada a la siguiente. */
    static final double CRECIMIENTO_VIDA = 1.32;
    /** Cada cuántas oleadas aparecen mini jefes. */
    public static final int CADA_MINI_JEFE = 5;

    private final Random azar;

    public GeneradorOleadas(Random azar) {
        this.azar = azar;
    }

    /** Cantidad de cubos de la oleada. */
    public static int cantidad(int oleada) {
        return Math.min(130, 20 + 6 * oleada);
    }

    /** Cubos que salen de golpe al empezar la oleada. */
    public static int tandaInicial(int oleada) {
        return Math.min(14, 7 + oleada);
    }

    /** Segundos entre un grupo de cubos y el siguiente. */
    public static double intervalo(int oleada) {
        return Math.max(0.3, 1.1 - 0.035 * oleada - 0.0025 * oleada * oleada);
    }

    /** Máximo de cubos que salen juntos. */
    public static int grupoMaximo(int oleada) {
        return Math.min(6, 3 + oleada / 3);
    }

    /** Velocidad media de bajada. Crece cada vez más rápido: en las oleadas altas vuelan. */
    public static double velocidadBajada(int oleada) {
        return Math.min(105, 22 + 2.5 * oleada + 0.35 * oleada * oleada);
    }

    /** Velocidad lateral máxima: poca al principio, más en oleadas altas. */
    public static double deriva(int oleada) {
        return Math.min(85, 8 + 4 * oleada + 0.2 * oleada * oleada);
    }

    /** Vida típica de un cubo. Crece bastante porque la nave también mejora en cada oleada. */
    public static int vidaBase(int oleada) {
        return (int) Math.round(2.5 * Math.pow(CRECIMIENTO_VIDA, oleada - 1));
    }

    /** Mini jefes de la oleada: uno en la 5, dos en la 10, etc. */
    public static int miniJefes(int oleada) {
        return oleada % CADA_MINI_JEFE == 0 ? oleada / CADA_MINI_JEFE : 0;
    }

    /** Vida de un mini jefe: muchas veces la de un cubo normal de la oleada. */
    public static int vidaMiniJefe(int oleada) {
        return vidaBase(oleada) * 12;
    }

    /**
     * Lista de cubos listos para soltar, en orden de salida. Los mini jefes se
     * reparten entre los cubos normales para que no lleguen todos juntos.
     */
    public List<Cubo> generar(int oleada) {
        List<Cubo> cubos = new ArrayList<>();
        for (int i = 0; i < cantidad(oleada); i++) {
            int vida = Math.max(1, (int) Math.round(vidaBase(oleada) * (0.5 + azar.nextDouble())));
            double vx = (azar.nextDouble() * 2 - 1) * deriva(oleada);
            double vy = velocidadBajada(oleada) * (0.8 + 0.4 * azar.nextDouble());
            cubos.add(new Cubo(Config.ANCHO / 2.0, 0, vida, vx, vy));
        }
        int jefes = miniJefes(oleada);
        for (int k = jefes; k >= 1; k--) {
            double vx = (azar.nextDouble() * 2 - 1) * deriva(oleada) * 0.4;
            double vy = velocidadBajada(oleada) * 0.55;
            int posicion = (int) ((long) cubos.size() * k / (jefes + 1));
            cubos.add(posicion, new MiniJefe(Config.ANCHO / 2.0, 0, vidaMiniJefe(oleada), vx, vy));
        }
        return cubos;
    }

    /** Cuántos cubos salen en el próximo grupo (al menos 2). */
    public int tamanoGrupo(int oleada) {
        return 2 + azar.nextInt(grupoMaximo(oleada) - 1);
    }

    /** Posición horizontal al azar para un cubo de ese lado, sin salirse de la pantalla. */
    public double xAlAzar(double lado) {
        return lado / 2 + azar.nextDouble() * (Config.ANCHO - lado);
    }
}
