package cubos.modelo.puntajes;

import java.io.IOException;
import java.util.List;

/** Lugar donde se guardan los puntajes. */
public interface RepositorioPuntajes {
    List<Puntaje> cargar() throws IOException;

    void guardar(List<Puntaje> puntajes) throws IOException;
}
