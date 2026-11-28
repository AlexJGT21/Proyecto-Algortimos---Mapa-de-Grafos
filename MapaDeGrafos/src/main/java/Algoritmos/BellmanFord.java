
package Algoritmos;

import Componentes.Carretera;
import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Alex JGT
 */
public class BellmanFord {

    public static List<Ciudad> ejecutar(Mapa mapa, Ciudades origenEnum, Ciudades destinoEnum) {
        Ciudad origen = UtilidadesGrafo.buscarCiudad(mapa, origenEnum);
        Ciudad destino = UtilidadesGrafo.buscarCiudad(mapa, destinoEnum);

        System.out.println("Algoritmo Bellman-Ford: " + origenEnum + " -> " + destinoEnum);

        if (origen == null || destino == null) {
            System.out.println("Error: Ciudad de origen o destino no encontrada en el mapa.");
            return Collections.emptyList();
        }

        Map<Ciudad, Integer> distancias = new HashMap<>();
        Map<Ciudad, Ciudad> predecesores = new HashMap<>();

        // Paso 1: Inicializar distancias
        for (Ciudad c : mapa.getCiudades()) {
            distancias.put(c, Integer.MAX_VALUE);
            predecesores.put(c, null);
        }
        distancias.put(origen, 0);

        int V = mapa.getCiudades().size();
        List<Carretera> aristas = mapa.getCarreteras();

        // Paso 2: Relajar todas las carreteras |V| - 1 veces
        for (int i = 1; i <= V - 1; i++) {
            System.out.println("\n--- Iteración " + i + " de " + (V - 1) + " ---");
            boolean huboCambio = false;

            for (Carretera arista : aristas) {
                Ciudad u = arista.getOrigen();
                Ciudad v = arista.getDestino();
                int peso = arista.getCosto();

                if (distancias.get(u) != Integer.MAX_VALUE) {
                    int nuevaDist = distancias.get(u) + peso;
                    String distVActual = (distancias.get(v) == Integer.MAX_VALUE) ? "INF" : String.valueOf(distancias.get(v));

                    System.out.printf("  Arista [%s -> %s] (peso: %d): %d + (%d) = %d vs dist(%s) = %s%n",
                            u.getNombre(), v.getNombre(), peso, distancias.get(u), peso, nuevaDist, v.getNombre(), distVActual);

                    if (nuevaDist < distancias.get(v)) {
                        distancias.put(v, nuevaDist);
                        predecesores.put(v, u);
                        huboCambio = true;
                        System.out.println("Nueva distancia" + v.getNombre() + " = " + nuevaDist + " (desde " + u.getNombre() + ")");
                    }
                }
            }

            if (!huboCambio) {
                System.out.println("Sin cambios en esta iteración. Relajación finalizada.");
                break;
            }
        }

        // Paso 3: Comprobar ciclos de peso negativo
        for (Carretera arista : aristas) {
            Ciudad u = arista.getOrigen();
            Ciudad v = arista.getDestino();
            int peso = arista.getCosto();

            if (distancias.get(u) != Integer.MAX_VALUE && distancias.get(u) + peso < distancias.get(v)) {
                System.out.println("\nSe detectó un ciclo de peso negativo en la arista: "
                        + u.getNombre() + " -> " + v.getNombre() + " (peso: " + peso + ")");
                return Collections.emptyList();
            }
        }

        return UtilidadesGrafo.reconstruirYMostrarRuta(predecesores, distancias, origen, destino, "Bellman-Ford");
    }
}
