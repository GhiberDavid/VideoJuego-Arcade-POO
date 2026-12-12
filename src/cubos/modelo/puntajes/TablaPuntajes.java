package cubos.modelo.puntajes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Los 10 mejores puntajes. */
public class TablaPuntajes {
    public static final int MAXIMO = 10;

    private final RepositorioPuntajes repositorio;
    private final List<Puntaje> puntajes = new ArrayList<>();

    public TablaPuntajes(RepositorioPuntajes repositorio) {
        this.repositorio = repositorio;
        try {
            puntajes.addAll(repositorio.cargar());
        } catch (IOException e) {
            System.err.println("No se pudieron leer los puntajes: " + e);
        }
        ordenarYRecortar();
    }

    public boolean califica(int puntos) {
        return puntos > 0
                && (puntajes.size() < MAXIMO || puntos > puntajes.get(puntajes.size() - 1).getPuntos());
    }

    /** Agrega el puntaje y lo guarda. Devuelve false si no se pudo escribir el archivo. */
    public boolean registrar(String nombre, int puntos, int oleada) {
        puntajes.add(new Puntaje(nombre, puntos, oleada, System.currentTimeMillis()));
        ordenarYRecortar();
        try {
            repositorio.guardar(puntajes);
            return true;
        } catch (IOException e) {
            System.err.println("No se pudieron guardar los puntajes: " + e);
            return false;
        }
    }

    private void ordenarYRecortar() {
        Collections.sort(puntajes);
        while (puntajes.size() > MAXIMO) {
            puntajes.remove(puntajes.size() - 1);
        }
    }

    public List<Puntaje> getPuntajes() {
        return Collections.unmodifiableList(puntajes);
    }
}
