package cubos.vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Utilidades de dibujo de texto. */
final class Pincel {
    static void textoCentrado(Graphics2D g, String texto, int x, int y, int tamano, Color color) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamano));
        g.setColor(color);
        g.drawString(texto, x - g.getFontMetrics().stringWidth(texto) / 2, y);
    }

    static void texto(Graphics2D g, String texto, int x, int y, int tamano, Color color) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamano));
        g.setColor(color);
        g.drawString(texto, x, y);
    }

    private Pincel() { }
}
