package cubos.vista;

import cubos.modelo.Config;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JFrame;

/** Ventana principal. Se ajusta a pantallas pequeñas (por ejemplo 1366x768). */
public class VentanaJuego {
    private final JFrame ventana = new JFrame("Lluvia de Cubos");
    private final PanelJuego panel;

    public VentanaJuego(PanelJuego panel) {
        this.panel = panel;
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double escala = Math.min(1.0, (pantalla.height - 60) / (double) Config.ALTO);
        panel.setPreferredSize(new Dimension((int) (Config.ANCHO * escala), (int) (Config.ALTO * escala)));
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.add(panel);
        ventana.pack();
        ventana.setMinimumSize(new Dimension(320, 480));
        ventana.setLocationRelativeTo(null);
    }

    public void mostrar() {
        ventana.setVisible(true);
        panel.requestFocusInWindow();
    }
}
