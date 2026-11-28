
package Algoritmos;

import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Alex JGT
 */
public class UtilidadesGrafo {
    
    /**
     * Busca las ciudades y las regresa
     * @param mapa Obtiene el mapa de las ciudades
     * @param nombre Obtiene el nombre de las ciudades
     * @return El nombre de la ciudad en el mapa
     */
    public static Ciudad buscarCiudad(Mapa mapa, Ciudades nombre) {
        for (Ciudad c: mapa.getCiudades()) {
            if (c.getNombre() == nombre) {
                return c;
            }
        }
        return null;
    }

    /**
     * Reconstruye el camino más corto desde la ciudad de origen hasta la de destino
     * retrocediendo a través del mapa de predecesores, e imprime el resultado en consola.
     * @param predecesores Mapa que relaciona cada ciudad con la ciudad anterior desde la que se llegó.
     * @param distancias   Mapa con el costo total acumulado para llegar a cada ciudad desde el origen.
     * @param origen       Ciudad inicial del recorrido.
     * @param destino      Ciudad final a la que se desea llegar.
     * @param algoritmo    Nombre del algoritmo ejecutado (para mostrarlo en el encabezado de consola).
     * @return Lista ordenada de ciudades desde el origen hasta el destino; devuelve una lista vacía si no hay ruta.
     */
    public static List<Ciudad> reconstruirYMostrarRuta(Map<Ciudad, Ciudad> predecesores, Map<Ciudad, Integer> distancias, Ciudad origen, Ciudad destino, String algoritmo) {
        System.out.println("\n --- Resultado final (" + algoritmo + ") ---") ;
        if (distancias.get(destino) == null || distancias.get(destino) == Integer.MAX_VALUE) {
            System.out.println("No hay rutas posibles entre " + origen.getNombre() + " y " + destino.getNombre() + ".");
            return Collections.emptyList();
        }
        LinkedList<Ciudad> ruta = new LinkedList();
        Ciudad actual = destino;
        while(actual != null) {
            ruta.addFirst(actual);
            actual = predecesores.get(actual);
        }
        
        System.out.println("Ruta final: ");
        for (int i = 0; i < ruta.size(); i++) {
            System.out.println(ruta.get(i).getNombre() + (i < ruta.size() - 1 ? "->": "\n"));            
        }
        System.out.println("Costo total: " + distancias.get(destino));
        return ruta;
    }
    
}
