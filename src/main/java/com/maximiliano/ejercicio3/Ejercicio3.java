package com.maximiliano.ejercicio3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public final class Ejercicio3 {
    private Ejercicio3() {}

    public interface Alerta {
        void enviar(String mensaje) throws IOException;
    }

    private static final class AlertaConsola implements Alerta {
        public void enviar(String mensaje) {
            System.out.println("[CONSOLA] " + mensaje);
        }
    }

    private static final class AlertaArchivo implements Alerta {
        private final Path archivo;
        private AlertaArchivo(Path archivo) { this.archivo = archivo; }
        public void enviar(String mensaje) throws IOException {
            String linea = LocalDateTime.now() + " [ALERTA] " + mensaje + System.lineSeparator();
            Files.writeString(archivo, linea, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("Alerta registrada en " + archivo.toAbsolutePath());
        }
    }

    private abstract static class CreadorAlerta {
        protected abstract Alerta crearAlerta();
        public void notificar(String mensaje) throws IOException { crearAlerta().enviar(mensaje); }
    }

    private static final class CreadorConsola extends CreadorAlerta {
        protected Alerta crearAlerta() { return new AlertaConsola(); }
    }

    private static final class CreadorArchivo extends CreadorAlerta {
        protected Alerta crearAlerta() { return new AlertaArchivo(Path.of("alertas.log")); }
    }

    public static void ejecutar() throws IOException {
        System.out.println("\n-- Alertas por canal --");
        new CreadorConsola().notificar("Uso de CPU superior al 90 %.");
        new CreadorArchivo().notificar("Temperatura del servidor elevada.");
    }
}
