package cubos.modelo;

import cubos.modelo.entidades.Bala;
import cubos.modelo.entidades.Cubo;
import cubos.modelo.entidades.Nave;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** Reglas de una partida. No sabe nada de ventanas, teclado ni dibujo. */
public class Juego {
    public enum Fase { JUGANDO, ENTRE_OLEADAS, TERMINADO }

    public static final double INTERVALO_DISPARO = 0.12;
    public static final double VELOCIDAD_BALA = 900;
    public static final double DURACION_DESCANSO = 2.0;
    private static final int INTENTOS_PARA_APARECER = 12;
    private static final int MAX_EVENTOS = 200;

    private final GeneradorOleadas generador;
    private final Nave nave = new Nave();
    private final List<Cubo> cubos = new ArrayList<>();
    private final Deque<Cubo> pendientes = new ArrayDeque<>();
    private final List<Bala> balas = new ArrayList<>();
    private final List<Evento> eventos = new ArrayList<>();

    private Fase fase = Fase.JUGANDO;
    private int oleada;
    private int puntos;
    private int vidas = Config.VIDAS_INICIALES;
    private int combo;
    private double tiempoCombo;
    private double esperaDisparo;
    private double esperaAparicion;
    private double descanso;
    private int vidaTotalOleada;
    private int vidaRestante;
    private boolean perdioVidaEnOleada;

    public Juego() {
        this(new Random());
    }

    public Juego(Random azar) {
        this.generador = new GeneradorOleadas(azar);
        iniciarOleada(1);
    }

