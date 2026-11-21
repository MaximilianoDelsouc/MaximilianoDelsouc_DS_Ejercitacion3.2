package com.maximiliano.ejercicio6;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Locale;

public final class Ejercicio6 {
    private Ejercicio6() {}

    public record Pedido(double pesoKg, double distanciaKm, String zona) {
        public Pedido {
            if (!Double.isFinite(pesoKg) || pesoKg <= 0 || !Double.isFinite(distanciaKm) || distanciaKm < 0
                    || zona == null || zona.isBlank()) {
                throw new IllegalArgumentException("Peso, distancia o zona de destino inválidos.");
            }
        }
    }

    public record Cotizacion(BigDecimal costo, String plazo) {}
    public record EnvioCotizado(String transportista, Cotizacion cotizacion) {}

    public interface Envio {
        Cotizacion cotizar(Pedido pedido);
    }

    private static final class CorreoPostal implements Envio {
        public Cotizacion cotizar(Pedido p) {
            return new Cotizacion(BigDecimal.valueOf(350 + p.pesoKg() * 120 + p.distanciaKm() * 2)
                    .setScale(2, java.math.RoundingMode.HALF_UP), "5 a 8 días");
        }
    }

    private static final class ExpresoPrivado implements Envio {
        public Cotizacion cotizar(Pedido p) {
            return new Cotizacion(BigDecimal.valueOf(800 + p.pesoKg() * 210 + p.distanciaKm() * 4)
                    .setScale(2, java.math.RoundingMode.HALF_UP), "1 a 2 días");
        }
    }

    private static final class RetiroSucursal implements Envio {
        public Cotizacion cotizar(Pedido p) {
            return new Cotizacion(BigDecimal.valueOf(150 + p.pesoKg() * 50)
                    .setScale(2, java.math.RoundingMode.HALF_UP), "Disponible en 3 días");
        }
    }

    private abstract static class CreadorEnvio {
        protected abstract Envio crearEnvio();
        protected abstract void validarDestino(Pedido pedido);
        public Cotizacion cotizar(Pedido pedido) {
            if (pedido == null) throw new IllegalArgumentException("El pedido es obligatorio.");
            validarDestino(pedido);
            return crearEnvio().cotizar(pedido);
        }
    }

    private static final class CreadorPostal extends CreadorEnvio {
        protected Envio crearEnvio() { return new CorreoPostal(); }
        protected void validarDestino(Pedido p) {
            if (!p.zona().equalsIgnoreCase("nacional")) throw new IllegalArgumentException("Correo postal: solo destinos nacionales.");
        }
    }

    private static final class CreadorExpreso extends CreadorEnvio {
        protected Envio crearEnvio() { return new ExpresoPrivado(); }
        protected void validarDestino(Pedido p) {
            if (!Map.of("nacional", true, "metropolitana", true).containsKey(p.zona().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Envío expreso: zona no cubierta.");
            }
        }
    }

    private static final class CreadorSucursal extends CreadorEnvio {
        protected Envio crearEnvio() { return new RetiroSucursal(); }
        protected void validarDestino(Pedido p) {
            if (p.zona().isBlank()) throw new IllegalArgumentException("Debe indicar una sucursal de retiro.");
        }
    }

    private static final Map<String, CreadorEnvio> CREADORES_POR_ZONA = Map.of(
            "nacional", new CreadorPostal(),
            "metropolitana", new CreadorExpreso());

    public static EnvioCotizado cotizarAutomaticamente(Pedido pedido) {
        if (pedido == null) throw new IllegalArgumentException("El pedido es obligatorio.");
        CreadorEnvio creador = CREADORES_POR_ZONA.get(pedido.zona().toLowerCase(Locale.ROOT));
        if (creador == null) throw new IllegalArgumentException("No hay transportista automático para la zona " + pedido.zona());
        String transportista = pedido.zona().equalsIgnoreCase("metropolitana") ? "Expreso privado" : "Correo postal";
        return new EnvioCotizado(transportista, creador.cotizar(pedido));
    }

    public static void ejecutar() {
        System.out.println("\n-- Envíos logísticos --");
        Pedido pedido = new Pedido(2.5, 120, "nacional");
        imprimir("Correo postal", new CreadorPostal().cotizar(pedido));
        imprimir("Expreso privado", new CreadorExpreso().cotizar(pedido));
        imprimir("Retiro en sucursal", new CreadorSucursal().cotizar(pedido));
        Pedido metropolitano = new Pedido(2.5, 35, "metropolitana");
        EnvioCotizado automatico = cotizarAutomaticamente(metropolitano);
        imprimir("Selección automática (" + automatico.transportista() + ")", automatico.cotizacion());
    }

    private static void imprimir(String transportista, Cotizacion c) {
        System.out.printf("%s | costo: $%s | plazo: %s%n", transportista, c.costo(), c.plazo());
    }
}
