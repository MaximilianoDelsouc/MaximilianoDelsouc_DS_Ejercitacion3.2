package com.maximiliano.ejercicio7;

public final class Ejercicio7 {
    private Ejercicio7() {}

    public enum Modo { ESCRITORIO, MOVIL }

    public interface Componente {
        String renderizar();
    }

    public interface Boton extends Componente {
        void hacerClick();
    }

    private record Etiqueta(String texto, int ancho, int alto) implements Componente {
        public String renderizar() { return "Etiqueta \"" + texto + "\" (" + ancho + "x" + alto + ")"; }
    }

    private record BotonVisual(String texto, int ancho, int alto) implements Boton {
        public String renderizar() { return "Botón \"" + texto + "\" (" + ancho + "x" + alto + ")"; }
        public void hacerClick() { System.out.println("Evento: se hizo clic en \"" + texto + "\"."); }
    }

    private abstract static class CreadorInterfaz {
        protected abstract Boton crearBoton(String texto);
        protected abstract Componente crearEtiqueta(String texto);
        public final void mostrarPantalla() {
            Boton boton = crearBoton("Continuar");
            Componente etiqueta = crearEtiqueta("Bienvenido");
            System.out.println(etiqueta.renderizar());
            System.out.println(boton.renderizar());
            boton.hacerClick();
        }
    }

    private static final class CreadorEscritorio extends CreadorInterfaz {
        protected Boton crearBoton(String texto) { return new BotonVisual(texto, 180, 48); }
        protected Componente crearEtiqueta(String texto) { return new Etiqueta(texto, 400, 32); }
    }

    private static final class CreadorMovil extends CreadorInterfaz {
        protected Boton crearBoton(String texto) { return new BotonVisual(texto, 320, 56); }
        protected Componente crearEtiqueta(String texto) { return new Etiqueta(texto, 320, 40); }
    }

    public static void ejecutar() {
        System.out.println("\n-- Interfaz gráfica --");
        renderizar(Modo.ESCRITORIO, new CreadorEscritorio());
        renderizar(Modo.MOVIL, new CreadorMovil());
    }

    private static void renderizar(Modo modo, CreadorInterfaz creador) {
        System.out.println("Modo " + modo + ":");
        creador.mostrarPantalla();
    }
}
