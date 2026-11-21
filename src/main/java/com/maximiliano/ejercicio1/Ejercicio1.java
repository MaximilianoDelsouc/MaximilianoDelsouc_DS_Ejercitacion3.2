package com.maximiliano.ejercicio1;

import java.util.List;

public final class Ejercicio1 {
    private Ejercicio1() {}

    public interface Perfil {
        String rol();
        List<String> permisos();
    }

    private record Estudiante() implements Perfil {
        public String rol() { return "Estudiante"; }
        public List<String> permisos() { return List.of("consultar cursos", "entregar trabajos"); }
    }

    private record Docente() implements Perfil {
        public String rol() { return "Docente"; }
        public List<String> permisos() { return List.of("consultar cursos", "publicar notas", "crear cursos"); }
    }

    private abstract static class CreadorPerfil {
        protected abstract Perfil crearPerfil();
        public Perfil registrar() { return crearPerfil(); }
    }

    private static final class CreadorEstudiante extends CreadorPerfil {
        protected Perfil crearPerfil() { return new Estudiante(); }
    }

    private static final class CreadorDocente extends CreadorPerfil {
        protected Perfil crearPerfil() { return new Docente(); }
    }

    public static void ejecutar() {
        System.out.println("\n-- Perfiles de usuario --");
        for (CreadorPerfil creador : List.of(new CreadorEstudiante(), new CreadorDocente())) {
            Perfil perfil = creador.registrar();
            System.out.printf("%s | permisos: %s%n", perfil.rol(), perfil.permisos());
        }
    }
}
