package cubos.modelo;

import cubos.modelo.entidades.Cubo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Prepara los cubos de cada oleada. Los cubos no se ponen en fila: el juego los va
 * soltando uno a uno desde arriba, en posiciones al azar.
 */
public class GeneradorOleadas {
    private final Random azar;

    public GeneradorOleadas(Random azar) {
        this.azar = azar;
    }

    /** Cantidad de cubos de la oleada. */
    public static int cantidad(int oleada) {
        return Math.min(40, 6 + 3 * oleada);
    }

    /** Segundos entre la aparición de un cubo y el siguiente. */
    public static double intervalo(int oleada) {
        return Math.max(0.6, 2.2 - 0.15 * oleada);
    }

    /** Velocidad media de bajada. */
    public static double velocidadBajada(int oleada) {
        return Math.min(32, 14 + 1.5 * oleada);
    }

    /** Velocidad lateral máxima: casi nada al principio, más en oleadas altas. */
    public static double deriva(int oleada) {
        return Math.min(45, 4 + 4 * oleada);
    }

    public static int vidaBase(int oleada) {
        return 2 + oleada;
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

    public double xAlAzar() {
        return Config.LADO_CUBO / 2 + azar.nextDouble() * (Config.ANCHO - Config.LADO_CUBO);
    }
}
