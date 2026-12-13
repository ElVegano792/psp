# Enunciados para practicar sin ver la solución

## Ej01 · Panaderia
En una panadería trabajan 2 panaderos. Cada uno hornea 20 panes (20 a 60 ms por pan) y los deja en una bandeja en la que caben 6. Hay 4 clientes que cogen panes de uno en uno y tardan de 40 a 100 ms en volver. Si la bandeja está llena el panadero espera; si está vacía esperan los clientes. Cuando no queden panes ni panaderos trabajando, los clientes se van. Indica cuántos panes se ha llevado cada cliente.

## Ej02 · GasolineraUrgencias
Una gasolinera tiene 3 surtidores. Llegan 12 coches y 3 ambulancias. Cada vehículo ocupa un surtidor libre entre 100 y 200 ms. Si no hay surtidor, espera. Las ambulancias tienen prioridad: mientras haya una esperando, ningún coche puede ocupar un surtidor. Indica cuántos vehículos ha atendido cada surtidor.

## Ej03 · ParkingCochesCamiones
Un aparcamiento tiene 6 plazas. Un coche ocupa 1 plaza y un camión ocupa 2. Hay 10 coches y 4 camiones y cada vehículo aparca 3 veces (aparcado de 30 a 80 ms). Para que los camiones no sufran inanición, mientras haya un camión esperando no entran más coches. Muestra el máximo de plazas ocupadas a la vez y los aparcamientos realizados.

## Ej04 · PuenteUnSentido
Un puente estrecho solo permite circular en un sentido a la vez y soporta 3 coches como máximo. Hay 8 coches en el lado norte y 8 en el sur; cada uno cruza 3 veces en su sentido (cruzar tarda de 30 a 70 ms). Para evitar la inanición, tras 4 entradas seguidas en un sentido, si hay coches esperando en el contrario no entran más del mismo. Muestra los cruces por sentido.

## Ej05 · Barberia
Una barbería tiene 2 barberos y 4 sillas de espera. Llegan 25 clientes (uno cada 10 a 40 ms). Si no hay silla libre el cliente se marcha; si la hay, espera a que un barbero le corte el pelo (50 a 120 ms) y no se va hasta que terminan. Cuando ya no vayan a llegar clientes y no quede nadie, los barberos cierran. Indica clientes atendidos por barbero y clientes perdidos.

## Ej06 · MontanaRusa
Una montaña rusa tiene un vagón de 4 plazas. 18 visitantes quieren montar una vez. El vagón solo arranca cuando está lleno, salvo en el último viaje, en el que sale con los que queden. El viaje dura 100 ms y los visitantes no bajan hasta que termina. Indica el número de viajes y cuántos iban en cada uno.

## Ej07 · BibliotecaLectoresEscritores
En una biblioteca hay un catálogo que consultan 6 lectores (5 veces cada uno) y actualizan 2 bibliotecarios (4 veces cada uno). Varios lectores pueden leer a la vez, pero un bibliotecario necesita acceso exclusivo. Los bibliotecarios tienen prioridad: si hay uno esperando, no entran nuevos lectores. Muestra la versión final del catálogo y el máximo de lectores simultáneos.

## Ej08 · FabricaBicicletas
Una fábrica monta 10 bicicletas. Dos operarios fabrican ruedas (10 cada uno) y otro fabrica 10 cuadros. En el almacén caben 6 ruedas y 3 cuadros. Dos montadores necesitan 2 ruedas y 1 cuadro a la vez para montar cada bicicleta (50 a 100 ms). Indica cuántas bicicletas monta cada uno.

## Ej09 · Urgencias
En urgencias hay 3 médicos. Una recepción registra 20 pacientes (uno cada 5 a 30 ms) con gravedad ROJA, AMARILLA o VERDE. Cada médico atiende siempre al paciente más grave que esté esperando y, a igual gravedad, al que llegó antes (50 a 120 ms). Cuando la recepción cierra y no quedan pacientes, los médicos terminan. Indica cuántos pacientes de cada color atiende cada médico.

## Ej10 · CuentaBancaria
Una cuenta empieza con 100 euros y admite como máximo 1000. 3 personas ingresan (10 veces, de 50 a 200 euros) y 3 retiran (8 veces, de 50 a 200). Quien retira espera si no hay saldo suficiente y quien ingresa espera si se superaría el máximo. Si ya no puede llegar más dinero (o no habrá más retiradas) se abandona la operación. Comprueba que las cuentas cuadran.

