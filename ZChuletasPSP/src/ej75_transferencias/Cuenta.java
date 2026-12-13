package ej75_transferencias;

/** Una cuenta: su propio objeto hace de cerrojo. */
public class Cuenta {
    public final int id;
    public int saldo;

    /** Crea la cuenta. */
    public Cuenta(int id, int saldo) {
        this.id = id;
        this.saldo = saldo;
    }
}
