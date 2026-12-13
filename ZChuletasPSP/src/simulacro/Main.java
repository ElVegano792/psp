package simulacro;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ej57_pizzeria.Pizzero;

/**
 * EXAMEN DE PRUEBA: EL FOOD TRUCK DEL FESTIVAL
 *
 * Un food truck quiere simular su noche de trabajo.
 *
 *  1) Hay 3 cocineros: dos hacen hamburguesas NORMALES (60 a 100 ms cada una)
 *     y uno hace VEGANAS (80 a 120 ms).
 *  2) En el mostrador caben como máximo 4 normales y 2 veganas. Si no hay sitio
 *     para su tipo, el cocinero espera.
 *  3) Llegan 24 clientes, uno cada 20 a 50 ms. Los que tienen número múltiplo
 *     de 4 piden vegana; el resto, normal.
 *  4) Los clientes con número múltiplo de 6 son VIP: si hay un VIP esperando un
 *     tipo de hamburguesa, ningún cliente normal puede llevarse una de ese tipo.
 *     (Un VIP que espera vegana NO frena a quien pide normal.)
 *  5) Cada 200 ms el encargado muestra cuántos clientes se han atendido y qué
 *     hay en el mostrador.
 *  6) Cuando todos los clientes tienen su hamburguesa, los cocineros paran.
 *
 * Queremos saber al final:
 *  - Clientes atendidos (24) y recaudación (normal 7 euros, vegana 8). Debe dar 174.
 *  - Hamburguesas cocinadas, vendidas y las que sobran en el mostrador,
 *    comprobando que cocinadas = vendidas + sobrantes.
 *
 * Decide si usas semáforos o un monitor y justifícalo en un comentario.
 * Es un monitor debido a que hay 2 parámetros que cumplir
 */
public class Main {
    /** Punto de entrada: completa tú el examen. */
	public static void main(String[] args) throws InterruptedException {
	    // 1) crear UN mostrador
		Mostrador mostrador = new Mostrador();

	    // 2) crear un cocinero y arrancarlo
		Cocinero c1 = new Cocinero(mostrador);
		c1.start();

	    Cliente[] clientes = new Cliente[24];
	    for (int i = 0; i < 24; i++) {
	        // 3) crear el cliente, guardarlo en clientes[i] y arrancarlo
	        clientes[i] = new Cliente(mostrador);
	        clientes[i].start();
	    }

	    for (int i = 0; i < 24; i++) {
	        // 4) esperar a que termine clientes[i]
	    	clientes[i].join();
	    }

	    // 5) parar al cocinero (si no, el programa nunca termina)
	    c1.interrupt();
	    System.out.println("Todos atendidos");
	}
}