    private void iniciarOleada(int numero) {
        oleada = numero;
        cubos.clear();
        balas.clear();
        pendientes.clear();
        pendientes.addAll(generador.generar(numero));
        vidaTotalOleada = 0;
        for (Cubo cubo : pendientes) {
            vidaTotalOleada += cubo.getVida();
        }
        vidaRestante = vidaTotalOleada;
        esperaAparicion = 0;
        perdioVidaEnOleada = false;
        fase = Fase.JUGANDO;
        emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 420, "Oleada " + numero);
    }

    /** Avanza la partida dt segundos. */
    public void actualizar(double dt) {
        if (fase == Fase.TERMINADO) {
            return;
        }
        nave.actualizar(dt);
        if (fase == Fase.ENTRE_OLEADAS) {
            // La nave se puede mover durante el descanso, pero no hay enemigos.
            descanso -= dt;
            if (descanso <= 0) {
                iniciarOleada(oleada + 1);
            }
            return;
        }

        tiempoCombo = Math.max(0, tiempoCombo - dt);
        if (tiempoCombo == 0) {
            combo = 0;
        }
        soltarCubos(dt);
        disparar(dt);
        for (Bala bala : balas) {
            bala.actualizar(dt);
        }
        for (Cubo cubo : cubos) {
            cubo.actualizar(dt);
        }
        separarCubos();
        resolverImpactos();
        revisarChoqueConNave();
        revisarLineaDeDefensa();
        balas.removeIf(b -> !b.estaViva());
        cubos.removeIf(c -> !c.estaViva());

        if (fase == Fase.JUGANDO && cubos.isEmpty() && pendientes.isEmpty()) {
            completarOleada();
        }
    }

    /** Suelta el siguiente cubo pendiente en un lugar libre de la parte de arriba. */
    private void soltarCubos(double dt) {
        if (pendientes.isEmpty()) {
            return;
        }
        // Si no queda ningún cubo en pantalla, el siguiente sale enseguida.
        if (cubos.isEmpty()) {
            esperaAparicion = Math.min(esperaAparicion, 0.3);
        }
        esperaAparicion -= dt;
        if (esperaAparicion > 0) {
            return;
        }
        Cubo nuevo = pendientes.peek();
        for (int intento = 0; intento < INTENTOS_PARA_APARECER; intento++) {
            nuevo.colocarEnX(generador.xAlAzar());
            if (!lugarOcupado(nuevo)) {
                cubos.add(pendientes.poll());
                esperaAparicion = GeneradorOleadas.intervalo(oleada);
                return;
            }
        }
        // No hubo sitio libre: se vuelve a intentar en el próximo paso.
    }

    /** Un lugar está ocupado si hay otro cubo cerca o si la nave está justo debajo. */
    private boolean lugarOcupado(Cubo nuevo) {
        if (Math.abs(nave.getX() - nuevo.getX()) < Config.LADO_CUBO + nave.getAncho()
                && Math.abs(nave.getY() - nuevo.getY()) < 2.5 * Config.LADO_CUBO) {
            return true; // no aparecer encima de la nave: sería un golpe imposible de evitar
        }
        double distanciaMinima = Config.LADO_CUBO + Config.SEPARACION_CUBOS;
        for (Cubo otro : cubos) {
            if (Math.abs(otro.getX() - nuevo.getX()) < distanciaMinima
                    && Math.abs(otro.getY() - nuevo.getY()) < distanciaMinima) {
                return true;
            }
        }
        return false;
    }

    /**
     * Si dos cubos se enciman, se empujan por el lado en que menos se tocan. Si el empuje
     * es de lado, cada uno sigue moviéndose hacia su lado (rebotan entre sí).
     */
    private void separarCubos() {
        double distanciaMinima = Config.LADO_CUBO + Config.SEPARACION_CUBOS;
        for (int i = 0; i < cubos.size(); i++) {
            Cubo a = cubos.get(i);
            for (int j = i + 1; j < cubos.size(); j++) {
                Cubo b = cubos.get(j);
                double solapeX = distanciaMinima - Math.abs(a.getX() - b.getX());
                double solapeY = distanciaMinima - Math.abs(a.getY() - b.getY());
                if (solapeX <= 0 || solapeY <= 0) {
                    continue;
                }
                if (solapeX < solapeY) {
                    double lado = a.getX() >= b.getX() ? 1 : -1;
                    a.desplazar(lado * solapeX / 2, 0);
                    b.desplazar(-lado * solapeX / 2, 0);
                    a.orientarX(lado);
                    b.orientarX(-lado);
                } else {
                    double lado = a.getY() >= b.getY() ? 1 : -1;
                    a.desplazar(0, lado * solapeY / 2);
                    b.desplazar(0, -lado * solapeY / 2);
                }
                a.rebotarEnBordes();
                b.rebotarEnBordes();
            }
        }
    }

    private void disparar(double dt) {
        esperaDisparo -= dt;
        if (esperaDisparo <= 0) {
            esperaDisparo += INTERVALO_DISPARO;
            balas.add(new Bala(nave.getX(), nave.getY() - 28, VELOCIDAD_BALA, 1));
        }
    }

    private void resolverImpactos() {
        for (Bala bala : balas) {
            for (Cubo cubo : cubos) {
                if (bala.estaViva() && cubo.estaViva() && cubo.esVisible() && bala.colisionaCon(cubo)) {
                    bala.eliminar();
                    emitir(Evento.Tipo.IMPACTO, bala.getX(), bala.getY(), null);
                    danar(cubo, bala.getDano());
                }
            }
        }
    }

    private void danar(Cubo cubo, int dano) {
        vidaRestante -= cubo.recibirDano(dano);
        if (cubo.estaViva()) {
            return;
        }
        combo++;
        tiempoCombo = 1.5;
        puntos += cubo.getVidaMaxima() * 10 * getMultiplicador();
        emitir(Evento.Tipo.DESTRUIDO, cubo.getX(), cubo.getY(), null);
    }

    /** Chocar con un cubo quita una vida; el cubo se destruye sin dar puntos. */
    private void revisarChoqueConNave() {
        if (fase != Fase.JUGANDO || nave.esInvencible()) {
            return;
        }
        for (Cubo cubo : cubos) {
            if (cubo.estaViva() && nave.toca(cubo)) {
                quitarCubo(cubo);
                perderVida();
                return; // tras el golpe la nave es invencible: un solo golpe a la vez
            }
        }
    }

    private void revisarLineaDeDefensa() {
        if (fase != Fase.JUGANDO) {
            return;
        }
        boolean cruzo = false;
        for (Cubo cubo : cubos) {
            if (cubo.estaViva() && cubo.cruzoLinea()) {
                cruzo = true;
                quitarCubo(cubo);
            }
        }
        // Varios cubos que cruzan en el mismo instante cuentan como un solo golpe.
        if (cruzo) {
            perderVida();
        }
    }

    private void quitarCubo(Cubo cubo) {
        vidaRestante -= cubo.getVida();
        cubo.eliminar();
        emitir(Evento.Tipo.EXPLOSION, cubo.getX(), cubo.getY(), null);
    }

    private void perderVida() {
        perdioVidaEnOleada = true;
        combo = 0;
        vidas--;
        nave.recibirGolpe();
        emitir(Evento.Tipo.DANO, nave.getX(), nave.getY(), null);
        if (vidas <= 0) {
            vidas = 0;
            fase = Fase.TERMINADO;
        }
    }

    /** El bono solo se gana si no se perdió ninguna vida durante la oleada. */
    private void completarOleada() {
        balas.clear();
        descanso = DURACION_DESCANSO;
        fase = Fase.ENTRE_OLEADAS;
        if (perdioVidaEnOleada) {
            emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 380, "Oleada terminada");
        } else {
            puntos += oleada * 100;
            emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 380, "¡Oleada perfecta! +" + oleada * 100);
        }
    }

    private void emitir(Evento.Tipo tipo, double x, double y, String texto) {
        if (eventos.size() < MAX_EVENTOS) {
            eventos.add(new Evento(tipo, x, y, texto));
        }
    }

    /** Entrega los eventos pendientes y vacía la lista. */
    public List<Evento> extraerEventos() {
        List<Evento> copia = new ArrayList<>(eventos);
        eventos.clear();
        return copia;
    }

    /** Porcentaje de vida enemiga que queda en la oleada (incluye cubos por aparecer). */
    public int getPorcentajeRestante() {
        if (vidaTotalOleada == 0) {
            return 0;
        }
        return (int) Math.ceil(100.0 * Math.max(0, vidaRestante) / vidaTotalOleada);
    }

    public int getMultiplicador() { return Math.min(5, 1 + combo / 5); }
    public Fase getFase() { return fase; }
    public Nave getNave() { return nave; }
    public List<Cubo> getCubos() { return Collections.unmodifiableList(cubos); }
    public List<Bala> getBalas() { return Collections.unmodifiableList(balas); }
    public int getCubosPorAparecer() { return pendientes.size(); }
    public int getOleada() { return oleada; }
    public int getPuntos() { return puntos; }
    public int getVidas() { return vidas; }
}
