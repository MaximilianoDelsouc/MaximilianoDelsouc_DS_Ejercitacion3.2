package com.maximiliano.ejercicio8;

import java.util.Map;

public final class Ejercicio8 {
    private Ejercicio8() {}

    public interface Importador {
        String importar(String contenido);
    }

    private static final class ImportadorCsv implements Importador {
        public String importar(String texto) {
            String[] lineas = texto.strip().split("\\R");
            return "CSV: " + Math.max(0, lineas.length - 1) + " filas; encabezados: " + lineas[0];
        }
    }

    private static final class ImportadorXml implements Importador {
        public String importar(String texto) {
            if (!texto.strip().startsWith("<")) throw new IllegalArgumentException("XML inválido.");
            return "XML: documento leído (" + texto.length() + " caracteres)";
        }
    }

    private static final class ImportadorJson implements Importador {
        public String importar(String texto) {
            String limpio = texto.strip();
            if (!limpio.startsWith("{") && !limpio.startsWith("[")) throw new IllegalArgumentException("JSON inválido.");
            return "JSON: documento leído (" + texto.length() + " caracteres)";
        }
    }

    private abstract static class CreadorImportador {
        protected abstract Importador crearImportador();
        public final String procesar(String contenido) {
            if (contenido == null || contenido.isBlank()) throw new IllegalArgumentException("El contenido está vacío.");
            return crearImportador().importar(contenido);
        }
    }

    private static final class CreadorCsv extends CreadorImportador {
        protected Importador crearImportador() { return new ImportadorCsv(); }
    }

    private static final class CreadorXml extends CreadorImportador {
        protected Importador crearImportador() { return new ImportadorXml(); }
    }

    private static final class CreadorJson extends CreadorImportador {
        protected Importador crearImportador() { return new ImportadorJson(); }
    }

    private static final Map<String, CreadorImportador> CREADORES = Map.of(
            "csv", new CreadorCsv(), "xml", new CreadorXml(), "json", new CreadorJson());

    public static String procesar(String formato, String contenido) {
        CreadorImportador creador = CREADORES.get(formato.toLowerCase());
        if (creador == null) throw new IllegalArgumentException("Formato no soportado: " + formato);
        return creador.procesar(contenido);
    }

    public static void ejecutar() {
        System.out.println("\n-- Importadores --");
        System.out.println(procesar("csv", "id,nombre\n1,Ana\n2,Leo"));
        System.out.println(procesar("xml", "<personas><persona>Ana</persona></personas>"));
        System.out.println(procesar("json", "{\"nombre\":\"Ana\"}"));
    }
}
