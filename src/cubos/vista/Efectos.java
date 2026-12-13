package cubos.vista;

import cubos.modelo.Config;
import cubos.modelo.Evento;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Partículas, textos flotantes y temblor de pantalla. Es puramente visual. */
public class Efectos {
    private static final int MAXIMO_PARTICULAS = 600;

    private static class Particula {
        double x, y, vx, vy, vida;
        Color color;
    }

    private static class Texto {
        double x, y, vida;
        String contenido;
    }

    private final List<Particula> particulas = new ArrayList<>();
    private final List<Texto> textos = new ArrayList<>();
    private final Random azar = new Random();
    private double temblor;

    public void procesar(List<Evento> eventos) {
        for (Evento e : eventos) {
            switch (e.getTipo()) {
                case IMPACTO:
                    chispas(e, 3, new Color(150, 220, 255), 110);
                    break;
                case DESTRUIDO:
                    chispas(e, 14, new Color(120, 255, 170), 200);
                    break;
                case EXPLOSION:
                    chispas(e, 18, new Color(255, 160, 60), 260);
                    temblor = Math.max(temblor, 0.15);
                    break;
                case DANO:
                    temblor = 0.4;
                    break;
                case TEXTO:
                    Texto t = new Texto();
                    t.x = e.getX();
                    t.y = e.getY();
                    t.vida = 1.2;
                    t.contenido = e.getTexto();
                    textos.add(t);
                    break;
                default:
                    break;
            }
        }
    }

    private void chispas(Evento e, int cantidad, Color color, double fuerza) {
        for (int i = 0; i < cantidad && particulas.size() < MAXIMO_PARTICULAS; i++) {
            double angulo = azar.nextDouble() * Math.PI * 2;
            double velocidad = fuerza * (0.3 + azar.nextDouble() * 0.7);
            Particula p = new Particula();
            p.x = e.getX();
            p.y = e.getY();
            p.vx = Math.cos(angulo) * velocidad;
            p.vy = Math.sin(angulo) * velocidad;
            p.vida = 0.25 + azar.nextDouble() * 0.3;
            p.color = color;
            particulas.add(p);
        }
    }

    public void actualizar(double dt) {
        for (Particula p : particulas) {
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vida -= dt;
        }
        particulas.removeIf(p -> p.vida <= 0);
        for (Texto t : textos) {
            t.y -= 35 * dt;
            t.vida -= dt;
        }
        textos.removeIf(t -> t.vida <= 0);
        temblor = Math.max(0, temblor - dt);
    }

    public void limpiar() {
        particulas.clear();
        textos.clear();
        temblor = 0;
    }

    public int desplazamiento() {
        return temblor > 0 ? azar.nextInt(9) - 4 : 0;
    }

    void dibujar(Graphics2D g) {
        Composite original = g.getComposite();
        for (Particula p : particulas) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfa(p.vida * 2.5)));
            g.setColor(p.color);
            g.fillRect((int) p.x - 2, (int) p.y - 2, 4, 4);
        }
        for (Texto t : textos) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfa(t.vida * 2)));
            // Se acerca al centro lo justo para que el texto nunca se corte en los bordes.
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            double mitad = g.getFontMetrics().stringWidth(t.contenido) / 2.0 + 8;
            double x = Math.max(mitad, Math.min(Config.ANCHO - mitad, t.x));
            Pincel.textoCentrado(g, t.contenido, (int) x, (int) t.y, 24, Color.WHITE);
        }
        g.setComposite(original);
    }

    private static float alfa(double valor) {
        return (float) Math.max(0, Math.min(1, valor));
    }
}
