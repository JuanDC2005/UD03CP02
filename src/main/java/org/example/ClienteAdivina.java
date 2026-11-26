package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;

/**
 * Cliente "Adivina el número".
 * Lee intentos por teclado, los envía al servidor y muestra la respuesta
 * hasta recibir "CORRECTO <intentos>".
 */
public class ClienteAdivina {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5002;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Conectado al juego 'Adivina el número'.");
            System.out.println("He pensado un número entre 1 y 100. Adivínalo.");

            String intento;
            while ((intento = teclado.readLine()) != null) {
                intento = intento.trim();

                // Validamos en el cliente para no enviar basura al servidor
                if (!esNumeroValido(intento)) {
                    System.out.println("Introduce un número entero entre 1 y 100.");
                    continue;
                }

                salida.println(intento);
                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }
                System.out.println(respuesta);

                if (respuesta.startsWith("CORRECTO")) {
                    System.out.println("¡Enhorabuena!");
                    break;
                }
            }
        } catch (ConnectException e) {
            System.err.println("No se pudo conectar a " + HOST + ":" + PUERTO
                    + ". ¿Has arrancado primero ServidorAdivina?");
        } catch (IOException e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }

    private static boolean esNumeroValido(String texto) {
        try {
            int n = Integer.parseInt(texto);
            return n >= 1 && n <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
