package com.maximiliano.ejercicio9;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class Ejercicio9 {
    private Ejercicio9() {}

    public record Configuracion(String direccion, int frecuenciaHz) {
        public Configuracion {
            if (direccion == null || direccion.isBlank() || frecuenciaHz <= 0) {
                throw new IllegalArgumentException("Dirección de hardware y frecuencia positiva son obligatorias.");
            }
        }
    }

    public interface Sensor extends AutoCloseable {
        String leer();
        boolean conectado();
        void close();
    }

    @FunctionalInterface
    public interface FabricaSensor {
        Sensor crear(Configuracion configuracion);
    }

    private abstract static class SensorSimulado implements Sensor {
        private final String protocolo;
        private final Configuracion configuracion;
        private boolean conectado = true;
        private SensorSimulado(String protocolo, Configuracion configuracion) {
            this.protocolo = protocolo;
            this.configuracion = configuracion;
        }
        public synchronized String leer() {
            if (!conectado) throw new IllegalStateException("El sensor está desconectado.");
            return protocolo + " " + configuracion.direccion() + ": temperatura = 23.6 °C";
        }
        public synchronized boolean conectado() { return conectado; }
        public synchronized void close() { conectado = false; }
    }

    private static final class SensorModbus extends SensorSimulado {
        private SensorModbus(Configuracion c) { super("ModBus", c); }
    }
    private static final class SensorI2c extends SensorSimulado {
        private SensorI2c(Configuracion c) { super("I2C", c); }
    }
    private static final class SensorSpi extends SensorSimulado {
        private SensorSpi(Configuracion c) { super("SPI", c); }
    }

    public static final class RegistroFactorias {
        private final Map<String, FabricaSensor> factorias = new ConcurrentHashMap<>();
        private final Map<String, AtomicLong> creaciones = new ConcurrentHashMap<>();

        public void registrar(String protocolo, FabricaSensor fabrica) {
            if (protocolo == null || protocolo.isBlank() || fabrica == null) {
                throw new IllegalArgumentException("El protocolo y su factoría son obligatorios.");
            }
            String clave = protocolo.toUpperCase(java.util.Locale.ROOT);
            creaciones.putIfAbsent(clave, new AtomicLong());
            factorias.put(clave, fabrica);
        }

        public Sensor crear(String protocolo, Configuracion configuracion) {
            if (configuracion == null) throw new IllegalArgumentException("La configuración es obligatoria.");
            if (protocolo == null || protocolo.isBlank()) throw new IllegalArgumentException("El protocolo es obligatorio.");
            String clave = protocolo.toUpperCase(java.util.Locale.ROOT);
            FabricaSensor fabrica = factorias.get(clave);
            if (fabrica == null) throw new IllegalArgumentException("Protocolo no registrado: " + protocolo);
            try {
                Sensor sensor = fabrica.crear(configuracion);
                if (sensor == null) throw new IllegalStateException("La factoría devolvió un sensor nulo.");
                creaciones.get(clave).incrementAndGet();
                return sensor;
            } catch (RuntimeException e) {
                throw new IllegalStateException("No se pudo inicializar el sensor " + protocolo + ".", e);
            }
        }

        public long cantidad(String protocolo) {
            if (protocolo == null) return 0;
            AtomicLong contador = creaciones.get(protocolo.toUpperCase(java.util.Locale.ROOT));
            return contador == null ? 0 : contador.get();
        }
    }

    public static void ejecutar() {
        System.out.println("\n-- Sensores IoT (simulación, sin hardware real) --");
        RegistroFactorias registro = new RegistroFactorias();
        registro.registrar("MODBUS", SensorModbus::new);
        registro.registrar("I2C", SensorI2c::new);
        registro.registrar("SPI", SensorSpi::new);
        registro.registrar("SIMULADO", c -> new SensorModbus(c));

        for (String protocolo : new String[] {"MODBUS", "I2C", "SPI"}) {
            try (Sensor sensor = registro.crear(protocolo, new Configuracion("0x48", 10))) {
                System.out.println(sensor.leer() + " | conectado: " + sensor.conectado());
            }
            System.out.println("Creaciones " + protocolo + ": " + registro.cantidad(protocolo));
        }
    }
}