## Ej11 · RelevosPorTurnos
4 corredores de un equipo dan 5 vueltas de relevos. El testigo debe pasar siempre en orden 1, 2, 3, 4, 1... Cada tramo dura de 20 a 60 ms. Los 4 hilos se lanzan a la vez y no se puede usar join(). Muestra los tramos corridos por cada uno.

## Ej12 · Furgonetas
2 clasificadores dejan 30 paquetes cada uno (peso de 5 a 40 kg) en una cinta donde caben 10. 2 furgonetas con carga máxima de 100 kg cargan paquetes en orden de llegada; cuando el siguiente no cabe, salen a repartir (150 ms) y vuelven. Cuando no queden paquetes ni clasificadores, hacen el último reparto y terminan. Indica viajes y kilos por furgoneta.

## Ej13 · RestauranteConSemaforos
Es el reparto de comida de la práctica IV-B resuelto SOLO con semáforos. 2 cocineros (uno hace 15 hamburguesas, 0 a 300 ms; otro 15 pizzas, 0 a 200 ms) dejan la comida en un armario de 5 huecos; no cocinan hasta tener hueco. 4 repartidores reparten (300 a 600 ms), primero hamburguesas. Cuando no quede comida ni cocineros, terminan. Indica lo repartido por cada uno.

## Ej14 · ParkingConPaciencia
Un parking tiene 5 plazas. Llegan 20 coches. Cada uno espera como máximo 300 ms a que haya plaza; si no la consigue, se marcha. Si entra, permanece de 200 a 500 ms. Las plazas se asignan por orden de llegada. Indica cuántos aparcan y cuántos se van.

## Ej15 · Filosofos
5 filósofos se sientan en una mesa redonda con 5 tenedores. Cada uno alterna pensar y comer; para comer necesita el tenedor de su izquierda y el de su derecha. Cada uno come 10 veces. Evita el interbloqueo. Indica las comidas de cada uno.

## Ej16 · Fumadores
Para fumar hacen falta tabaco, papel y cerillas. Hay 3 fumadores y cada uno tiene infinito de un ingrediente distinto. Un estanquero pone en la mesa los otros dos ingredientes y solo el fumador que tiene el que falta puede cogerlos y fumar. El estanquero no vuelve a poner nada hasta que la mesa está libre. Se hacen 30 rondas.

## Ej17 · CarreraConSalida
Corren 8 atletas. Ninguno puede salir hasta que todos estén preparados y el juez dé la salida. A mitad de carrera hay un punto de reagrupamiento: nadie continúa hasta que han llegado los 8. Muestra la clasificación final.

## Ej18 · TicTacToc
3 hilos deben escribir TIC, TAC y TOC siempre en ese orden, 10 veces cada uno, y numerar cada línea con un contador compartido del 1 al 30.

## Ej19 · BanoUnisex
Un baño admite 3 personas, pero nunca hombres y mujeres a la vez. Llegan 10 hombres y 10 mujeres, cada uno una vez (40 a 90 ms dentro). Nadie debe sufrir inanición. Comprueba que nunca se mezclan.

## Ej20 · PuertoContenedores
En un puerto hay 2 muelles y llegan 6 barcos con 5 contenedores cada uno. Cada barco atraca en un muelle y descarga de uno en uno en una explanada donde caben 4 contenedores. 3 camiones los recogen y transportan (60 a 120 ms). Los camiones terminan cuando no quede nada. Indica los contenedores de cada camión.

## Ej21 · LavaderoEnCadena
Un lavadero tiene 2 boxes de lavado, una zona de espera para 3 coches y 2 secadores. 15 coches se lavan (50 a 100 ms) y después se secan (80 a 150 ms). Un coche no puede dejar el box hasta que haya sitio en la zona de espera. Indica el tiempo total.

## Ej22 · LaboratorioDosRecursos
Un laboratorio tiene 3 ordenadores y 2 impresoras. Hay 15 estudiantes: unos solo necesitan ordenador, otros solo impresora y otros ambos a la vez. Cada uno hace 3 usos (30 a 80 ms). Evita el interbloqueo e indica los usos totales.

## Ej23 · Tiovivo
Un tiovivo tiene 4 asientos. 20 niños quieren montar 2 veces cada uno. El feriante abre la puerta, espera a que suban 4, lo pone en marcha (80 ms), avisa de que bajen y no abre de nuevo hasta que está vacío.

