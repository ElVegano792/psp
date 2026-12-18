package practicaSocketsTCP;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ClienteEjer1 {
	public static void main(String[] args) throws UnknownHostException, IOException {
		
		String host = "localhost";
		int puerto = 4000;
		Scanner sc = new Scanner(System.in);
		
		System.out.println("Programa cliente iniciado...");
		Socket cliente = new Socket(host,puerto);
		
		DataOutputStream flujoSalida = new DataOutputStream(cliente.getOutputStream());
		DataInputStream flujoEntrada = new DataInputStream(cliente.getInputStream());
		
		System.out.print("Introduce el texto que quieras pasar a mayúsculas: ");
		String texto = sc.nextLine();
		
		flujoSalida.writeUTF(texto);
		
		System.out.println("Mensaje recibido del servidor: \n\t" + flujoEntrada.readUTF());
		
		System.out.println("Fin del programa cliente.");
		flujoEntrada.close();
		flujoSalida.close();
		cliente.close();
		
	}
}
