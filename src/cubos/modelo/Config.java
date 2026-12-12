package cubos.modelo;

/** Constantes del juego. Las medidas están en "unidades de mundo", no en píxeles de pantalla. */
public final class Config {
    public static final int ANCHO = 480;
    public static final int ALTO = 800;

    public static final int COLUMNAS = 7;
    public static final double CELDA = 64;
    public static final double LADO_CUBO = 56;
    public static final double MARGEN = (ANCHO - COLUMNAS * CELDA) / 2.0;

    public static final double Y_NAVE = 735;
    /** Si un cubo cruza esta línea, el jugador pierde una vida. */
    public static final double LINEA_DEFENSA = 690;

    public static final int VIDAS_INICIALES = 3;

    private Config() { }
}
