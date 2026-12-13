package cubos.modelo.entidades;

import cubos.modelo.Config;

/** Enemigo: necesita tantos disparos como indique su número. Baja y se desliza de lado. */
public class Cubo extends Entidad {
    private int vida;
    private final int vidaMaxima;
    private double velocidadX;
    private final double velocidadY;
    private double destello;

    public Cubo(double x, double y, int vida, double velocidadX, double velocidadY) {
        this(x, y, Config.LADO_CUBO, vida, velocidadX, velocidadY);
    }

    /** Para subclases de otro tamaño (por ejemplo, el mini jefe). */
    protected Cubo(double x, double y, double lado, int vida, double velocidadX, double velocidadY) {
        super(x, y, lado, lado);
        this.vida = vida;
        this.vidaMaxima = vida;
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
    }

    @Override
    public void actualizar(double dt) {
        x += velocidadX * dt;
        y += velocidadY * dt;
        rebotarEnBordes();
        destello = Math.max(0, destello - dt);
    }

    /** Si toca un borde lateral, vuelve hacia dentro. */
    public void rebotarEnBordes() {
        if (x < ancho / 2) {
            x = ancho / 2;
            velocidadX = Math.abs(velocidadX);
        } else if (x > Config.ANCHO - ancho / 2) {
            x = Config.ANCHO - ancho / 2;
            velocidadX = -Math.abs(velocidadX);
        }
    }

    /** Mueve el cubo un poco; se usa para separarlo de otro. */
    public void desplazar(double dx, double dy) {
        x += dx;
        y += dy;
    }

    /** Hace que el cubo se mueva hacia la izquierda (-1) o la derecha (1). */
    public void orientarX(double signo) {
        velocidadX = Math.copySign(velocidadX, signo);
    }

    /** Coloca el cubo en otra posición (al aparecer). */
    public void colocar(double nuevaX, double nuevaY) {
        x = nuevaX;
        y = nuevaY;
    }

    /** Si es true, el cubo no se destruye al chocar con la nave (lo redefine MiniJefe). */
    public boolean sobreviveAlChoque() {
        return false;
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
        return y + alto / 2 > Config.ALTO_MARCADOR;
    }

    /** true si el borde de abajo cruzó la línea de defensa. */
    public boolean cruzoLinea() {
        return y + alto / 2 >= Config.LINEA_DEFENSA;
    }

    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public double getVelocidadX() { return velocidadX; }
    public boolean estaDestellando() { return destello > 0; }
}
