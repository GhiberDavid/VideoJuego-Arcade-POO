package cubos.controlador;

import cubos.modelo.EstadoAplicacion;
import cubos.modelo.EstadoAplicacion.Pantalla;
import cubos.modelo.Evento;
import cubos.modelo.Juego;
import cubos.vista.Accion;
import cubos.vista.Boton;
import cubos.vista.PanelJuego;
import cubos.vista.Sonidos;

import java.awt.Point;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.Timer;

/**
 * Traduce teclado y ratón en cambios del modelo y marca el ritmo del juego.
 * Todo corre en el hilo de Swing, así que no hay problemas de concurrencia.
 */
public class ControladorJuego {
    private static final double PASO = 1.0 / 60;
    /** Pequeña espera antes de poder elegir mejora, para no elegir sin querer. */
    private static final double ESPERA_ANTES_DE_ELEGIR = 0.6;

    private final EstadoAplicacion estado;
    private final PanelJuego panel;
    private final Sonidos sonidos;
    private final Timer reloj;
    private long ultimoInstante;
    private double acumulado;
    private double tiempoEnMejora;
    private boolean izquierda;
    private boolean derecha;
    private boolean arriba;
    private boolean abajo;

    public ControladorJuego(EstadoAplicacion estado, PanelJuego panel, Sonidos sonidos) {
        this.estado = estado;
        this.panel = panel;
        this.sonidos = sonidos;
        this.reloj = new Timer(15, e -> ciclo());
        conectarTeclado();
        conectarRaton();
    }

    public void iniciar() {
        ultimoInstante = System.nanoTime();
        reloj.start();
    }

    private void ciclo() {
        long ahora = System.nanoTime();
        // Se limita el salto para que un tirón del sistema no teletransporte los cubos.
        acumulado += Math.min(0.1, (ahora - ultimoInstante) / 1e9);
        ultimoInstante = ahora;
        while (acumulado >= PASO) {
            avanzar(PASO);
            acumulado -= PASO;
        }
        panel.repaint();
    }

    private void avanzar(double dt) {
        Pantalla pantalla = estado.getPantalla();
        sonidos.actualizar(pantalla, dt);
        if (pantalla != Pantalla.PAUSA) {
            panel.avanzarAnimacion(dt);
            panel.getEfectos().actualizar(dt);
        }
        if (pantalla != Pantalla.JUGANDO) {
            return;
        }
        Juego juego = estado.getJuego();
        juego.getNave().setDireccion((derecha ? 1 : 0) - (izquierda ? 1 : 0),
                (abajo ? 1 : 0) - (arriba ? 1 : 0));
        juego.actualizar(dt);
        List<Evento> eventos = juego.extraerEventos();
        panel.getEfectos().procesar(eventos);
        sonidos.procesar(eventos);
        tiempoEnMejora = juego.getFase() == Juego.Fase.ELIGIENDO_MEJORA ? tiempoEnMejora + dt : 0;
        if (juego.getFase() == Juego.Fase.TERMINADO) {
            estado.terminarPartida();
        }
    }

    private void ejecutar(Accion accion) {
        switch (accion) {
            case JUGAR:
                panel.getEfectos().limpiar();
                estado.nuevaPartida();
                break;
            case PUNTAJES:
                estado.irA(Pantalla.PUNTAJES);
                break;
            case AYUDA:
                estado.irA(Pantalla.AYUDA);
                break;
            case MENU:
                panel.getEfectos().limpiar();
                estado.irA(Pantalla.MENU);
                break;
            case CONTINUAR:
                estado.irA(Pantalla.JUGANDO);
                break;
            case TERMINAR:
                // Abandonar también cuenta como fin de partida: el puntaje se puede guardar.
                estado.getJuego().abandonar();
                estado.terminarPartida();
                break;
            case MEJORA_1:
                elegir(0);
                break;
            case MEJORA_2:
                elegir(1);
                break;
            case MEJORA_3:
                elegir(2);
                break;
            case GUARDAR:
                estado.guardarPuntaje();
                break;
            case SALIR:
                System.exit(0);
                break;
            default:
                break;
        }
    }

    private void elegir(int indice) {
        if (tiempoEnMejora >= ESPERA_ANTES_DE_ELEGIR) {
            tiempoEnMejora = 0;
            estado.getJuego().elegirMejora(indice);
        }
    }

    private void pausar() {
        if (estado.getPantalla() == Pantalla.JUGANDO
                && estado.getJuego().getFase() != Juego.Fase.TERMINADO) {
            estado.irA(Pantalla.PAUSA);
        }
    }

