import cubos.controlador.ControladorJuego;
import cubos.modelo.EstadoAplicacion;
import cubos.modelo.puntajes.RepositorioBinario;
import cubos.modelo.puntajes.TablaPuntajes;
import cubos.vista.PanelJuego;
import cubos.vista.Sonidos;
import cubos.vista.VentanaJuego;

import java.io.File;
import javax.swing.SwingUtilities;

/** Punto de entrada: crea el modelo, la vista y el controlador (MVC). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TablaPuntajes tabla = new TablaPuntajes(new RepositorioBinario(new File("puntajes.dat")));
            EstadoAplicacion estado = new EstadoAplicacion(tabla);
            Sonidos sonidos = new Sonidos();
            PanelJuego panel = new PanelJuego(estado, sonidos);
            ControladorJuego controlador = new ControladorJuego(estado, panel, sonidos);
            VentanaJuego ventana = new VentanaJuego(panel);
            ventana.mostrar();
            controlador.iniciar();
        });
    }
}