## Ej24 · SurtidoresYCajero
Una estación tiene 3 surtidores y un único cajero. 12 clientes repostan (50 a 150 ms) y después pagan: se ponen en la cola del cajero y no liberan el surtidor hasta que este les cobra (30 ms). El cajero termina tras atender a todos. Indica la recaudación.

## Ej25 · HamburgueseriaPedidos
15 clientes hacen un pedido cada uno en una hamburguesería y esperan hasta que está listo. Solo caben 5 pedidos pendientes en la comanda. 2 cocineros preparan los pedidos (50 a 100 ms) en orden de llegada y terminan cuando no queda ninguno por llegar. Indica cuántos pedidos hace cada cocinero.

## Ej26 · CisternaConReloj
Una cisterna admite 1000 litros. 2 bombas añaden 100 litros cada 40 ms y 3 camiones retiran 250 litros cada vez (tardan 150 ms en repartirlos). La simulación dura 3 segundos: un reloj avisa del final y todos deben parar, también los que estén esperando. Comprueba que las cuentas cuadran.

## Ej27 · Ferry
Un ferry tiene 10 unidades de espacio. Un coche ocupa 1 y un camión 3. Hay 12 coches y 4 camiones esperando cruzar. El ferry zarpa cuando está lleno, cuando llega un vehículo que ya no cabe o cuando no queda nadie por embarcar. Cruzar y volver tarda 100 ms y los vehículos no terminan hasta llegar. Indica la carga de cada viaje.

## Ej28 · Comedero
En un nido hay 5 pajaritos que comen de un comedero con 6 gusanos. Cada pajarito come 6 veces. Cuando el comedero se vacía, avisan a la madre, que sale a por comida (100 ms) y lo vuelve a llenar. La madre solo actúa si está vacío y termina cuando los pajaritos han acabado.

## Ej29 · PescaderiaConNumero
En una pescadería, 20 clientes cogen un número al llegar. 2 dependientes llaman a los clientes estrictamente por orden de número y cada atención dura de 30 a 80 ms. El cliente espera hasta que ha sido atendido. Los dependientes terminan tras el cliente 20.

## Ej30 · PapaNoel
Papá Noel duerme hasta que han vuelto sus 9 renos (salen a repartir) o hasta que 3 elfos necesitan ayuda. Los renos tienen prioridad. Los renos hacen 3 viajes y cada uno de los 6 elfos pide ayuda 3 veces. Si quedan menos de 3 elfos activos, basta con los que queden.

## Ej31 · MoleculasDeAgua
Hay 20 hilos hidrógeno y 10 hilos oxígeno. Para formar una molécula de agua deben juntarse exactamente 2 hidrógenos y 1 oxígeno; ninguno continúa hasta que la molécula está formada. Indica las moléculas creadas.

## Ej32 · Peaje
Un peaje tiene 3 cabinas. Pasan 30 vehículos: los coches pagan 5 euros y los camiones 12. Cada vehículo usa una cabina libre de 30 a 80 ms. Indica la recaudación de cada cabina y la total.

## Ej33 · Gimnasio
Un gimnasio tiene 3 bancos y 10 discos. 12 deportistas hacen 4 series cada uno. Para una serie necesitan un banco y 2, 4 o 6 discos (según el deportista), que cogen todos a la vez. Indica las series totales.

## Ej34 · CorreosConCierre
Una oficina de correos tiene 2 ventanillas y abre durante 2 segundos. Llega un cliente cada 30 a 80 ms. Cada atención dura de 80 a 160 ms. Al cerrar no entran más clientes, y los que estaban en la cola se marchan sin ser atendidos. Indica atendidos y no atendidos.

## Ej35 · FabricaTresEtapas
Una fábrica trabaja en 3 etapas: 1 cortador produce 20 piezas, 2 pintores las pintan y 1 empaquetador las empaqueta. Entre etapa y etapa hay una mesa con sitio para 3 piezas. Todos deben terminar solos al acabar el trabajo.

## Ej36 · HelipuertoPrioridad
Un helipuerto tiene una sola pista. Aterrizan 8 helicópteros de transporte y 4 sanitarios (50 a 100 ms en la pista). Cuando la pista queda libre, pasa antes un sanitario que esté esperando. Resuélvelo solo con semáforos. Muestra el orden de aterrizaje.

## Ej37 · MinaDeOro
5 mineros sacan 6 sacos de mineral cada uno (20 a 60 ms) y los dejan en un almacén donde caben 8. Un horno necesita 3 sacos de golpe para fundir un lingote (80 ms). Cuando los mineros acaben y no queden 3 sacos, el horno se apaga. Indica lingotes y sacos sobrantes.

