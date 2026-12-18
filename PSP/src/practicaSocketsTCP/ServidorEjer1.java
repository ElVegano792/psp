package practicaSocketsTCP;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorEjer1 {
	public static void main(String[] args) throws IOException {
		
//		Haz un programa servidor de socket TCP que reciba un texto de un cliente, lo convierta a
//		mayúsculas y se lo devuelva al cliente.
//		Haz un programa cliente TCP que pida por consola un texto, se lo envie al servidor y la
//		respuesta la pinte por pantalla
		
		int numeroPuerto = 4000;
		ServerSocket servidor = new ServerSocket(numeroPuerto);
		Socket clienteConectado = null;
		System.out.println("Esperando al cliente...");
		clienteConectado = servidor.accept();
		
		InputStream entrada = null;
		entrada = clienteConectado.getInputStream();
		DataInputStream flujoEntrada = new DataInputStream(entrada);
		
		OutputStream salida = null;
		salida = clienteConectado.getOutputStream();
		DataOutputStream flujoSalida = new DataOutputStream(salida);
		
		String texto = flujoEntrada.readUTF();
		String textoNuevo = texto.toUpperCase();
		flujoSalida.writeUTF(textoNuevo);
		entrada.close();
		flujoEntrada.close();
		salida.close();
		flujoSalida.close();
		clienteConectado.close();
		servidor.close();
		
	}
}
