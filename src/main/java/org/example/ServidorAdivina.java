package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

/**
 * Servidor "Adivina el número".
 * Por cada cliente que se conecta genera un número secreto entre 1 y 100 y
 * responde a cada intento con "MAYOR", "MENOR" o "CORRECTO <intentos>".
 * Al acertar, cierra la conexión y vuelve a accept() para el siguiente cliente.
 */
public class ServidorAdivina {

    private static final int PUERTO = 5002;
    private static final int MINIMO = 1;
    private static final int MAXIMO = 100;

    public static void main(String[] args) {
        Random random = new Random();

        // ServerSocket en el puerto 5002 (se cierra solo con try-with-resources)
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor 'Adivina el número' en puerto " + PUERTO);

            // Bucle principal: una partida por cliente
            while (true) {
                try (Socket cliente = servidor.accept();
                     BufferedReader entrada = new BufferedReader(
                             new InputStreamReader(cliente.getInputStream()));
                     PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {

                    // Nueva partida: nuevo número secreto y contador a cero
                    int secreto = random.nextInt(MAXIMO - MINIMO + 1) + MINIMO;
                    int intentos = 0;
                    System.out.println("Nuevo cliente. Número secreto: " + secreto);

                    String linea;
                    while ((linea = entrada.readLine()) != null) {
                        int intento;
                        try {
                            intento = Integer.parseInt(linea.trim());
                        } catch (NumberFormatException e) {
                            // Entrada no numérica: avisamos y no cuenta como intento
                            salida.println("ERROR");
                            continue;
                        }

                        intentos++;
                        if (secreto > intento) {
                            salida.println("MAYOR");
                        } else if (secreto < intento) {
                            salida.println("MENOR");
                        } else {
                            // Acierto: enviamos los intentos y salimos (se cierra la conexión)
                            salida.println("CORRECTO " + intentos);
                            System.out.println("Cliente acertó en " + intentos + " intentos.");
                            break;
                        }
                    }

                    if (linea == null) {
                        System.out.println("El cliente se desconectó sin acertar.");
                    }
                } catch (IOException e) {
                    System.err.println("Error con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
