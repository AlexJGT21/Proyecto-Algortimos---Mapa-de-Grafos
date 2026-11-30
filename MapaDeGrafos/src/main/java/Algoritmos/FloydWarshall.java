
package Algoritmos;

import Componentes.Carretera;
import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Clase encargada de aplicar el algoritmo de Floyd-Warshall, que calcula
 * la ruta mas corta entre TODOS los pares de ciudades usando dos matrices:
 * distancias (costo minimo de i a j) y recorrido (escala por la que conviene pasar).
 */
public class FloydWarshall {

    private static final int INFINITO = Integer.MAX_VALUE;

    /**
     * Ejecuta Floyd-Warshall sobre el mapa y devuelve la ruta entre origen y destino.
     * @param mapa Mapa que contiene las ciudades y sus carreteras.
     * @param origenEnum Ciudad de origen del recorrido.
     * @param destinoEnum Ciudad de destino del recorrido.
     * @return Lista de ciudades de la ruta de menor costo, o lista vacia si no hay ruta.
     */
    public static List<Ciudad> ejecutar(Mapa mapa, Ciudades origenEnum, Ciudades destinoEnum) {
        Ciudad origen = UtilidadesGrafo.buscarCiudad(mapa, origenEnum);
        Ciudad destino = UtilidadesGrafo.buscarCiudad(mapa, destinoEnum);

        System.out.println("Algoritmo Floyd-Warshall: " + origenEnum + " -> " + destinoEnum);

        if (origen == null || destino == null) {
            System.out.println("Error: Ciudad de origen o destino no encontrada en el mapa.");
            return Collections.emptyList();
        }

        List<Ciudad> ciudades = mapa.getCiudades();
        int n = ciudades.size();

        // Cada ciudad recibe un numero (su posicion en la lista) para usarla en las matrices
        Map<Ciudad, Integer> indice = new HashMap<>();
        for (int i = 0; i < n; i++) {
            indice.put(ciudades.get(i), i);
        }

        // preparar las matrices de trabajo
        int[][] distancias = new int[n][n];
        int[][] recorrido = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                distancias[i][j] = (i == j) ? 0 : INFINITO;
                recorrido[i][j] = j; // por defecto va directo al destino j
            }
        }
        for (Carretera carretera : mapa.getCarreteras()) {
            int i = indice.get(carretera.getOrigen());
            int j = indice.get(carretera.getDestino());
            if (carretera.getCosto() < distancias[i][j]) {
                distancias[i][j] = carretera.getCosto();
            }
        }

        // probar cada ciudad k como punto intermedio 
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    // Solo si existe camino de i a k &&  existe camino de k a j
                    if (distancias[i][k] != INFINITO && distancias[k][j] != INFINITO) {
                        int distanciaConEscala = distancias[i][k] + distancias[k][j];
                        // es como preguntar si es mejor desviarse pasando por k
                        if (distanciaConEscala < distancias[i][j]) {
                            distancias[i][j] = distanciaConEscala;
                            recorrido[i][j] = k; // k es la nueva escala obligatoria
                        }
                    }
                }
            }
        }

        // armar la ruta de origen a destino usando la matriz recorrido
        int o = indice.get(origen);
        int d = indice.get(destino);
        Map<Ciudad, Ciudad> predecesores = new HashMap<>();
        Map<Ciudad, Integer> distanciasFinales = new HashMap<>();
        distanciasFinales.put(destino, distancias[o][d]);

        if (distancias[o][d] != INFINITO) {
            LinkedList<Ciudad> ruta = new LinkedList<>();
            ruta.add(origen);
            agregarTramo(o, d, recorrido, ciudades, ruta);
            // se convierte la ruta en predecesores para reutilizar UtilidadesGrafo
            for (int i = 1; i < ruta.size(); i++) {
                predecesores.put(ruta.get(i), ruta.get(i - 1));
            }
        }

        return UtilidadesGrafo.reconstruirYMostrarRuta(predecesores, distanciasFinales, origen, destino, "Floyd-Warshall");
    }

    /**
     * Agrega a la ruta las ciudades para ir de i a j (sin incluir i).
     * Si Recorrido[i][j] es j, se va directo; si es otra ciudad k,
     * primero se arma el tramo de i a k y despues el de k a j.
     */
    private static void agregarTramo(int i, int j, int[][] recorrido, List<Ciudad> ciudades, LinkedList<Ciudad> ruta) {
        int k = recorrido[i][j];
        if (k == j) {
            ruta.add(ciudades.get(j));
        } else {
            agregarTramo(i, k, recorrido, ciudades, ruta);
            agregarTramo(k, j, recorrido, ciudades, ruta);
        }
    }
}
