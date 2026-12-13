package apuntes5_recetas;

/** Monitor con prioridad: el normal espera también si hay algún VIP en cola. */
public class PuertaPrioridad {
    private boolean libre = true;
    private int vipsEsperando = 0;

    /** Entra por la puerta. */
    public synchronized void entrar(boolean vip) throws InterruptedException {
        if (vip) {
            vipsEsperando++;   // me anuncio ANTES de esperar
        }
        while (!libre || (!vip && vipsEsperando > 0)) {
            wait();
        }
        if (vip) {
            vipsEsperando--;
        }
        libre = false;
    }

    /** Sale y avisa. */
    public synchronized void salir() {
        libre = true;
        notifyAll(); // con notify() podría despertar a un normal que no puede pasar
    }
}
