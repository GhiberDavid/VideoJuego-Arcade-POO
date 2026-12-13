package cubos.vista;

import cubos.modelo.Config;
import cubos.modelo.EstadoAplicacion;
import cubos.modelo.Juego;
import cubos.modelo.Mejora;
import cubos.modelo.entidades.Bala;
import cubos.modelo.entidades.Cubo;
import cubos.modelo.entidades.MiniJefe;
import cubos.modelo.entidades.Nave;
import cubos.modelo.puntajes.Puntaje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;

/** Dibuja el estado de la aplicación. No modifica el modelo. */
public class PanelJuego extends JPanel {
    private static final Color CIAN = new Color(80, 210, 255);
    private static final Color GRIS = new Color(170, 185, 210);
    private static final Color AMARILLO = new Color(255, 215, 90);

    private final EstadoAplicacion estado;
    private final Sonidos sonidos;
    private final Efectos efectos = new Efectos();
    private final int[][] estrellas = new int[90][3];
    private double reloj;
    private Point cursor = new Point(-1, -1);

    public PanelJuego(EstadoAplicacion estado, Sonidos sonidos) {
        this.estado = estado;
        this.sonidos = sonidos;
        setPreferredSize(new Dimension(Config.ANCHO, Config.ALTO));
        setBackground(Color.BLACK);
        setFocusable(true);
        Random azar = new Random(7);
        for (int[] e : estrellas) {
            e[0] = azar.nextInt(Config.ANCHO);
            e[1] = azar.nextInt(Config.ALTO);
            e[2] = 1 + azar.nextInt(3);
        }
    }

    public Efectos getEfectos() { return efectos; }

    public void avanzarAnimacion(double dt) {
        reloj += dt;
    }

    public void setCursor(Point puntoMundo) {
        this.cursor = puntoMundo;
    }

    // ---- Conversión entre píxeles de la ventana y unidades del mundo ----

    private double escala() {
        return Math.min(getWidth() / (double) Config.ANCHO, getHeight() / (double) Config.ALTO);
    }

    public Point aMundo(Point pantalla) {
        double escala = escala();
        if (escala <= 0) {
            return new Point(0, 0);
        }
        double margenX = (getWidth() - Config.ANCHO * escala) / 2;
        double margenY = (getHeight() - Config.ALTO * escala) / 2;
        return new Point((int) ((pantalla.x - margenX) / escala), (int) ((pantalla.y - margenY) / escala));
    }

    // ---- Botones ----

    /** Botones visibles en la pantalla actual. */
    public List<Boton> botones() {
        List<Boton> lista = new ArrayList<>();
        switch (estado.getPantalla()) {
            case MENU:
                lista.add(boton(340, Accion.JUGAR, "Jugar  (Enter)"));
                lista.add(boton(405, Accion.PUNTAJES, "Puntajes  (T)"));
                lista.add(boton(470, Accion.AYUDA, "Cómo jugar  (H)"));
                lista.add(boton(535, Accion.SALIR, "Salir  (Esc)"));
                break;
            case AYUDA:
            case PUNTAJES:
                lista.add(boton(690, Accion.MENU, "Volver  (Esc)"));
                break;
            case PAUSA:
                lista.add(boton(370, Accion.CONTINUAR, "Continuar  (P)"));
                lista.add(boton(435, Accion.TERMINAR, "Terminar partida  (M)"));
                break;
            case FIN:
                if (estado.isPendienteDeGuardar()) {
                    lista.add(boton(500, Accion.GUARDAR, "Guardar  (Enter)"));
                } else {
                    lista.add(boton(470, Accion.JUGAR, "Jugar otra vez  (Enter)"));
                    lista.add(boton(535, Accion.MENU, "Menú  (Esc)"));
                }
                break;
            case JUGANDO:
                Juego juego = estado.getJuego();
                if (juego.getFase() == Juego.Fase.ELIGIENDO_MEJORA) {
                    Accion[] acciones = {Accion.MEJORA_1, Accion.MEJORA_2, Accion.MEJORA_3};
                    for (int i = 0; i < juego.getOpciones().size(); i++) {
                        Mejora m = juego.getOpciones().get(i);
                        String nombre = (i + 1) + ". " + m.getNombre();
                        if (m.esPermanente()) {
                            nombre += "  (nivel " + (juego.getNivel(m) + 1) + ")";
                        }
                        lista.add(new Boton(60, 250 + i * 105, 360, 85, acciones[i], nombre, m.getDescripcion()));
                    }
                }
                break;
            default:
                break;
        }
        return lista;
    }

