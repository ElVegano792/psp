package ej58_teleferico;

/** Monitor de la cabina. */
public class Cabina {
    private int personas = 0;
    private int kilos = 0;
    private int abajo;
    private boolean abierta = false;
    private boolean salirYa = false;

    /** Recibe cuántos pasajeros van a subir. */
    public Cabina(int pasajeros) {
        abajo = pasajeros;
    }

    /** El pasajero sube cuando cabe en número y en peso. */
    public synchronized void subir(int peso) throws InterruptedException {
        while (!abierta || personas == 4 || kilos + peso > 300) {
            if (abierta && !salirYa && kilos + peso > 300) {
                salirYa = true;
                notifyAll();
            }
            wait();
        }
        personas++;
        kilos += peso;
        abajo--;
        notifyAll();
    }

    /** Abre, espera y cierra. Devuelve false si no queda nadie. */
    public synchronized boolean cargar() throws InterruptedException {
        abierta = true;
        salirYa = false;
        notifyAll();
        while (personas < 4 && !salirYa && abajo > 0) {
            wait();
        }
        abierta = false;
        if (personas == 0) {
            return false;
        }
        System.out.println("Sale con " + personas + " personas y " + kilos + " kg");
        return true;
    }

    /** La cabina vuelve vacía. */
    public synchronized void vaciar() {
        personas = 0;
        kilos = 0;
    }
}
