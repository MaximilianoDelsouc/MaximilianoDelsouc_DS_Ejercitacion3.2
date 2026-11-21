package com.maximiliano.ejercicio5;

import java.util.Map;

public final class Ejercicio5 {
    private Ejercicio5() {}

    public enum TipoEnemigo { SOLDADO, DRON }

    public interface Enemigo {
        String nombre();
        int salud();
        int danio();
        double velocidad();
        String tactica();
    }

    private record Soldado() implements Enemigo {
        public String nombre() { return "Soldado raso"; }
        public int salud() { return 100; }
        public int danio() { return 15; }
        public double velocidad() { return 1.2; }
        public String tactica() { return "avanzar en cobertura"; }
    }

    private record Dron() implements Enemigo {
        public String nombre() { return "Dron de combate"; }
        public int salud() { return 60; }
        public int danio() { return 25; }
        public double velocidad() { return 2.8; }
        public String tactica() { return "patrullar desde el aire"; }
    }

    private abstract static class CreadorEnemigo {
        protected abstract Enemigo crearEnemigo();
        public Enemigo generar() { return crearEnemigo(); }
    }

    private static final class CreadorSoldado extends CreadorEnemigo {
        protected Enemigo crearEnemigo() { return new Soldado(); }
    }

    private static final class CreadorDron extends CreadorEnemigo {
        protected Enemigo crearEnemigo() { return new Dron(); }
    }

    private static final Map<TipoEnemigo, CreadorEnemigo> CREADORES = Map.of(
            TipoEnemigo.SOLDADO, new CreadorSoldado(),
            TipoEnemigo.DRON, new CreadorDron());

    public static Enemigo generar(TipoEnemigo tipo) {
        CreadorEnemigo creador = CREADORES.get(tipo);
        if (creador == null) throw new IllegalArgumentException("Tipo de enemigo no soportado: " + tipo);
        return creador.generar();
    }

    public static void ejecutar() {
        System.out.println("\n-- Enemigos --");
        for (TipoEnemigo tipo : TipoEnemigo.values()) {
            Enemigo e = generar(tipo);
            System.out.printf("%s | salud: %d | daño: %d | velocidad: %.1f | táctica: %s%n",
                    e.nombre(), e.salud(), e.danio(), e.velocidad(), e.tactica());
        }
    }
}
