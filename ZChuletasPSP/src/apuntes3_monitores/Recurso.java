package apuntes3_monitores;

/** MONITOR GENÉRICO: N unidades que se cogen y se devuelven. Cópialo y renombra. */
public class Recurso {
    private int libres; // el estado SIEMPRE privado y solo tocado en synchronized

    /** Cantidad inicial. */
    public Recurso(int cantidad) {
        libres = cantidad;
    }

    /** Coge una unidad. */
    public synchronized void coger() throws InterruptedException {
        while (libres == 0) {  // condición para NO poder seguir
            wait();            // suelto el cerrojo y duermo
        }
        libres--;              // aquí seguro que quedaba alguna
    }

    /** Devuelve una unidad. */
    public synchronized void soltar() {
        libres++;
        notifyAll();           // alguien podía estar esperando esta unidad
    }

    /** Consulta. */
    public synchronized int getLibres() {
        return libres;
    }
}
