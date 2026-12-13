package cubos.modelo.entidades;

import cubos.modelo.Config;

/** Proyectil de la nave. Desaparece al golpear un cubo o al salir de la pantalla. */
public class Bala extends Entidad {
    private final double velocidadX;
    private final double velocidadY;
    private final int dano;

    /** velocidadX permite abrir las balas en abanico cuando hay varios cañones. */
    public Bala(double x, double y, double velocidadX, double velocidadY, int dano) {
        super(x, y, 6, 14);
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
        this.dano = dano;
    }

    @Override
    public void actualizar(double dt) {
        x += velocidadX * dt;
        y -= velocidadY * dt;
        if (y < -alto || x < -ancho || x > Config.ANCHO + ancho) {
            eliminar();
        }
    }

    public int getDano() { return dano; }
}