    private Boton boton(int y, Accion accion, String texto) {
        return new Boton(110, y, 260, 50, accion, texto, null);
    }

    // ---- Dibujo ----

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double escala = escala();
        g.translate((getWidth() - Config.ANCHO * escala) / 2, (getHeight() - Config.ALTO * escala) / 2);
        g.scale(escala, escala);
        g.clipRect(0, 0, Config.ANCHO, Config.ALTO);
        dibujarFondo(g);

        switch (estado.getPantalla()) {
            case MENU:
                dibujarMenu(g);
                break;
            case AYUDA:
                dibujarAyuda(g);
                break;
            case PUNTAJES:
                dibujarPuntajes(g);
                break;
            case JUGANDO:
                dibujarPartida(g);
                if (estado.getJuego().getFase() == Juego.Fase.ELIGIENDO_MEJORA) {
                    velo(g);
                    Pincel.textoCentrado(g, "¡Oleada " + estado.getJuego().getOleada() + " superada!",
                            240, 170, 32, AMARILLO);
                    Pincel.textoCentrado(g, "Elige una mejora (clic o teclas 1, 2, 3)", 240, 210, 17, GRIS);
                }
                break;
            case PAUSA:
                dibujarPartida(g);
                velo(g);
                Pincel.textoCentrado(g, "PAUSA", 240, 300, 46, Color.WHITE);
                dibujarEstadoSonido(g, 530);
                break;
            case FIN:
                dibujarPartida(g);
                velo(g);
                dibujarFin(g);
                break;
            default:
                break;
        }
        for (Boton b : botones()) {
            dibujarBoton(g, b);
        }
        g.dispose();
    }

    private void dibujarFondo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(8, 14, 34), 0, Config.ALTO, new Color(14, 34, 46)));
        g.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        g.setColor(new Color(255, 255, 255, 120));
        for (int[] e : estrellas) {
            int y = (int) ((e[1] + reloj * e[2] * 22) % Config.ALTO);
            g.fillOval(e[0], y, e[2], e[2]);
        }
    }

    private void velo(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 185));
        g.fillRect(0, 0, Config.ANCHO, Config.ALTO);
    }

    private void dibujarBoton(Graphics2D g, Boton b) {
        boolean encima = b.getZona().contains(cursor);
        java.awt.Rectangle z = b.getZona();
        g.setColor(encima ? new Color(45, 105, 160) : new Color(25, 50, 90));
        g.fillRoundRect(z.x, z.y, z.width, z.height, 18, 18);
        g.setColor(CIAN);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(z.x, z.y, z.width, z.height, 18, 18);
        if (b.getDetalle() == null) {
            Pincel.textoCentrado(g, b.getTexto(), z.x + z.width / 2, z.y + z.height / 2 + 7, 19, Color.WHITE);
        } else {
            Pincel.textoCentrado(g, b.getTexto(), z.x + z.width / 2, z.y + 36, 22, Color.WHITE);
            Pincel.textoCentrado(g, b.getDetalle(), z.x + z.width / 2, z.y + 64, 15, GRIS);
        }
    }

    private void dibujarMenu(Graphics2D g) {
        Pincel.textoCentrado(g, "LLUVIA", 240, 170, 66, CIAN);
        Pincel.textoCentrado(g, "DE CUBOS", 240, 235, 52, Color.WHITE);
        Pincel.textoCentrado(g, "Que ninguno cruce tu línea", 240, 285, 17, GRIS);
        dibujarNave(g, 240, 690);
        dibujarEstadoSonido(g, 775);
    }

    /** Recuerda la tecla para activar o quitar el sonido. */
    private void dibujarEstadoSonido(Graphics2D g, int y) {
        String texto;
        if (!sonidos.estaDisponible()) {
            texto = "Sonido no disponible en este equipo";
        } else {
            texto = "Sonido: " + (sonidos.estaSilenciado() ? "apagado" : "activado") + "  (N)";
        }
        Pincel.textoCentrado(g, texto, 240, y, 14, GRIS);
    }

    private void dibujarAyuda(Graphics2D g) {
        Pincel.textoCentrado(g, "Cómo jugar", 240, 80, 36, CIAN);
        String[] lineas = {
                "Mueve la nave en cualquier dirección con el",
                "ratón, con las flechas o con W A S D.",
                "La nave dispara sola, sin parar.",
                "",
                "El número de cada cubo indica cuántos",
                "disparos necesita para destruirse.",
                "",
                "Pierdes una vida si un cubo cruza la línea",
                "roja o si tu nave choca con un cubo. Tras",
                "un golpe la nave parpadea y es invencible",
                "un momento. Empiezas con " + Config.VIDAS_INICIALES + " vidas.",
                "",
                "Al superar una oleada eliges una mejora:",
                "  Potencia, Cadencia, Cañón extra,",
                "  Escudo (bloquea un golpe) o Reparar.",
                "",
                "Cada 5 oleadas llegan MINI JEFES: cubos",
                "grandes y muy resistentes que no se rompen",
                "si chocas con ellos.",
                "",
                "P o Esc: pausa.   N: activar/quitar sonido.",
                "En pausa, M termina la partida y puedes",
                "guardar tu puntaje."
        };
        for (int i = 0; i < lineas.length; i++) {
            Pincel.texto(g, lineas[i], 40, 114 + i * 25, 16, Color.WHITE);
        }
    }

    private void dibujarPuntajes(Graphics2D g) {
        Pincel.textoCentrado(g, "Mejores puntajes", 240, 100, 34, CIAN);
        List<Puntaje> lista = estado.getTabla().getPuntajes();
        Pincel.texto(g, "#", 50, 165, 15, GRIS);
        Pincel.texto(g, "Jugador", 90, 165, 15, GRIS);
        Pincel.texto(g, "Oleada", 270, 165, 15, GRIS);
        Pincel.texto(g, "Puntos", 360, 165, 15, GRIS);
        if (lista.isEmpty()) {
            Pincel.textoCentrado(g, "Todavía no hay puntajes", 240, 300, 18, Color.WHITE);
        }
        for (int i = 0; i < lista.size(); i++) {
            Puntaje p = lista.get(i);
            int y = 205 + i * 42;
            Color color = i == 0 ? AMARILLO : Color.WHITE;
            Pincel.texto(g, String.valueOf(i + 1), 50, y, 18, color);
            Pincel.texto(g, p.getNombre(), 90, y, 18, color);
            Pincel.texto(g, String.valueOf(p.getOleada()), 290, y, 18, color);
            Pincel.texto(g, String.valueOf(p.getPuntos()), 360, y, 18, color);
        }
        Pincel.textoCentrado(g, estado.getAviso(), 240, 660, 15, new Color(255, 110, 110));
    }

    private void dibujarFin(Graphics2D g) {
        Juego juego = estado.getJuego();
        Pincel.textoCentrado(g, "Fin del juego", 240, 240, 42, new Color(255, 100, 100));
        Pincel.textoCentrado(g, juego.getPuntos() + " puntos", 240, 305, 30, Color.WHITE);
        Pincel.textoCentrado(g, "Llegaste a la oleada " + juego.getOleada(), 240, 345, 18, GRIS);
        if (estado.isPendienteDeGuardar()) {
            Pincel.textoCentrado(g, "¡Entraste en la tabla! Escribe tu nombre:", 240, 410, 17, AMARILLO);
            String cursorTexto = ((int) (reloj * 2)) % 2 == 0 ? "_" : " ";
            Pincel.textoCentrado(g, estado.getNombre() + cursorTexto, 240, 460, 28, Color.WHITE);
        }
    }

    private void dibujarPartida(Graphics2D g) {
        Juego juego = estado.getJuego();
        Graphics2D mundo = (Graphics2D) g.create();
        mundo.translate(efectos.desplazamiento(), efectos.desplazamiento());

        mundo.setColor(new Color(255, 80, 80, 110));
        mundo.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10,
                new float[]{10, 8}, 0));
        mundo.drawLine(0, (int) Config.LINEA_DEFENSA, Config.ANCHO, (int) Config.LINEA_DEFENSA);

        mundo.setColor(new Color(180, 235, 255));
        for (Bala b : juego.getBalas()) {
            mundo.fillRoundRect((int) (b.getX() - 3), (int) (b.getY() - 7), 6, 14, 6, 6);
        }
        for (Cubo c : juego.getCubos()) {
            dibujarCubo(mundo, c);
        }
        Nave nave = juego.getNave();
        // Mientras es invencible, la nave parpadea.
        boolean parpadeo = nave.esInvencible() && ((int) (nave.getTiempoInvencible() * 10)) % 2 == 0;
        if (!parpadeo) {
            dibujarNave(mundo, (int) nave.getX(), (int) nave.getY());
        }
        if (juego.tieneEscudo()) {
            mundo.setStroke(new BasicStroke(3));
            mundo.setColor(new Color(80, 210, 255, 170));
            mundo.drawOval((int) nave.getX() - 34, (int) nave.getY() - 36, 68, 68);
        }
        efectos.dibujar(mundo);
        mundo.dispose();
        dibujarMarcador(g, juego);
    }

    private void dibujarMarcador(Graphics2D g, Juego juego) {
        // Barra opaca: los cubos nuevos salen por debajo de ella.
        g.setColor(new Color(6, 10, 24));
        g.fillRect(0, 0, Config.ANCHO, Config.ALTO_MARCADOR);
        g.setColor(new Color(80, 210, 255, 90));
        g.drawLine(0, Config.ALTO_MARCADOR, Config.ANCHO, Config.ALTO_MARCADOR);
        Pincel.texto(g, "Puntos " + juego.getPuntos(), 12, 22, 17, AMARILLO);
        if (juego.getMultiplicador() > 1) {
            Pincel.texto(g, "Combo x" + juego.getMultiplicador(), 12, 40, 13, AMARILLO);
        }
        Pincel.textoCentrado(g, "Oleada " + juego.getOleada(), 240, 22, 16, Color.WHITE);
        Pincel.textoCentrado(g, "Restante " + juego.getPorcentajeRestante() + "%", 240, 39, 13, GRIS);
        for (int i = 0; i < juego.getVidas(); i++) {
            triangulo(g, 460 - i * 22, 23, 9, CIAN);
        }
        String niveles = "Daño " + (1 + juego.getNivel(Mejora.POTENCIA))
                + "   Cadencia " + juego.getNivel(Mejora.CADENCIA)
                + "   Cañones " + (1 + juego.getNivel(Mejora.CANON));
        Pincel.texto(g, niveles, 12, 790, 13, GRIS);
    }

    private void dibujarCubo(Graphics2D g, Cubo c) {
        int lado = (int) c.getAncho();
        int x = (int) (c.getX() - lado / 2.0);
        int y = (int) (c.getY() - lado / 2.0);
        float proporcion = c.getVida() / (float) c.getVidaMaxima();
        boolean jefe = c instanceof MiniJefe;
        Color base;
        if (jefe) {
            base = new Color(130, 45, 160);
        } else {
            // De azul (vida completa) a verde según se va dañando.
            base = Color.getHSBColor(0.62f - 0.24f * (1 - proporcion), 0.55f, 0.62f);
        }
        if (c.estaDestellando()) {
            base = base.brighter();
        }
        g.setColor(base);
        g.fillRoundRect(x, y, lado, lado, 16, 16);
        g.setStroke(new BasicStroke(jefe ? 5 : 3));
        g.setColor(jefe ? AMARILLO : new Color(150, 255, 190));
        g.drawRoundRect(x + 2, y + 2, lado - 4, lado - 4, 14, 14);
        int tamano = jefe ? 40 : 24;
        Pincel.textoCentrado(g, String.valueOf(c.getVida()), (int) c.getX(),
                (int) c.getY() + tamano / 3, tamano, Color.WHITE);
        if (jefe) {
            // Etiqueta y barra de vida del mini jefe.
            Pincel.textoCentrado(g, "MINI JEFE", (int) c.getX(), y + 24, 13, AMARILLO);
            int anchoBarra = lado - 24;
            g.setColor(new Color(40, 10, 50));
            g.fillRect(x + 12, y + lado - 20, anchoBarra, 8);
            g.setColor(AMARILLO);
            g.fillRect(x + 12, y + lado - 20, (int) (anchoBarra * proporcion), 8);
        }
    }

    private void dibujarNave(Graphics2D g, int x, int y) {
        g.setColor(new Color(255, 150, 60));
        int llama = 10 + (int) (5 * Math.abs(Math.sin(reloj * 18)));
        g.fillOval(x - 5, y + 16, 10, llama);
        Path2D.Double cuerpo = new Path2D.Double();
        cuerpo.moveTo(x, y - 28);
        cuerpo.lineTo(x + 8, y - 4);
        cuerpo.lineTo(x + 24, y + 18);
        cuerpo.lineTo(x + 7, y + 13);
        cuerpo.lineTo(x, y + 22);
        cuerpo.lineTo(x - 7, y + 13);
        cuerpo.lineTo(x - 24, y + 18);
        cuerpo.lineTo(x - 8, y - 4);
        cuerpo.closePath();
        g.setColor(new Color(190, 210, 235));
        g.fill(cuerpo);
        g.setColor(CIAN);
        g.setStroke(new BasicStroke(2));
        g.draw(cuerpo);
        g.fillOval(x - 4, y - 10, 8, 14);
    }

    private void triangulo(Graphics2D g, int x, int y, int radio, Color color) {
        g.setColor(color);
        g.fillPolygon(new int[]{x, x + radio, x - radio}, new int[]{y - radio, y + radio, y + radio}, 3);
    }
}
