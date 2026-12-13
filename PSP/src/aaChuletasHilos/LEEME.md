# Chuletas de hilos (50 ejercicios)

Esta carpeta es el paquete `aaChuletasHilos` de tu proyecto. Cada `.java` es independiente:
lleva su enunciado, sus clases y su `main`. Guarda en UTF-8 para ver las tildes.

## Si tienes poco tiempo, haz estos 6 (sin mirar la solución)
01 Panadería · 13 Restaurante con semáforos · 02 Gasolinera · 12 Furgonetas · 05 Barbería · 17 Carrera

## Índice por "lo que pide el enunciado"
| Si el enunciado dice... | Mira |
|---|---|
| "caben N", unos dejan y otros cogen | 01, 13, 20 |
| "tienen prioridad" | 02 (dos niveles), 09 (tres), 07 (escritores) |
| "ocupa 2 plazas", "espera si no hay saldo" (cantidades) | 03, 10, 12 |
| "en un solo sentido", "nunca a la vez" | 04, 19 |
| "si no hay sitio se marcha" | 05, 14 |
| "espera a que le atiendan/cobren" | 05, 24 |
| "no arranca hasta que estén todos" | 06, 17, 23 |
| "necesita varias cosas a la vez" | 08, 15, 16, 22 |
| "siempre en este orden" | 11, 18 |
| "pasa por varias fases" | 21 |

| "la simulación dura N segundos" | 26, 34 |
| "espera su pedido", "por orden de número" | 25, 29 |
| un vehículo o barco que arranca al llenarse | 27 |
| "solo cuando esté vacío" | 28 |
| grupos exactos | 30, 31 |
| etapas encadenadas | 35 |
| prioridad solo con semáforos | 36 |

| rondas o fases en las que se espera a todos | 39, 40 |
| una cola por caja / orden de llegada estricto | 41, 42 |
| las prácticas III y IV resueltas con semáforos | 47, 48 |
| simulacro que lo junta casi todo | 50 |

Monitor: 01-12, 25-30, 37-43 y 50. Semáforos: 13-24, 31-36 y 44-49.
En `ENUNCIADOS.md` tienes solo los enunciados, para practicar sin ver la solución.

## Esqueleto de monitor
    synchronized void hacer() throws InterruptedException {
        while (!puedo) { wait(); }   // siempre while
        // cambiar el estado
        notifyAll();
    }
    // y para terminar: while (vacio && productoresActivos > 0) wait();

## Esqueleto de productor-consumidor con semáforos
    huecos = new Semaphore(N); elementos = new Semaphore(0); mutex = new Semaphore(1);
    Productor:  huecos.acquire();    mutex.acquire(); meter; mutex.release(); elementos.release();
    Consumidor: elementos.acquire(); mutex.acquire(); sacar; mutex.release(); huecos.release();
    Fin: el último productor hace elementos.release(numeroDeConsumidores)

## Orden para resolver el examen
1. Subraya: quiénes son hilos y cuál es el recurso compartido.
2. Escribe la clase del recurso: sus variables y un método por acción.
3. Para cada método: ¿cuándo tiene que esperar? ¿a quién avisa?
4. Escribe los hilos (solo llaman al recurso; el sleep va fuera del monitor o del mutex).
5. Decide cómo termina cada hilo. Es lo que más se olvida.
6. main: crear, lanzar con ExecutorService, shutdown, awaitTermination e informe.

## Errores que cuelgan el programa
- `if` en lugar de `while` antes de `wait()`.
- Esperar con `acquire()` teniendo cogido el mutex.
- Cambiar el estado y olvidar `notifyAll()` o `release()`.
- Consumidores que no saben que ya no llegará nada más.
