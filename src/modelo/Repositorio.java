package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Guarda un objeto por línea. Cada entidad define su representación en TXT */
public class Repositorio<T> {
    private final Path archivo;
    public Repositorio(String nombre) {
        archivo = Paths.get("datos_parcial", nombre);
    }
    
    /** APPEND conserva los registros cuando se vuelve a abrir la aplicación */
    public synchronized void prepararArchivo() throws IOException {
        Files.createDirectories(archivo.getParent());
        try (java.io.BufferedWriter salida = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // Abrir y cerrar comprueba que el archivo está disponible para escribir
        }
    }
    
    public synchronized void guardar(T objeto) throws IOException {
        Files.createDirectories(archivo.getParent());
        Files.writeString(archivo, objeto.toString() + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    public synchronized List<String> leerLineas() throws IOException {
        if (Files.notExists(archivo)) return new ArrayList<String>();
        return Files.readAllLines(archivo, StandardCharsets.UTF_8);
    }
}