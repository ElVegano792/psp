package ej75_transferencias;

/** Hilo que hace transferencias. */
public class Cajero implements Runnable {
    private final Cuenta[] cuentas;

    /** Recibe las cuentas. */
    public Cajero(Cuenta[] cuentas) {
        this.cuentas = cuentas;
    }

    /** Hace 50 transferencias. */
    @Override
    public void run() {
        for (int i = 0; i < 50; i++) {
            int a = (int) (Math.random() * 4);
            int b = (a + 1 + (int) (Math.random() * 3)) % 4; // siempre distinta de a
            transferir(cuentas[a], cuentas[b], 1 + (int) (Math.random() * 100));
        }
    }

    /** Bloquea SIEMPRE primero la cuenta de menor número: así no hay ciclo posible. */
    private void transferir(Cuenta origen, Cuenta destino, int euros) {
        Cuenta primera = origen.id < destino.id ? origen : destino;
        Cuenta segunda = primera == origen ? destino : origen;
        synchronized (primera) {
            synchronized (segunda) {
                if (origen.saldo >= euros) {
                    origen.saldo -= euros;
                    destino.saldo += euros;
                }
            }
        }
    }
}
