package cubos.modelo;

import cubos.modelo.entidades.Cubo;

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

    private final Random azar;

    public GeneradorOleadas(Random azar) {
        this.azar = azar;
    }

    /** Cantidad de cubos de la oleada. */
    public static int cantidad(int oleada) {
        return Math.min(150, 22 + 7 * oleada);
    }

    /** Cubos que salen de golpe al empezar la oleada. */
    public static int tandaInicial(int oleada) {
        return Math.min(14, 7 + oleada);
    }

    /** Segundos entre un grupo de cubos y el siguiente. */
    public static double intervalo(int oleada) {
        return Math.max(0.35, 1.1 - 0.05 * oleada);
    }

    /** Máximo de cubos que salen juntos. */
    public static int grupoMaximo(int oleada) {
        return Math.min(7, 3 + oleada / 2);
    }

    /** Velocidad media de bajada. */
    public static double velocidadBajada(int oleada) {
        return Math.min(85, 24 + 3.5 * oleada);
    }

    /** Velocidad lateral máxima: poca al principio, más en oleadas altas. */
    public static double deriva(int oleada) {
        return Math.min(65, 8 + 4.5 * oleada);
    }

    /** Vida típica de un cubo. Crece bastante porque la nave también mejora en cada oleada. */
    public static int vidaBase(int oleada) {
        return (int) Math.round(2.5 * Math.pow(CRECIMIENTO_VIDA, oleada - 1));
    }

    /** Lista de cubos listos para soltar, todos justo encima de la pantalla. */
    public List<Cubo> generar(int oleada) {
        List<Cubo> cubos = new ArrayList<>();
        for (int i = 0; i < cantidad(oleada); i++) {
            int vida = Math.max(1, (int) Math.round(vidaBase(oleada) * (0.5 + azar.nextDouble())));
            double vx = (azar.nextDouble() * 2 - 1) * deriva(oleada);
            double vy = velocidadBajada(oleada) * (0.8 + 0.4 * azar.nextDouble());
            cubos.add(new Cubo(xAlAzar(), Config.ALTO_MARCADOR - Config.LADO_CUBO / 2, vida, vx, vy));
        }
        return cubos;
    }

    /** Cuántos cubos salen en el próximo grupo (al menos 2). */
    public int tamanoGrupo(int oleada) {
        return 2 + azar.nextInt(grupoMaximo(oleada) - 1);
    }

    public double xAlAzar() {
        return Config.LADO_CUBO / 2 + azar.nextDouble() * (Config.ANCHO - Config.LADO_CUBO);
    }
}
