package com.maximiliano.ejercicio2;

import java.util.HashMap;
import java.util.Map;

public final class Ejercicio2 {
    private Ejercicio2() {}

    public interface Almacenamiento {
        void guardar(String nombre, String contenido);
        String recuperar(String nombre);
    }

    private static final class AlmacenamientoMemoria implements Almacenamiento {
        private final String proveedor;
        private final Map<String, String> archivos = new HashMap<>();
        private AlmacenamientoMemoria(String proveedor) { this.proveedor = proveedor; }
        public void guardar(String nombre, String contenido) {
            archivos.put(nombre, contenido);
            System.out.printf("[%s] Guardado: %s%n", proveedor, nombre);
        }
        public String recuperar(String nombre) {
            if (!archivos.containsKey(nombre)) throw new IllegalArgumentException("No existe el archivo: " + nombre);
            return archivos.get(nombre);
        }
    }

    private abstract static class CreadorAlmacenamiento {
        protected abstract Almacenamiento crearAlmacenamiento();
        public void procesarArchivo(String nombre, String contenido) {
            Almacenamiento almacenamiento = crearAlmacenamiento();
            almacenamiento.guardar(nombre, contenido);
            System.out.println("Contenido recuperado: " + almacenamiento.recuperar(nombre));
        }
    }

    private static final class CreadorLocal extends CreadorAlmacenamiento {
        protected Almacenamiento crearAlmacenamiento() { return new AlmacenamientoMemoria("Disco local (demostración)"); }
    }

    private static final class CreadorNube extends CreadorAlmacenamiento {
        protected Almacenamiento crearAlmacenamiento() { return new AlmacenamientoMemoria("Nube (demostración)"); }
    }

    public static void ejecutar() {
        System.out.println("\n-- Almacenamiento de archivos --");
        new CreadorLocal().procesarArchivo("foto.jpg", "contenido multimedia");
        new CreadorNube().procesarArchivo("video.mp4", "contenido multimedia");
    }
}
