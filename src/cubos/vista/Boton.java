package cubos.vista;

import java.awt.Rectangle;

/** Zona clicable de una pantalla. */
public class Boton {
    private final Rectangle zona;
    private final Accion accion;
    private final String texto;
    private final String detalle;

    Boton(int x, int y, int ancho, int alto, Accion accion, String texto, String detalle) {
        this.zona = new Rectangle(x, y, ancho, alto);
        this.accion = accion;
        this.texto = texto;
        this.detalle = detalle;
    }

    public Rectangle getZona() { return zona; }
    public Accion getAccion() { return accion; }
    public String getTexto() { return texto; }
    public String getDetalle() { return detalle; }
}