    private void conectarTeclado() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // El nombre se escribe aquí (y no en keyTyped) para que la letra de la tecla
                // que llevó a esta pantalla, como la M de "Terminar partida", no se cuele.
                if (estado.getPantalla() == Pantalla.FIN && e.getKeyChar() != KeyEvent.CHAR_UNDEFINED) {
                    estado.escribir(e.getKeyChar());
                }
                teclaPresionada(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int tecla = e.getKeyCode();
                if (tecla == KeyEvent.VK_LEFT || tecla == KeyEvent.VK_A) izquierda = false;
                if (tecla == KeyEvent.VK_RIGHT || tecla == KeyEvent.VK_D) derecha = false;
                if (tecla == KeyEvent.VK_UP || tecla == KeyEvent.VK_W) arriba = false;
                if (tecla == KeyEvent.VK_DOWN || tecla == KeyEvent.VK_S) abajo = false;
            }

        });
        panel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // Si la ventana pierde el foco, no llega el "soltar tecla".
                izquierda = false;
                derecha = false;
                arriba = false;
                abajo = false;
                pausar();
            }
        });
    }

    private void teclaPresionada(int tecla) {
        // La N activa o quita el sonido en cualquier pantalla, salvo mientras se escribe el nombre.
        if (tecla == KeyEvent.VK_N && !estado.isPendienteDeGuardar()) {
            sonidos.alternarSilencio();
        }
        if (tecla == KeyEvent.VK_LEFT || tecla == KeyEvent.VK_A) izquierda = true;
        if (tecla == KeyEvent.VK_RIGHT || tecla == KeyEvent.VK_D) derecha = true;
        if (tecla == KeyEvent.VK_UP || tecla == KeyEvent.VK_W) arriba = true;
        if (tecla == KeyEvent.VK_DOWN || tecla == KeyEvent.VK_S) abajo = true;

        boolean enter = tecla == KeyEvent.VK_ENTER;
        boolean escape = tecla == KeyEvent.VK_ESCAPE;
        switch (estado.getPantalla()) {
            case MENU:
                if (enter) ejecutar(Accion.JUGAR);
                else if (tecla == KeyEvent.VK_T) ejecutar(Accion.PUNTAJES);
                else if (tecla == KeyEvent.VK_H) ejecutar(Accion.AYUDA);
                else if (escape) ejecutar(Accion.SALIR);
                break;
            case AYUDA:
            case PUNTAJES:
                if (escape || enter) ejecutar(Accion.MENU);
                break;
            case JUGANDO:
                if (escape || tecla == KeyEvent.VK_P) pausar();
                else if (tecla == KeyEvent.VK_1 || tecla == KeyEvent.VK_NUMPAD1) ejecutar(Accion.MEJORA_1);
                else if (tecla == KeyEvent.VK_2 || tecla == KeyEvent.VK_NUMPAD2) ejecutar(Accion.MEJORA_2);
                else if (tecla == KeyEvent.VK_3 || tecla == KeyEvent.VK_NUMPAD3) ejecutar(Accion.MEJORA_3);
                break;
            case PAUSA:
                if (escape || tecla == KeyEvent.VK_P) ejecutar(Accion.CONTINUAR);
                else if (tecla == KeyEvent.VK_M) ejecutar(Accion.TERMINAR);
                break;
            case FIN:
                if (estado.isPendienteDeGuardar()) {
                    if (enter) ejecutar(Accion.GUARDAR);
                    else if (tecla == KeyEvent.VK_BACK_SPACE) estado.borrar();
                } else {
                    if (enter) ejecutar(Accion.JUGAR);
                    else if (escape) ejecutar(Accion.MENU);
                }
                break;
            default:
                break;
        }
    }

    private void conectarRaton() {
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                Point punto = panel.aMundo(e.getPoint());
                for (Boton boton : panel.botones()) {
                    if (boton.getZona().contains(punto)) {
                        ejecutar(boton.getAccion());
                        return;
                    }
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mover(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mover(e);
            }

            private void mover(MouseEvent e) {
                Point punto = panel.aMundo(e.getPoint());
                panel.setCursor(punto);
                if (estado.getPantalla() == Pantalla.JUGANDO) {
                    estado.getJuego().getNave().setObjetivo(punto.x, punto.y);
                }
            }
        };
        panel.addMouseListener(raton);
        panel.addMouseMotionListener(raton);
    }
}
