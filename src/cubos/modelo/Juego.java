package cubos.modelo;

import cubos.modelo.entidades.Bala;
import cubos.modelo.entidades.Cubo;
import cubos.modelo.entidades.MiniJefe;
import cubos.modelo.entidades.Nave;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Reglas de una partida. No sabe nada de ventanas, teclado ni dibujo. */
public class Juego {
    public enum Fase { JUGANDO, ELIGIENDO_MEJORA, TERMINADO }

    public static final double INTERVALO_DISPARO = 0.12;
    public static final double VELOCIDAD_BALA = 900;
    private static final double APERTURA_ABANICO = 60;
    private static final int INTENTOS_PARA_APARECER = 12;
    /** Los cubos pueden aparecer en hasta 3 filas por encima de la pantalla y entrar bajando. */
    private static final int FILAS_DE_ENTRADA = 3;
    private static final int MAX_EVENTOS = 200;

    private final Random azar;
    private final GeneradorOleadas generador;
    private final Nave nave = new Nave();
    private final List<Cubo> cubos = new ArrayList<>();
    private final Deque<Cubo> pendientes = new ArrayDeque<>();
    private final List<Bala> balas = new ArrayList<>();
    private final List<Evento> eventos = new ArrayList<>();
    private final List<Mejora> opciones = new ArrayList<>();
    private final Map<Mejora, Integer> niveles = new EnumMap<>(Mejora.class);

    private Fase fase = Fase.JUGANDO;
    private int oleada;
    private int puntos;
    private int vidas = Config.VIDAS_INICIALES;
    private int combo;
    private double tiempoCombo;
    private double esperaDisparo;
    private double esperaAparicion;
    private boolean escudo;
    private int vidaTotalOleada;
    private int vidaRestante;
    private boolean golpeadoEnOleada;

    public Juego() {
        this(new Random());
    }

