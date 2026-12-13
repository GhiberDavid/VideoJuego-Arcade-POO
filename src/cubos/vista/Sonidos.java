package cubos.vista;

import cubos.modelo.EstadoAplicacion.Pantalla;
import cubos.modelo.Evento;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Música de fondo y efectos de sonido. Igual que el dibujo, el sonido es una forma de
 * mostrar el modelo, por eso vive en la vista. Si el equipo no tiene audio, el juego
 * sigue funcionando en silencio.
 */
public class Sonidos {
    /** Volumen de la música en decibelios: alta en los menús, de fondo durante la partida. */
    private static final float MUSICA_MENU_DB = -2f;
    private static final float MUSICA_JUEGO_DB = -15f;
    private static final float IMPACTO_DB = -12f;
    private static final float DESTRUCCION_DB = -5f;
    /** Velocidad del cambio de volumen de la música (dB por segundo). */
    private static final float VELOCIDAD_FUNDIDO = 25f;
    /** Copias de cada efecto, para que puedan sonar varios a la vez. */
    private static final int COPIAS = 4;
    /** Separación mínima entre dos sonidos iguales, para no saturar con muchas balas. */
    private static final long SEPARACION_IMPACTO_NS = 60_000_000L;
    private static final long SEPARACION_DESTRUCCION_NS = 45_000_000L;

    private Clip musica;
    private FloatControl volumenMusica;
    private final Clip[] impactos = new Clip[COPIAS];
    private final Clip[] destrucciones = new Clip[COPIAS];
    private int siguienteImpacto;
    private int siguienteDestruccion;
    private long ultimoImpacto;
    private long ultimaDestruccion;
    private float volumenActual = MUSICA_MENU_DB;
    private boolean disponible;
    private boolean silenciado;

    public Sonidos() {
        try {
            musica = cargar("musica.wav", MUSICA_MENU_DB);
            if (musica.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumenMusica = (FloatControl) musica.getControl(FloatControl.Type.MASTER_GAIN);
            }
            for (int i = 0; i < COPIAS; i++) {
                impactos[i] = cargar("impacto.wav", IMPACTO_DB);
                destrucciones[i] = cargar("destruccion.wav", DESTRUCCION_DB);
            }
            disponible = true;
            musica.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                 | IllegalArgumentException | SecurityException e) {
            System.err.println("Sonido desactivado: " + e.getMessage());
            disponible = false;
        }
    }

    /**
     * Busca el archivo primero dentro del programa (por ejemplo, en el .jar) y si no,
     * en la carpeta recursos/sonidos del proyecto.
     */
    private static Clip cargar(String nombre, float volumenDb)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        InputStream recurso = Sonidos.class.getResourceAsStream("/sonidos/" + nombre);
        AudioInputStream audio;
        if (recurso != null) {
            audio = AudioSystem.getAudioInputStream(new BufferedInputStream(recurso));
        } else {
            File archivo = new File("recursos/sonidos/" + nombre);
            if (!archivo.exists()) {
                throw new IOException("No se encontró " + archivo.getPath());
            }
            audio = AudioSystem.getAudioInputStream(archivo);
        }
        Clip clip = AudioSystem.getClip();
        try {
            clip.open(audio);
        } finally {
            audio.close();
        }
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            control.setValue(limitar(control, volumenDb));
        }
        return clip;
    }

    /** Reproduce los efectos que correspondan a lo que pasó en la partida. */
    public void procesar(List<Evento> eventos) {
        if (!disponible || silenciado) {
            return;
        }
        boolean impacto = false;
        boolean destruccion = false;
        for (Evento e : eventos) {
            impacto |= e.getTipo() == Evento.Tipo.IMPACTO;
            destruccion |= e.getTipo() == Evento.Tipo.DESTRUIDO;
        }
        long ahora = System.nanoTime();
        // Si en el mismo instante se destruye un cubo, ese sonido tapa al del impacto.
        if (destruccion && ahora - ultimaDestruccion >= SEPARACION_DESTRUCCION_NS) {
            ultimaDestruccion = ahora;
            tocar(destrucciones[siguienteDestruccion]);
            siguienteDestruccion = (siguienteDestruccion + 1) % COPIAS;
        } else if (impacto && ahora - ultimoImpacto >= SEPARACION_IMPACTO_NS) {
            ultimoImpacto = ahora;
            tocar(impactos[siguienteImpacto]);
            siguienteImpacto = (siguienteImpacto + 1) % COPIAS;
        }
    }

    private static void tocar(Clip clip) {
        clip.stop();
        clip.flush();
        clip.setFramePosition(0);
        clip.start();
    }

    /** Ajusta poco a poco el volumen de la música según la pantalla en la que se está. */
    public void actualizar(Pantalla pantalla, double dt) {
        if (!disponible || volumenMusica == null) {
            return;
        }
        boolean enPartida = pantalla == Pantalla.JUGANDO || pantalla == Pantalla.PAUSA
                || pantalla == Pantalla.FIN;
        float objetivo = enPartida ? MUSICA_JUEGO_DB : MUSICA_MENU_DB;
        float paso = (float) (VELOCIDAD_FUNDIDO * dt);
        if (Math.abs(objetivo - volumenActual) <= paso) {
            volumenActual = objetivo;
        } else {
            volumenActual += Math.signum(objetivo - volumenActual) * paso;
        }
        volumenMusica.setValue(limitar(volumenMusica, volumenActual));
    }

    /** Activa o desactiva todo el sonido. */
    public void alternarSilencio() {
        if (!disponible) {
            return;
        }
        silenciado = !silenciado;
        if (silenciado) {
            musica.stop();
        } else {
            musica.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    private static float limitar(FloatControl control, float valor) {
        return Math.max(control.getMinimum(), Math.min(control.getMaximum(), valor));
    }

    public boolean estaDisponible() { return disponible; }
    public boolean estaSilenciado() { return silenciado; }
}
