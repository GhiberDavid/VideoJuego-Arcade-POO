package cubos.modelo;

import cubos.modelo.entidades.Cubo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Construye la formación de cubos de cada oleada, cada vez más difícil. */
public class GeneradorOleadas {
    private static final double PROBABILIDAD_HUECO = 0.28;

    private final Random azar;

    public GeneradorOleadas(Random azar) {
        this.azar = azar;
    }

    public static double velocidad(int oleada) {
        return Math.min(32, 14 + 1.5 * oleada);
    }

    public static int vidaBase(int oleada) {
        return 2 + oleada;
    }

    public static int filas(int oleada) {
        return Math.min(8, 2 + (oleada + 1) / 2);
    }

    public List<Cubo> generar(int oleada) {
        List<Cubo> cubos = new ArrayList<>();
        double velocidad = velocidad(oleada);
        int vidaBase = vidaBase(oleada);
        int filas = filas(oleada);
        double yPrimeraFila = 190;

        for (int fila = 0; fila < filas; fila++) {
            double y = yPrimeraFila - fila * Config.CELDA;
            int enFila = 0;
            for (int col = 0; col < Config.COLUMNAS; col++) {
                boolean ultimaColumna = col == Config.COLUMNAS - 1;
                // Dejamos huecos al azar, pero ninguna fila puede quedar vacía.
                if (azar.nextDouble() < PROBABILIDAD_HUECO && !(ultimaColumna && enFila == 0)) {
                    continue;
                }
                double x = Config.MARGEN + Config.CELDA * col + Config.CELDA / 2;
                int vida = Math.max(1, (int) Math.round(vidaBase * (0.5 + azar.nextDouble())));
                cubos.add(new Cubo(x, y, vida, velocidad));
                enFila++;
            }
        }
        return cubos;
    }
}
