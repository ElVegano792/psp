package practicaSocketsTCP;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class ClienteEjer2 {

	public static void main(String[] args) throws IOException {

		String host = "localhost";
		int puerto = 2012;
		Scanner sc = new Scanner(System.in);

		System.out.println("Programa cliente iniciado...");
		Socket cliente = new Socket(host, puerto);

		DataOutputStream flujoSalida = new DataOutputStream(cliente.getOutputStream());
		DataInputStream flujoEntrada = new DataInputStream(cliente.getInputStream());

		boolean fin = false;
		while (!fin) {
			System.out.print("Dime un número del 0 al 100: ");
			int numero = sc.nextInt();

			flujoSalida.writeInt(numero);
			flujoSalida.flush();

			String respuesta = flujoEntrada.readUTF();
			fin = flujoEntrada.readBoolean();
			System.out.println(respuesta);
		}

		System.out.println("Fin del programa cliente.");
		sc.close();
		flujoEntrada.close();
		flujoSalida.close();
		cliente.close();
	}
}
