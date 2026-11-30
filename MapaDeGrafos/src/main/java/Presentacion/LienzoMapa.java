/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Presentacion;
import Componentes.*;
import Algoritmos.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/**
 *
 * @author abigomez
 */
public class LienzoMapa  extends JPanel{
 
    private Mapa mapa;
    private final Map<Ciudad,Point> posiciones = new HashMap<>();
    private List<Ciudad> ruta = Collections.emptyList();
    private Ciudad origen;
    private Ciudad destino;
    private String resumen = "Grafo generado. Elija origen, destino y su algoritmo de preferencia.";
    
    public LienzoMapa(Mapa mapa) {
        this.mapa = mapa;
        setBackground(Color.WHITE);
        calcularPosiciones();
    }
    
    public void setMapa(Mapa mapa){
        this.mapa = mapa;
        this.ruta = Collections.emptyList();
        this.origen = null;
        this.destino = null;
        this.resumen = "Nuevo grafo aleatorio generado (" + mapa.getCiudades().size() + " ciudades).";
        calcularPosiciones();
        repaint();
    }
    
    public void setRutaResultado(Ciudad origen, Ciudad destino, List <Ciudad> ruta, String resumen){
        this.origen = origen;
        this.destino = destino;
        this.ruta = (ruta != null ) ? ruta : Collections.emptyList();
        this.resumen = resumen;
        repaint();
    }
    
    public void calcularPosiciones() {
        posiciones.clear();
        if (mapa == null || mapa.getCiudades() == null || mapa.getCiudades().isEmpty()) {
            return;
        }

        List<Ciudad> ciudades = mapa.getCiudades();
        int n = ciudades.size();
        int w = (getWidth() > 50) ? getWidth() : 580;
        int h = (getHeight() > 50) ? getHeight() : 580;

        int cx = w / 2;
        int cy = (h / 2) + 12;
        int rx = Math.max(120, (w / 2) - 105);
        int ry = Math.max(120, (h / 2) - 85);

        for (int i = 0; i < n; i++) {
            double angulo = (2 * Math.PI * i) / n;
            int px = cx + (int) (rx * Math.cos(angulo));
            int py = cy + (int) (ry * Math.sin(angulo));
            posiciones.put(ciudades.get(i), new Point(px, py));
        }
    }

    private boolean esAristaDeRuta(Carretera c) {
        if (ruta == null || ruta.size() < 2) {
            return false;
        }
        for (int i = 0; i < ruta.size() - 1; i++) {
            if (c.getOrigen().equals(ruta.get(i)) && c.getDestino().equals(ruta.get(i + 1))) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (mapa == null || mapa.getCiudades() == null) {
            return;
        }

        if (posiciones.size() != mapa.getCiudades().size()) {
            calcularPosiciones();
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(20, 20, 40));
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        g2.drawString(resumen, 10, 16);

        // Aristas normales y aristas del recorrido
        if (mapa.getCarreteras() != null) {
            for (Carretera c : mapa.getCarreteras()) {
                if (!esAristaDeRuta(c)) {
                    dibujarArista(g2, c, new Color(160, 170, 185, 140), 1.2f, false);
                }
            }
            // pesos de las aristas normales
            for (Carretera c : mapa.getCarreteras()) {
                if (!esAristaDeRuta(c)) {
                    dibujarPeso(g2, c);
                }
            }
            for (Carretera c : mapa.getCarreteras()) {
                if (esAristaDeRuta(c)) {
                    dibujarArista(g2, c, new Color(210, 30, 30), 3.0f, true);
                }
            }
        }
        // Ciudades (puntos) y sus nombres
        int r = 6;
        for (Ciudad c : mapa.getCiudades()) {
            Point p = posiciones.get(c);
            if (p == null) {
                continue;
            }

            Color fill = new Color(25, 70, 180);
            boolean enRuta = ruta.contains(c);
            if (c.equals(origen)) {
                fill = new Color(20, 150, 60);
            } else if (c.equals(destino)) {
                fill = new Color(220, 90, 10);
            } else if (enRuta) {
                fill = new Color(210, 30, 30);
            }

            g2.setColor(fill);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setFont(new Font("Arial", enRuta ? Font.BOLD : Font.PLAIN, 10));
            g2.setColor(enRuta ? new Color(150, 15, 15) : Color.BLACK);
            g2.drawString(c.getNombre().name(), p.x + 8, p.y + 4);
        }

        g2.dispose();
    }
    private void dibujarArista(Graphics2D g2, Carretera c, Color color, float grosor, boolean mostrarCosto) {
        Point p1 = posiciones.get(c.getOrigen());
        Point p2 = posiciones.get(c.getDestino());
        if (p1 == null || p2 == null) {
            return;
        }

        double ang = Math.atan2(p2.y - p1.y, p2.x - p1.x);
        int ax = (int) (p2.x - 7 * Math.cos(ang));
        int ay = (int) (p2.y - 7 * Math.sin(ang));

        g2.setColor(color);
        g2.setStroke(new BasicStroke(grosor));
        g2.drawLine(p1.x, p1.y, ax, ay);

        AffineTransform prev = g2.getTransform();
        g2.translate(ax, ay);
        g2.rotate(ang);
        Polygon flecha = new Polygon();
        flecha.addPoint(0, 0);
        flecha.addPoint(-7, -3);
        flecha.addPoint(-7, 3);
        g2.fill(flecha);
        g2.setTransform(prev);

        if (mostrarCosto) {
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            // fondo blanco
            String texto = String.valueOf(c.getCosto());
            FontMetrics fm = g2.getFontMetrics();
            int x = (p1.x + ax) / 2 + 3;
            int y = (p1.y + ay) / 2 - 3;
            g2.setColor(Color.WHITE);
            g2.fillRect(x - 2, y - fm.getAscent(), fm.stringWidth(texto) + 4, fm.getAscent() + 2);
            g2.setColor(new Color(150, 15, 15));
            g2.drawString(texto, x, y);
        }
    }

    /**
     * Dibuja el peso (costo) de una arista normal a la mitad de su linea,
     * en gris y con un fondo blanco para que se lea aunque se crucen lineas.
     * @param g2 graficos del lienzo
     * @param c carretera a la que se le dibuja el peso
     */
    private void dibujarPeso(Graphics2D g2, Carretera c) {
        Point p1 = posiciones.get(c.getOrigen());
        Point p2 = posiciones.get(c.getDestino());
        if (p1 == null || p2 == null) {
            return;
        }
        String texto = String.valueOf(c.getCosto());
        g2.setFont(new Font("Arial", Font.PLAIN, 9));
        FontMetrics fm = g2.getFontMetrics();
        int x = (p1.x + p2.x) / 2 - fm.stringWidth(texto) / 2;
        int y = (p1.y + p2.y) / 2 + fm.getAscent() / 2;

        g2.setColor(new Color(255, 255, 255, 200));
        g2.fillRect(x - 1, y - fm.getAscent(), fm.stringWidth(texto) + 2, fm.getAscent() + 1);
        g2.setColor(new Color(90, 100, 115));
        g2.drawString(texto, x, y);
    }
    

}
