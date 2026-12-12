package cubos.modelo.entidades;

import cubos.modelo.Config;

/** Enemigo: necesita tantos disparos como indique su número. */
public class Cubo extends Entidad {
    private int vida;
    private final int vidaMaxima;
    private final double velocidad;
    private double destello;

    public Cubo(double x, double y, int vida, double velocidad) {
        super(x, y, Config.LADO_CUBO, Config.LADO_CUBO);
        this.vida = vida;
        this.vidaMaxima = vida;
        this.velocidad = velocidad;
    }

    @Override
    public void actualizar(double dt) {
        y += velocidad * dt;
        destello = Math.max(0, destello - dt);
    }

    /** Resta vida y devuelve el daño realmente aplicado. */
    public int recibirDano(int dano) {
        int aplicado = Math.min(dano, vida);
        vida -= aplicado;
        destello = 0.07;
        if (vida == 0) {
            eliminar();
        }
        return aplicado;
    }

    /** Solo se le puede disparar cuando ya entró a la pantalla. */
    public boolean esVisible() {
        return y + alto / 2 > 0;
    }

    /** true si el borde de abajo cruzó la línea de defensa. */
    public boolean cruzoLinea() {
        return y + alto / 2 >= Config.LINEA_DEFENSA;
    }

    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public boolean estaDestellando() { return destello > 0; }
}
