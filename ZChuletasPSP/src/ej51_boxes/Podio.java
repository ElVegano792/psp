package ej51_boxes;

import java.util.ArrayList;
import java.util.List;

/** Anota el orden de llegada; synchronized porque dos coches pueden llegar a la vez. */
public class Podio {

    private final List<String> orden = new ArrayList<>();

    /** Añade un coche a la clasificación. */
    public synchronized void cruzarMeta(String nombre) {
        orden.add(nombre);
    }

    /** Devuelve la clasificación. */
    public synchronized List<String> getOrden() {
        return orden;
    }
}
