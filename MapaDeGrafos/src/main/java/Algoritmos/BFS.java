
package Algoritmos;

import Componentes.Carretera;
import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import java.util.*;

/**
 *
 * @author Alex JGT
 */
public class BFS {

    public static List<Ciudad> ejecutar(Mapa mapa, Ciudades origenEnum, Ciudades destinoEnum) {
        Ciudad origen = UtilidadesGrafo.buscarCiudad(mapa, origenEnum);
        Ciudad destino = UtilidadesGrafo.buscarCiudad(mapa, destinoEnum);

        System.out.println("  ALGORITMO BFS: " + origenEnum + " -> " + destinoEnum);

        if (origen == null || destino == null) {
            System.out.println("Error: Ciudad de origen o destino no encontrada en el mapa.");
            return Collections.emptyList();
        }

        Queue<Ciudad> cola = new LinkedList<>();
        Set<Ciudad> visitados = new HashSet<>();
        Map<Ciudad, Ciudad> predecesores = new HashMap<>();
        Map<Ciudad, Integer> costoAcumulado = new HashMap<>();
        List<Ciudades> ordenVisita = new ArrayList<>();

        for (Ciudad c : mapa.getCiudades()) {
            costoAcumulado.put(c, Integer.MAX_VALUE);
        }

        cola.add(origen);
        visitados.add(origen);
        costoAcumulado.put(origen, 0);

        int paso = 1;
        while (!cola.isEmpty()) {
            Ciudad actual = cola.poll();
            ordenVisita.add(actual.getNombre());

            System.out.println("\nPaso " + (paso++) + ": Visitando nodo [" + actual.getNombre()
                    + "] | Costo acumulado: " + costoAcumulado.get(actual));

            if (actual.equals(destino)) {
                System.out.println("   -> ¡Destino [" + destino.getNombre() + "] encontrado!");
                break;
            }

            for (Carretera carretera : actual.getCarreteras()) {
                Ciudad vecino = carretera.getDestino();
                int peso = carretera.getCosto();

                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    predecesores.put(vecino, actual);
                    int nuevoCosto = costoAcumulado.get(actual) + peso;
                    costoAcumulado.put(vecino, nuevoCosto);
                    cola.add(vecino);

                    System.out.printf("   -> Descubierto [%s] vía arista (%s -> %s, peso: %d) -> Costo acumulado: %d%n",
                            vecino.getNombre(), actual.getNombre(), vecino.getNombre(), peso, nuevoCosto);
                } else {
                    System.out.printf("   -> Vecino [%s] ya visitado (se omite arista de peso %d)%n",
                            vecino.getNombre(), peso);
                }
            }
        }

        System.out.println("\nOrden de visita BFS: " + ordenVisita);
        return UtilidadesGrafo.reconstruirYMostrarRuta(predecesores, costoAcumulado, origen, destino, "BFS");
    }
}