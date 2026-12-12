package cubos.modelo.puntajes;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda la tabla en un archivo binario. Formato:
 * int firma, int versión, int cantidad y, por cada puntaje,
 * UTF nombre, int puntos, int oleada, long fecha.
 */
public class RepositorioBinario implements RepositorioPuntajes {
    private static final int FIRMA = 0x4C444355; // "LDCU"
    private static final int VERSION = 1;
    private static final int MAXIMO_REGISTROS = 1000;

    private final File archivo;

    public RepositorioBinario(File archivo) {
        this.archivo = archivo;
    }

    @Override
    public List<Puntaje> cargar() throws IOException {
        List<Puntaje> lista = new ArrayList<>();
        if (!archivo.exists()) {
            return lista;
        }
        try (DataInputStream entrada = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(archivo.toPath())))) {
            if (entrada.readInt() != FIRMA || entrada.readInt() != VERSION) {
                throw new IOException("El archivo no es una tabla de puntajes válida");
            }
            int cantidad = entrada.readInt();
            if (cantidad < 0 || cantidad > MAXIMO_REGISTROS) {
                throw new IOException("Cantidad de registros inválida: " + cantidad);
            }
            for (int i = 0; i < cantidad; i++) {
                lista.add(new Puntaje(entrada.readUTF(), entrada.readInt(),
                        entrada.readInt(), entrada.readLong()));
            }
        }
        return lista;
    }

    @Override
    public void guardar(List<Puntaje> puntajes) throws IOException {
        // Se escribe en un temporal y luego se reemplaza, para no dañar la tabla a medias.
        File temporal = new File(archivo.getPath() + ".tmp");
        try (DataOutputStream salida = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(temporal.toPath())))) {
            salida.writeInt(FIRMA);
            salida.writeInt(VERSION);
            salida.writeInt(puntajes.size());
            for (Puntaje p : puntajes) {
                salida.writeUTF(p.getNombre());
                salida.writeInt(p.getPuntos());
                salida.writeInt(p.getOleada());
                salida.writeLong(p.getFecha());
            }
        }
        Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}
