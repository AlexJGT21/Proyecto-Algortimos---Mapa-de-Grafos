
package com.mycompany.mapadegrafos;

import Presentacion.MapaDeGrafo;

/**
 *
 * @author Alex JGT
 */
public class MapaDeGrafos {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            MapaDeGrafo mapaGrafos = new MapaDeGrafo();
            mapaGrafos.setVisible(true);
        });
    }
}
