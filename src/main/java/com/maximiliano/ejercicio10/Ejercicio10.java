package com.maximiliano.ejercicio10;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

public final class Ejercicio10 {
    private Ejercicio10() {}

    public record Solicitud(String identidad, String parcela, String domicilio,
                            String jurisdiccion, String oficinaRegistral) {}

    public record Titulo(String codigoValidacion, String jurisdiccion,
                         String contenido, String firmaDigital) {}

    public interface CreadorTitulo {
        Titulo emitir(Solicitud solicitud) throws GeneralSecurityException;
    }

    private abstract static class CreadorNotarial implements CreadorTitulo {
        private final KeyPair claves;
        private CreadorNotarial(KeyPair claves) { this.claves = claves; }
        protected abstract String jurisdiccion();
        protected abstract void validarReglasLocales(Solicitud solicitud);

        public final Titulo emitir(Solicitud solicitud) throws GeneralSecurityException {
            validarSolicitud(solicitud);
            validarReglasLocales(solicitud);
            String contenido = String.join("|", jurisdiccion(), solicitud.identidad().trim(),
                    solicitud.parcela().trim(), solicitud.domicilio().trim(),
                    solicitud.oficinaRegistral().trim(), UUID.randomUUID().toString());
            byte[] datos = contenido.getBytes(StandardCharsets.UTF_8);
            String codigo = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(datos));
            Signature firmador = Signature.getInstance("Ed25519");
            firmador.initSign(claves.getPrivate());
            firmador.update(datos);
            String firma = Base64.getEncoder().encodeToString(firmador.sign());
            return new Titulo(codigo, jurisdiccion(), contenido, firma);
        }

        private void validarSolicitud(Solicitud s) {
            if (s == null || vacio(s.identidad()) || vacio(s.parcela()) || vacio(s.domicilio())
                    || vacio(s.jurisdiccion()) || vacio(s.oficinaRegistral())) {
                throw new IllegalArgumentException("Faltan datos legales obligatorios; no se emitió el título.");
            }
            if (!jurisdiccion().equalsIgnoreCase(s.jurisdiccion().trim())) {
                throw new IllegalArgumentException("La solicitud no corresponde a la jurisdicción de esta factoría.");
            }
        }

        private static boolean vacio(String valor) { return valor == null || valor.isBlank(); }
    }

    private static final class CreadorArgentina extends CreadorNotarial {
        private CreadorArgentina(KeyPair claves) { super(claves); }
        protected String jurisdiccion() { return "Argentina"; }
        protected void validarReglasLocales(Solicitud s) {
            if (!s.identidad().trim().matches("\\d{7,11}")) {
                throw new IllegalArgumentException("La identificación argentina debe tener entre 7 y 11 dígitos.");
            }
            if (!s.parcela().trim().matches("[A-Za-z0-9-]{3,30}")) {
                throw new IllegalArgumentException("El identificador catastral tiene un formato inválido.");
            }
        }
    }

    private static final class CreadorUruguay extends CreadorNotarial {
        private CreadorUruguay(KeyPair claves) { super(claves); }
        protected String jurisdiccion() { return "Uruguay"; }
        protected void validarReglasLocales(Solicitud s) {
            if (s.identidad().trim().length() < 6 || s.parcela().trim().length() < 3) {
                throw new IllegalArgumentException("Identidad o padrón uruguayo inválidos.");
            }
        }
    }

    private static KeyPair generarClaves() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    public static void ejecutar() throws GeneralSecurityException {
        System.out.println("\n-- Títulos de propiedad --");
        System.out.println("Demostración académica: las claves se generan en memoria; no es una firma notarial oficial.");
        CreadorTitulo creador = new CreadorArgentina(generarClaves());
        Solicitud solicitud = new Solicitud("30123456", "ABC-1234", "Av. Ejemplo 123",
                "Argentina", "Registro de la Propiedad");
        Titulo titulo = creador.emitir(solicitud);
        System.out.println("Título emitido para: " + titulo.jurisdiccion());
        System.out.println("Código SHA-256: " + titulo.codigoValidacion());
        System.out.println("Firma Ed25519 (Base64): " + titulo.firmaDigital());
    }
}
