/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Algoritmos;

import Componentes.Carretera;
import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase encargada de aplicar el algoritmo de Dijkstra para
 * encontrar la ruta de menor costo entre dos ciudades.
 *
 * @author Andre
 */
public class Dijkstra {

    /**
     * Ejecuta el algoritmo de Dijkstra sobre un mapa de ciudades
     * con ponderaciones no negativas.
     *
     * @param mapa Mapa que contiene las ciudades y sus carreteras.
     * @param origenEnum Ciudad de origen del recorrido.
     * @param destinoEnum Ciudad de destino del recorrido.
     * @return Lista de ciudades que conforman la ruta de menor costo, o una lista vacía si no se encuentra una ruta.
     */
    public static List<Ciudad> ejecutar(Mapa mapa, Ciudades origenEnum, Ciudades destinoEnum) {
        Ciudad origen = UtilidadesGrafo.buscarCiudad(mapa, origenEnum);
        Ciudad destino = UtilidadesGrafo.buscarCiudad(mapa, destinoEnum);

        if (origen == null || destino == null) {
            return new ArrayList<>();
        }

        Map<Ciudad, Integer> distancias = new HashMap<>();
        Map<Ciudad, Ciudad> predecesores = new HashMap<>();
        List<Ciudad> pendientes = new ArrayList<>();

        for (Ciudad c : mapa.getCiudades()) {
            distancias.put(c, Integer.MAX_VALUE);
            predecesores.put(c, null);
            pendientes.add(c);
        }

        distancias.put(origen, 0);

        while (!pendientes.isEmpty()) {
            Ciudad u = pendientes.get(0);

            for (Ciudad c : pendientes) {
                if (distancias.get(c) < distancias.get(u)) {
                    u = c;
                }
            }

            if (distancias.get(u) == Integer.MAX_VALUE) {
                break;
            }

            pendientes.remove(u);

            if (u.equals(destino)) {
                break;
            }

            // Relajación de las aristas
            for (Carretera carretera : u.getCarreteras()) {
                Ciudad v = carretera.getDestino();
                int peso = carretera.getCosto();

                if (pendientes.contains(v)) {
                    int nuevaDistancia = distancias.get(u) + peso;

                    if (nuevaDistancia < distancias.get(v)) {
                        distancias.put(v, nuevaDistancia);
                        predecesores.put(v, u);
                    }
                }
            }
        }

        return UtilidadesGrafo.reconstruirYMostrarRuta(predecesores, distancias, origen, destino, "Dijkstra");
    }
}