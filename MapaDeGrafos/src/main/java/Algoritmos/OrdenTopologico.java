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
public class OrdenTopologico {

    public static List<Ciudad> ejecutar(Mapa mapa, Ciudades origenEnum, Ciudades destinoEnum) {
        Ciudad origen = UtilidadesGrafo.buscarCiudad(mapa, origenEnum);
        Ciudad destino = UtilidadesGrafo.buscarCiudad(mapa, destinoEnum);

        System.out.println("  ORDEN TOPOLÓGICO Y DAG-SHORTEST PATH");

        if (origen == null || destino == null) {
            System.out.println("Error: Ciudad de origen o destino no encontrada en el mapa.");
            return Collections.emptyList();
        }

        Map<Ciudad, Integer> gradoEntrada = new HashMap<>();
        for (Ciudad c : mapa.getCiudades()) {
            gradoEntrada.put(c, 0);
        }

        // Contar cuántas carreteras entran a cada ciudad
        for (Carretera arista : mapa.getCarreteras()) {
            Ciudad dest = arista.getDestino();
            gradoEntrada.put(dest, gradoEntrada.get(dest) + 1);
        }

        System.out.println("Grados de entrada iniciales:");
        for (Map.Entry<Ciudad, Integer> entry : gradoEntrada.entrySet()) {
            System.out.println("  - " + entry.getKey().getNombre() + ": " + entry.getValue());
        }

        Queue<Ciudad> cola = new LinkedList<>();
        for (Map.Entry<Ciudad, Integer> entry : gradoEntrada.entrySet()) {
            if (entry.getValue() == 0) {
                cola.add(entry.getKey());
            }
        }

        List<Ciudad> orden = new ArrayList<>();
        while (!cola.isEmpty()) {
            Ciudad u = cola.poll();
            orden.add(u);

            for (Carretera arista : u.getCarreteras()) {
                Ciudad v = arista.getDestino();
                gradoEntrada.put(v, gradoEntrada.get(v) - 1);
                if (gradoEntrada.get(v) == 0) {
                    cola.add(v);
                }
            }
        }

        if (orden.size() != mapa.getCiudades().size()) {
            System.out.println("\n[AVISO] El grafo generado tiene ciclos, por lo que NO existe un Orden Topológico completo.");
            System.out.print("Nodos ordenados antes de detectar el ciclo: ");
            orden.forEach(c -> System.out.print(c.getNombre() + " -> "));
            System.out.println("FIN");
            return Collections.emptyList();
        }

        System.out.print("\nOrden Topológico válido: ");
        for (int i = 0; i < orden.size(); i++) {
            System.out.print(orden.get(i).getNombre() + (i < orden.size() - 1 ? " -> " : "\n"));
        }

        // Calcular ruta más corta usando el orden topológico (DAG Shortest Path)
        Map<Ciudad, Integer> distancias = new HashMap<>();
        Map<Ciudad, Ciudad> predecesores = new HashMap<>();
        for (Ciudad c : mapa.getCiudades()) {
            distancias.put(c, Integer.MAX_VALUE);
        }
        distancias.put(origen, 0);

        for (Ciudad u : orden) {
            if (distancias.get(u) != Integer.MAX_VALUE) {
                for (Carretera arista : u.getCarreteras()) {
                    Ciudad v = arista.getDestino();
                    int peso = arista.getCosto();
                    if (distancias.get(u) + peso < distancias.get(v)) {
                        distancias.put(v, distancias.get(u) + peso);
                        predecesores.put(v, u);
                        System.out.printf("  Relajando [%s -> %s] (peso %d): dist(%s) = %d%n",
                                u.getNombre(), v.getNombre(), peso, v.getNombre(), distancias.get(v));
                    }
                }
            }
        }

        return UtilidadesGrafo.reconstruirYMostrarRuta(predecesores, distancias, origen, destino, "DAG-Shortest Path");
    }
}