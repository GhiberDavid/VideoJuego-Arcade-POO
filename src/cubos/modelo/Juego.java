package cubos.modelo;

import cubos.modelo.entidades.Bala;
import cubos.modelo.entidades.Cubo;
import cubos.modelo.entidades.Nave;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Reglas de una partida. No sabe nada de ventanas, teclado ni dibujo. */
public class Juego {
    public enum Fase { JUGANDO, ENTRE_OLEADAS, TERMINADO }

    public static final double INTERVALO_DISPARO = 0.12;
    public static final double VELOCIDAD_BALA = 900;
    public static final double DURACION_DESCANSO = 2.0;
    private static final int MAX_EVENTOS = 200;

    private final GeneradorOleadas generador;
    private final Nave nave = new Nave();
    private final List<Cubo> cubos = new ArrayList<>();
    private final List<Bala> balas = new ArrayList<>();
    private final List<Evento> eventos = new ArrayList<>();

    private Fase fase = Fase.JUGANDO;
    private int oleada;
    private int puntos;
    private int vidas = Config.VIDAS_INICIALES;
    private int combo;
    private double tiempoCombo;
    private double esperaDisparo;
    private double descanso;
    private int vidaTotalOleada;
    private int vidaRestante;
    private boolean cuboCruzo;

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
        cubos.addAll(generador.generar(numero));
        vidaTotalOleada = 0;
        for (Cubo cubo : cubos) {
            vidaTotalOleada += cubo.getVida();
        }
        vidaRestante = vidaTotalOleada;
        cuboCruzo = false;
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
        disparar(dt);
        for (Bala bala : balas) {
            bala.actualizar(dt);
        }
        for (Cubo cubo : cubos) {
            cubo.actualizar(dt);
        }
        resolverImpactos();
        revisarLineaDeDefensa();
        balas.removeIf(b -> !b.estaViva());
        cubos.removeIf(c -> !c.estaViva());

        if (fase == Fase.JUGANDO && cubos.isEmpty()) {
            completarOleada();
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

    private void revisarLineaDeDefensa() {
        boolean golpe = false;
        for (Cubo cubo : cubos) {
            if (cubo.estaViva() && cubo.cruzoLinea()) {
                golpe = true;
                vidaRestante -= cubo.getVida();
                cubo.eliminar();
                emitir(Evento.Tipo.EXPLOSION, cubo.getX(), cubo.getY(), null);
            }
        }
        // Varios cubos que cruzan en el mismo instante cuentan como un solo golpe.
        if (golpe) {
            cuboCruzo = true;
            combo = 0;
            vidas--;
            emitir(Evento.Tipo.DANO, nave.getX(), nave.getY(), null);
            if (vidas <= 0) {
                vidas = 0;
                fase = Fase.TERMINADO;
            }
        }
    }

    /** El bono solo se gana si ningún cubo cruzó la línea durante la oleada. */
    private void completarOleada() {
        balas.clear();
        descanso = DURACION_DESCANSO;
        fase = Fase.ENTRE_OLEADAS;
        if (cuboCruzo) {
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

    /** Porcentaje de vida enemiga que queda en la oleada. */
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
    public int getOleada() { return oleada; }
    public int getPuntos() { return puntos; }
    public int getVidas() { return vidas; }
}
