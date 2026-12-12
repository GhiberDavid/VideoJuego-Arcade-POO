package cubos.modelo.entidades;

/** Proyectil de la nave. Desaparece al golpear un cubo o al salir por arriba. */
public class Bala extends Entidad {
    private final double velocidad;
    private final int dano;

    public Bala(double x, double y, double velocidad, int dano) {
        super(x, y, 6, 14);
        this.velocidad = velocidad;
        this.dano = dano;
    }

    @Override
    public void actualizar(double dt) {
        y -= velocidad * dt;
        if (y < -alto) {
            eliminar();
        }
    }

    public int getDano() { return dano; }
}
