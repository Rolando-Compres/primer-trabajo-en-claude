package biblioteca.persistencia;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import biblioteca.modelo.Autor;
import biblioteca.modelo.Libro;

/**
 * Se encarga de guardar y cargar la información de la biblioteca en disco.
 * <ul>
 *   <li>Formato principal: archivo binario <b>.dat</b> (serialización).</li>
 *   <li>Exportación: archivos <b>.csv</b> que se pueden abrir en Excel.</li>
 * </ul>
 */
public class GestorArchivos {

    public static final String EXTENSION = "dat";

    /** Guarda todos los datos en el archivo indicado. */
    public void guardar(DatosBiblioteca datos, File archivo) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(datos);
        }
    }

    /** Carga los datos guardados previamente con {@link #guardar}. */
    public DatosBiblioteca cargar(File archivo) throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            return (DatosBiblioteca) entrada.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El archivo no tiene un formato válido de biblioteca.", e);
        }
    }

    /** Exporta la lista de libros a un archivo CSV. */
    public void exportarLibrosCsv(List<Libro> libros, File archivo) throws IOException {
        try (BufferedWriter w = abrirCsv(archivo)) {
            w.write("ID;Título;Autor;Género;Año;Páginas;ISBN;Descripción");
            w.newLine();
            for (Libro l : libros) {
                w.write(l.getId() + ";" + csv(l.getTitulo()) + ";"
                        + csv(l.getAutor() == null ? "" : l.getAutor().getNombreCompleto()) + ";"
                        + csv(l.getGenero() == null ? "" : l.getGenero().getNombreVisible()) + ";"
                        + l.getAnioPublicacion() + ";" + l.getPaginas() + ";"
                        + csv(l.getIsbn()) + ";" + csv(l.getDescripcion()));
                w.newLine();
            }
        }
    }

    /** Exporta la lista de autores a un archivo CSV. */
    public void exportarAutoresCsv(List<Autor> autores, File archivo) throws IOException {
        try (BufferedWriter w = abrirCsv(archivo)) {
            w.write("ID;Nombre;Apellido;Nacionalidad;Año de nacimiento;Biografía");
            w.newLine();
            for (Autor a : autores) {
                w.write(a.getId() + ";" + csv(a.getNombre()) + ";" + csv(a.getApellido()) + ";"
                        + csv(a.getNacionalidad()) + ";" + a.getAnioNacimiento() + ";"
                        + csv(a.getBiografia()));
                w.newLine();
            }
        }
    }

    private BufferedWriter abrirCsv(File archivo) throws IOException {
        BufferedWriter w = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8));
        w.write('﻿'); // BOM para que Excel reconozca los acentos
        return w;
    }

    private String csv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace("\r", " ").replace("\n", " ").replace("\"", "\"\"");
        return "\"" + limpio + "\"";
    }
}
