package com.maximiliano;

import com.maximiliano.ejercicio1.Ejercicio1;
import com.maximiliano.ejercicio2.Ejercicio2;
import com.maximiliano.ejercicio3.Ejercicio3;
import com.maximiliano.ejercicio4.Ejercicio4;
import com.maximiliano.ejercicio5.Ejercicio5;
import com.maximiliano.ejercicio6.Ejercicio6;
import com.maximiliano.ejercicio7.Ejercicio7;
import com.maximiliano.ejercicio8.Ejercicio8;
import com.maximiliano.ejercicio9.Ejercicio9;
import com.maximiliano.ejercicio10.Ejercicio10;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException, GeneralSecurityException {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean continuar = true;
            while (continuar) {
                mostrarMenu();
                System.out.print("Seleccione una opción: ");
                String opcion = scanner.nextLine().trim();
                switch (opcion) {
                    case "1" ->
                        Ejercicio1.ejecutar();
                    case "2" ->
                        Ejercicio2.ejecutar();
                    case "3" ->
                        Ejercicio3.ejecutar();
                    case "4" ->
                        Ejercicio4.ejecutar();
                    case "5" ->
                        Ejercicio5.ejecutar();
                    case "6" ->
                        Ejercicio6.ejecutar();
                    case "7" ->
                        Ejercicio7.ejecutar();
                    case "8" ->
                        Ejercicio8.ejecutar();
                    case "9" ->
                        Ejercicio9.ejecutar();
                    case "10" ->
                        Ejercicio10.ejecutar();
                    case "0" ->
                        continuar = false;
                    default ->
                        System.out.println("Opción inválida. Elija un número del 0 al 10.");
                }
                if (continuar) {
                    System.out.println("\nPresione Enter para volver al menú.");
                    scanner.nextLine();
                }
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== Menú ===");
        System.out.println("1. Perfiles de usuario");
        System.out.println("2. Almacenamiento de archivos");
        System.out.println("3. Alertas por canal");
        System.out.println("4. Generadores de comprobantes");
        System.out.println("5. Enemigos de videojuego");
        System.out.println("6. Métodos de envío");
        System.out.println("7. Componentes de interfaz");
        System.out.println("8. Importadores de datos");
        System.out.println("9. Sensores ambientales IoT");
        System.out.println("10. Títulos de propiedad");
        System.out.println("0. Salir");
    }
}
