package cubos.modelo;

/** Mejoras que se eligen al superar una oleada. Duran hasta que termina la partida. */
public enum Mejora {
    POTENCIA("Potencia", "+1 de daño por bala", Integer.MAX_VALUE),
    CADENCIA("Cadencia", "Disparas 20% más rápido", 6),
    CANON("Cañón extra", "Una bala más por disparo", 4),
    ESCUDO("Escudo", "Bloquea el próximo golpe", Integer.MAX_VALUE),
    REPARAR("Reparar", "Recuperas una vida", Integer.MAX_VALUE);

    private final String nombre;
    private final String descripcion;
    private final int nivelMaximo;

    Mejora(String nombre, String descripcion, int nivelMaximo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.nivelMaximo = nivelMaximo;
    }

    /** true si es una mejora que sube de nivel (las otras se usan una vez). */
    public boolean esPermanente() {
        return this == POTENCIA || this == CADENCIA || this == CANON;
    }

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getNivelMaximo() { return nivelMaximo; }
}
