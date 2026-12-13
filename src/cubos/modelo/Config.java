package cubos.modelo;

/** Constantes del juego. Las medidas están en "unidades de mundo", no en píxeles de pantalla. */
public final class Config {
    public static final int ANCHO = 480;
    public static final int ALTO = 800;

    /** Alto de la barra de información de arriba. */
    public static final int ALTO_MARCADOR = 46;

    public static final double LADO_CUBO = 56;
    /** Espacio mínimo que se deja entre dos cubos. */
    public static final double SEPARACION_CUBOS = 6;

    /** Posición inicial de la nave. */
    public static final double Y_NAVE = 735;
    /** Si un cubo cruza esta línea, el jugador pierde una vida. */
    public static final double LINEA_DEFENSA = 690;

    public static final int VIDAS_INICIALES = 3;
    public static final int VIDAS_MAXIMAS = 5;

    private Config() { }
}
