package practicaSocketsTCP;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ClienteEjer3 {

	public static void main(String[] args) throws IOException {
		
		int numeroPuerto = 6000;// Puerto
		ServerSocket servidor = new ServerSocket(numeroPuerto);
		Socket clienteConectado = null, clienteConectado2 = null;
		System.out.println("Esperando al cliente.....");
		clienteConectado = servidor.accept();
//		clienteConectado2 = servidor.accept();

		// CREO FLUJO DE ENTRADA DEL CLIENTE
		InputStream entrada = null;
		entrada = clienteConectado.getInputStream();
		DataInputStream flujoEntrada = new DataInputStream(entrada);

		// CREO FLUJO DE SALIDA AL CLIENTE
		OutputStream salida = null;
		salida = clienteConectado.getOutputStream();
		DataOutputStream flujoSalida = new DataOutputStream(salida);

		
		InputStream entrada2 = null;
		entrada2 = clienteConectado2.getInputStream();
		DataInputStream flujoEntrada2 = new DataInputStream(entrada2);

		OutputStream salida2 = null;
		salida2 = clienteConectado2.getOutputStream();
		DataOutputStream flujoSalida2 = new DataOutputStream(salida2);

		String nombre2 = flujoEntrada2.readUTF();
		
		
		String nombre = flujoEntrada.readUTF();
		flujoSalida.writeUTF("HOLA " + nombre);
		
		// ENVIO UN SALUDO AL CLIENTE
		flujoSalida.writeUTF("HOLA ademas de ti está copnectado: " + nombre2);
		flujoSalida2.writeUTF("HOLA ademas de ti está copnectado: " + nombre);
		
	}

}
