package practicaSocketsTCP;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorEjer2 {

	public static void main(String[] args) throws IOException {

		int numeroPuerto = 2012;
		ServerSocket servidor = new ServerSocket(numeroPuerto);
		System.out.println("Esperando al cliente...");
		Socket clienteConectado = servidor.accept();
		System.out.println("Cliente conectado.");

		DataInputStream flujoEntrada = new DataInputStream(clienteConectado.getInputStream());
		DataOutputStream flujoSalida = new DataOutputStream(clienteConectado.getOutputStream());

		int MAX_INTENTOS = 5;
		int numeroSecreto = (int) (Math.random() * 101); // 0..100

		int intentos = 0;
		boolean fin = false;

		while (!fin) {
			int numero = flujoEntrada.readInt();
			intentos++;
			System.out.println("Intento " + intentos + ": el cliente dice " + numero);

			String respuesta;
			if (numero == numeroSecreto) {
				respuesta = "¡Has acertado el número! Era " + numeroSecreto + ".";
				fin = true;
			} else {
				if (numero > numeroSecreto) {
					respuesta = "El número es menor.";
				} else {
					respuesta = "El número es mayor.";
				}
				if (intentos == MAX_INTENTOS) {
					respuesta += " Te has quedado sin intentos. Era " + numeroSecreto + ".";
					fin = true;
				} else {
					respuesta += " Te quedan " + (MAX_INTENTOS - intentos) + " intentos.";
				}
			}

			flujoSalida.writeUTF(respuesta);
			flujoSalida.writeBoolean(fin);
			flujoSalida.flush();
		}

		System.out.println("Partida terminada. Cerrando servidor.");
		flujoEntrada.close();
		flujoSalida.close();
		clienteConectado.close();
		servidor.close();
	}
}