    public Juego(Random azar) {
        this.azar = azar;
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
        // Tanda inicial: varios cubos de golpe para que la pantalla no empiece vacía.
        int tanda = GeneradorOleadas.tandaInicial(numero);
        for (int i = 0; i < tanda && !pendientes.isEmpty() && soltarUno(); i++) {
            // soltarUno() ya agrega el cubo a la lista
        }
        esperaAparicion = GeneradorOleadas.intervalo(numero);
        golpeadoEnOleada = false;
        fase = Fase.JUGANDO;
        int jefes = GeneradorOleadas.miniJefes(numero);
        String aviso = jefes == 0 ? "Oleada " + numero
                : "Oleada " + numero + ": ¡" + (jefes == 1 ? "mini jefe" : jefes + " mini jefes") + "!";
        emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 420, aviso);
    }

    /** Avanza la partida dt segundos. */
    public void actualizar(double dt) {
        // Mientras se elige una mejora (o si terminó la partida) todo queda quieto.
        if (fase != Fase.JUGANDO) {
            return;
        }
        nave.actualizar(dt);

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
        int grupo = generador.tamanoGrupo(oleada);
        int soltados = 0;
        while (soltados < grupo && !pendientes.isEmpty() && soltarUno()) {
            soltados++;
        }
        // Si no hubo sitio libre, se vuelve a intentar en el próximo paso.
        if (soltados > 0) {
            esperaAparicion = GeneradorOleadas.intervalo(oleada);
        }
    }

    /** Intenta poner el siguiente cubo en un lugar libre, empezando por la fila más baja. */
    private boolean soltarUno() {
        Cubo nuevo = pendientes.peek();
        double distancia = Config.LADO_CUBO + Config.SEPARACION_CUBOS;
        for (int fila = 0; fila < FILAS_DE_ENTRADA; fila++) {
            double y = Config.ALTO_MARCADOR - nuevo.getAlto() / 2 - fila * distancia;
            for (int intento = 0; intento < INTENTOS_PARA_APARECER; intento++) {
                nuevo.colocar(generador.xAlAzar(nuevo.getAncho()), y);
                if (!lugarOcupado(nuevo)) {
                    cubos.add(pendientes.poll());
                    return true;
                }
            }
        }
        return false;
    }

    /** Un lugar está ocupado si hay otro cubo cerca o si la nave está justo debajo. */
    private boolean lugarOcupado(Cubo nuevo) {
        if (Math.abs(nave.getX() - nuevo.getX()) < nuevo.getAncho() + nave.getAncho()
                && Math.abs(nave.getY() - nuevo.getY()) < nuevo.getAlto() / 2 + 2 * Config.LADO_CUBO) {
            return true; // no aparecer encima de la nave: sería un golpe imposible de evitar
        }
        for (Cubo otro : cubos) {
            double distanciaMinima = distanciaMinima(otro, nuevo);
            if (Math.abs(otro.getX() - nuevo.getX()) < distanciaMinima
                    && Math.abs(otro.getY() - nuevo.getY()) < distanciaMinima) {
                return true;
            }
        }
        return false;
    }

    /** Distancia entre centros por debajo de la cual dos cubos se consideran encimados. */
    private static double distanciaMinima(Cubo a, Cubo b) {
        return (a.getAncho() + b.getAncho()) / 2 + Config.SEPARACION_CUBOS;
    }

    /**
     * Si dos cubos se enciman, se empujan por el lado en que menos se tocan. Si el empuje
     * es de lado, cada uno sigue moviéndose hacia su lado (rebotan entre sí).
     */
    private void separarCubos() {
        for (int i = 0; i < cubos.size(); i++) {
            Cubo a = cubos.get(i);
            for (int j = i + 1; j < cubos.size(); j++) {
                Cubo b = cubos.get(j);
                double distanciaMinima = distanciaMinima(a, b);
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
        if (esperaDisparo > 0) {
            return;
        }
        esperaDisparo += INTERVALO_DISPARO / Math.pow(1.2, getNivel(Mejora.CADENCIA));
        int cantidad = 1 + getNivel(Mejora.CANON);
        int dano = 1 + getNivel(Mejora.POTENCIA);
        for (int i = 0; i < cantidad; i++) {
            // Con varios cañones las balas salen en abanico, centradas en la nave.
            double desvio = i - (cantidad - 1) / 2.0;
            balas.add(new Bala(nave.getX() + desvio * 10, nave.getY() - 28,
                    desvio * APERTURA_ABANICO, VELOCIDAD_BALA, dano));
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
        if (cubo instanceof MiniJefe) {
            emitir(Evento.Tipo.EXPLOSION, cubo.getX(), cubo.getY(), null);
            emitir(Evento.Tipo.TEXTO, cubo.getX(), cubo.getY(), "¡Mini jefe destruido!");
        }
    }

    /**
     * Chocar con un cubo quita una vida y el cubo se destruye sin dar puntos.
     * Un mini jefe, en cambio, sobrevive al choque.
     */
    private void revisarChoqueConNave() {
        if (fase != Fase.JUGANDO || nave.esInvencible()) {
            return;
        }
        for (Cubo cubo : cubos) {
            if (cubo.estaViva() && nave.toca(cubo)) {
                if (!cubo.sobreviveAlChoque()) {
                    quitarCubo(cubo);
                }
                recibirGolpe();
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
            recibirGolpe();
        }
    }

    private void quitarCubo(Cubo cubo) {
        vidaRestante -= cubo.getVida();
        cubo.eliminar();
        emitir(Evento.Tipo.EXPLOSION, cubo.getX(), cubo.getY(), null);
    }

    /** Un golpe gasta el escudo si lo hay; si no, quita una vida. */
    private void recibirGolpe() {
        golpeadoEnOleada = true;
        combo = 0;
        nave.recibirGolpe();
        emitir(Evento.Tipo.DANO, nave.getX(), nave.getY(), null);
        if (escudo) {
            escudo = false;
            emitir(Evento.Tipo.TEXTO, nave.getX(), nave.getY() - 60, "¡Escudo roto!");
            return;
        }
        vidas--;
        if (vidas <= 0) {
            vidas = 0;
            fase = Fase.TERMINADO;
        }
    }

    /** El bono solo se gana si no recibiste ningún golpe durante la oleada. */
    private void completarOleada() {
        balas.clear();
        if (golpeadoEnOleada) {
            emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 640, "Oleada terminada");
        } else {
            puntos += oleada * 100;
            emitir(Evento.Tipo.TEXTO, Config.ANCHO / 2.0, 640, "¡Oleada perfecta! +" + oleada * 100);
        }
        opciones.clear();
        List<Mejora> posibles = new ArrayList<>();
        for (Mejora mejora : Mejora.values()) {
            if (mejoraDisponible(mejora)) {
                posibles.add(mejora);
            }
        }
        Collections.shuffle(posibles, azar);
        opciones.addAll(posibles.subList(0, Math.min(3, posibles.size())));
        if (opciones.isEmpty()) {
            iniciarOleada(oleada + 1); // no queda nada que mejorar
        } else {
            fase = Fase.ELIGIENDO_MEJORA;
        }
    }

    /** No se ofrece una mejora al máximo, ni algo que no serviría de nada en ese momento. */
    private boolean mejoraDisponible(Mejora mejora) {
        switch (mejora) {
            case ESCUDO:
                return !escudo;
            case REPARAR:
                return vidas < Config.VIDAS_MAXIMAS;
            default:
                return getNivel(mejora) < mejora.getNivelMaximo();
        }
    }

    /** Aplica la mejora de la posición indicada (0, 1 o 2) y empieza la siguiente oleada. */
    public void elegirMejora(int indice) {
        if (fase != Fase.ELIGIENDO_MEJORA || indice < 0 || indice >= opciones.size()) {
            return;
        }
        Mejora mejora = opciones.get(indice);
        if (mejora == Mejora.ESCUDO) {
            escudo = true;
        } else if (mejora == Mejora.REPARAR) {
            vidas = Math.min(Config.VIDAS_MAXIMAS, vidas + 1);
        } else {
            niveles.put(mejora, getNivel(mejora) + 1);
        }
        opciones.clear();
        iniciarOleada(oleada + 1);
    }

    /** El jugador decide terminar la partida (se conserva el puntaje). */
    public void abandonar() {
        fase = Fase.TERMINADO;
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

    public int getNivel(Mejora mejora) {
        Integer nivel = niveles.get(mejora);
        return nivel == null ? 0 : nivel;
    }

    public List<Mejora> getOpciones() { return Collections.unmodifiableList(opciones); }
    public boolean tieneEscudo() { return escudo; }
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
