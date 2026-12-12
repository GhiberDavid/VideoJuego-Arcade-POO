package cubos.modelo;

import cubos.modelo.puntajes.TablaPuntajes;

/** Estado general del programa: pantalla actual, partida en curso y puntajes. */
public class EstadoAplicacion {
    public enum Pantalla { MENU, AYUDA, PUNTAJES, JUGANDO, PAUSA, FIN }

    public static final int LARGO_NOMBRE = 12;

    private final TablaPuntajes tabla;
    private final StringBuilder nombre = new StringBuilder();
    private Pantalla pantalla = Pantalla.MENU;
    private Juego juego;
    private boolean pendienteDeGuardar;
    private String aviso = "";

    public EstadoAplicacion(TablaPuntajes tabla) {
        this.tabla = tabla;
    }

    public void nuevaPartida() {
        juego = new Juego();
        pantalla = Pantalla.JUGANDO;
        aviso = "";
        pendienteDeGuardar = false;
    }

    /** Se llama cuando el jugador pierde todas las vidas. */
    public void terminarPartida() {
        pantalla = Pantalla.FIN;
        pendienteDeGuardar = tabla.califica(juego.getPuntos());
    }

    public void escribir(char c) {
        boolean valido = Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-';
        if (pendienteDeGuardar && valido && nombre.length() < LARGO_NOMBRE) {
            nombre.append(c);
        }
    }

    public void borrar() {
        if (nombre.length() > 0) {
            nombre.deleteCharAt(nombre.length() - 1);
        }
    }

    public void guardarPuntaje() {
        if (!pendienteDeGuardar) {
            return;
        }
        String limpio = nombre.toString().trim();
        boolean guardado = tabla.registrar(limpio.isEmpty() ? "Jugador" : limpio,
                juego.getPuntos(), juego.getOleada());
        pendienteDeGuardar = false;
        aviso = guardado ? "" : "No se pudo escribir puntajes.dat";
        pantalla = Pantalla.PUNTAJES;
    }

    public void irA(Pantalla nueva) { this.pantalla = nueva; }
    public Pantalla getPantalla() { return pantalla; }
    public Juego getJuego() { return juego; }
    public TablaPuntajes getTabla() { return tabla; }
    public String getNombre() { return nombre.toString(); }
    public boolean isPendienteDeGuardar() { return pendienteDeGuardar; }
    public String getAviso() { return aviso; }
}
