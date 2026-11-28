
package com.mycompany.mapadegrafos;

import Algoritmos.BFS;
import Algoritmos.BellmanFord;
import Algoritmos.OrdenTopologico;
import Componentes.Ciudad;
import Componentes.Ciudades;
import Componentes.Mapa;
import Presentacion.MapaDeGrafo;
import java.util.List;

/**
 *
 * @author Alex JGT
 */
public class MapaDeGrafos {

    public static void main(String[] args) {
        
        MapaDeGrafo mapaGrafos = new MapaDeGrafo();
        mapaGrafos.setVisible(true);
        
        Mapa mapa = new Mapa(10, 1, 3);
        mapa.imprimirMapa();
        
        Ciudades origen = Ciudades.ACONCHI;
        Ciudades destino = Ciudades.BACERAC;
        
        List<Ciudad> rutaBF = BellmanFord.ejecutar(mapa, origen, destino);
        List<Ciudad> rutaBFS = BFS.ejecutar(mapa, origen, destino);
        List<Ciudad> rutaTopologica = OrdenTopologico.ejecutar(mapa, origen, destino);
        
    }
}
