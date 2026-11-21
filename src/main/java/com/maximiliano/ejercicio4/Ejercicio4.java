package com.maximiliano.ejercicio4;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Ejercicio4 {
    private Ejercicio4() {}

    public record Comprobante(String concepto, BigDecimal subtotal) {
        public Comprobante {
            if (concepto == null || concepto.isBlank()) throw new IllegalArgumentException("El concepto es obligatorio.");
            if (subtotal == null || subtotal.signum() < 0) throw new IllegalArgumentException("El subtotal no puede ser negativo.");
        }
    }

    public interface Generador {
        String generar(Comprobante comprobante);
    }

    private static final class GeneradorPdf implements Generador {
        public String generar(Comprobante c) {
            BigDecimal impuesto = c.subtotal().multiply(new BigDecimal("0.21")).setScale(2, RoundingMode.HALF_UP);
            return "FACTURA PDF (representación de demostración)\nConcepto: " + c.concepto()
                    + "\nSubtotal: $" + c.subtotal().setScale(2, RoundingMode.HALF_UP)
                    + "\nIVA (21 %): $" + impuesto + "\nTotal: $" + c.subtotal().add(impuesto).setScale(2, RoundingMode.HALF_UP);
        }
    }

    private static final class GeneradorTicket implements Generador {
        public String generar(Comprobante c) {
            BigDecimal total = c.subtotal().multiply(new BigDecimal("1.21")).setScale(2, RoundingMode.HALF_UP);
            return "=== TICKET ===\n" + c.concepto() + "\nTOTAL: $" + total + "\nIVA incluido";
        }
    }

    private abstract static class CreadorComprobante {
        protected abstract Generador crearGenerador();
        public String emitir(Comprobante comprobante) {
            validar(comprobante);
            return crearGenerador().generar(comprobante);
        }
        private void validar(Comprobante c) {
            if (c == null || c.subtotal() == null || c.subtotal().signum() < 0) {
                throw new IllegalArgumentException("Los datos monetarios del comprobante no son válidos.");
            }
        }
    }

    private static final class CreadorPdf extends CreadorComprobante {
        protected Generador crearGenerador() { return new GeneradorPdf(); }
    }

    private static final class CreadorTicket extends CreadorComprobante {
        protected Generador crearGenerador() { return new GeneradorTicket(); }
    }

    public static void ejecutar() {
        System.out.println("\n-- Comprobantes --");
        Comprobante comprobante = new Comprobante("Venta de libros", new BigDecimal("12500.00"));
        System.out.println(new CreadorPdf().emitir(comprobante));
        System.out.println(new CreadorTicket().emitir(comprobante));
    }
}
