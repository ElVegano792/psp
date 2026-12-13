package ej77_escaperoom;

/** Monitor que agrupa de 5 en 5. */
public class Sala {
    private int esperando = 0;
    private int grupo = 0;
    private int abierto = 0;
    private int dentro = 0;
    private int partidas = 0;

    /** El jugador se apunta a un grupo y espera a poder entrar. */
    public synchronized void entrar() throws InterruptedException {
        int miGrupo = grupo;
        if (++esperando == 5) {
            esperando = 0;
            grupo++;
            notifyAll();
        }
        while (!(miGrupo < grupo && (abierto == miGrupo + 1 || (dentro == 0 && abierto == miGrupo)))) {
            wait();
        }
        if (abierto == miGrupo) {
            abierto = miGrupo + 1;
            dentro = 5;
            partidas++;
            System.out.println("Entra el grupo " + partidas);
            notifyAll();
        }
    }

    /** El jugador sale. */
    public synchronized void salir() {
        if (--dentro == 0) {
            notifyAll();
        }
    }

    /** Partidas jugadas. */
    public synchronized int getPartidas() {
        return partidas;
    }
}