## Ej38 · LavanderiaConTecnico
Una lavandería tiene 3 lavadoras. 18 clientes lavan una vez (40 a 80 ms). Cada 4 lavados una lavadora se estropea y no puede usarse hasta que un técnico la repare (100 ms). El técnico se va cuando todos los clientes han terminado. Indica las reparaciones.

## Ej39 · Subasta
Un subastador saca 5 artículos, uno tras otro. En cada ronda los 4 postores hacen una puja (de 10 a 100 euros). Cuando han pujado todos, el subastador anuncia el ganador y pasa al siguiente. Indica la recaudación.

## Ej40 · FasesDeObra
6 obreros construyen en 4 fases. Cada obrero tarda un tiempo distinto en su parte (20 a 100 ms) y nadie puede empezar una fase hasta que los 6 han terminado la anterior.

## Ej41 · Supermercado
Un supermercado tiene 3 cajas, cada una con su cola y su cajera. 24 clientes llegan y se ponen en la cola más corta. Cada cobro dura de 30 a 70 ms. Las cajeras terminan cuando no queden clientes por llegar ni en su cola. Indica los clientes de cada caja.

## Ej42 · DiscotecaPorGrupos
Una discoteca tiene aforo para 10. Llegan 15 grupos de 1 a 4 personas. Entran estrictamente en orden de llegada: un grupo pequeño no puede colarse aunque quepa. Cada grupo está dentro de 50 a 150 ms. Comprueba que nunca se supera el aforo.

## Ej43 · ServidorDeDescargas
Un servidor dispone de 100 Mb de ancho de banda. Hay 6 usuarios gratuitos (piden 20) y 3 premium (piden 40); cada uno hace 3 descargas de 50 a 120 ms. Mientras un premium espere, los gratuitos no empiezan. Indica las descargas completadas.

## Ej44 · LectoresEscritoresSemaforos
5 lectores consultan un marcador 4 veces y 2 árbitros lo actualizan 3 veces. Varios lectores pueden mirar a la vez; un árbitro necesita estar solo. Resuélvelo con semáforos y sin que los árbitros sufran inanición.

## Ej45 · TunelUnSentidoSemaforos
Un túnel de un solo sentido admite a la vez cualquier número de coches del mismo sentido, pero nunca de sentidos contrarios. Circulan 10 coches por cada lado, 2 veces cada uno. Resuélvelo con semáforos y sin inanición.

## Ej46 · BarberiaSemaforos
Un barbero atiende una barbería con 3 sillas de espera. Llegan 15 clientes; si no hay silla se van. El cliente espera a que terminen de cortarle el pelo. El barbero duerme si no hay nadie y cierra cuando ya no llegarán más. Hazlo con semáforos.

## Ej47 · CadenaMontajeSemaforos
La cadena de montaje de la práctica IV con semáforos: un robot coloca 20 productos de tipo 1, 2 o 3 (0 a 250 ms) en una cinta de 3 posiciones. 3 empaquetadores, uno por tipo, retiran (100 ms) y empaquetan (0 a 500 ms) solo los suyos. No debe quedar nada en la cinta.

## Ej48 · RescateConSemaforos
Los náufragos de la práctica III con semáforos: entre 80 y 100 náufragos, 5 barcas de 5 plazas, una playa donde caben 2 barcas. Embarcar tarda 100 a 150 ms y el viaje 90 a 100 ms. La barca 1 tiene prioridad para entrar en la playa. Indica lo rescatado por cada barca.

## Ej49 · CocineroYSalvajes
Una tribu de 6 salvajes come de una olla con 5 raciones. Cada salvaje come 5 veces. Cuando un salvaje encuentra la olla vacía, despierta al cocinero, que la rellena. Hazlo con semáforos.

## Ej50 · SimulacroExamen
SIMULACRO. Un aeropuerto de carga tiene 2 muelles. Llegan aviones continuamente (uno cada 40 a 90 ms) con 1 a 3 palés; los aviones urgentes (1 de cada 4) tienen prioridad para ocupar muelle. Cada palé tarda 30 ms en descargarse a un almacén donde caben 6. 3 camiones se llevan los palés de uno en uno (80 a 140 ms). Tras 2 segundos dejan de llegar aviones; los que ya han llegado descargan y los camiones vacían el almacén antes de irse. Indica aviones, palés descargados y palés por camión.
