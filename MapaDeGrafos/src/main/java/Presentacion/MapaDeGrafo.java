
package Presentacion;

import Algoritmos.*;
import Componentes.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 *
 * @author Alex JGT
 */
public class MapaDeGrafo extends javax.swing.JFrame {
    
    private Ciudades ciudades;
    private Ciudades comboUno;
    private boolean actualizado = false;
    private Mapa mapa;
    private LienzoMapa  lienzo;
    private JPanel panelExtra;
    private final Random random = new Random();
    private static final int MIN_CIUDADES = 10;
    private static final int MAX_CIUDADES = 20;
    private static final int CALENTAMIENTO = 5;
    private static final int REPETICIONES = 20;
    private static final String[] NOMBRES_ALGORITMOS = {
        "Dijkstra", "Bellman-Ford", "DAG-Shortest Path", "Floyd-Warshall"
    };
    private JCheckBox[] checkAlgoritmos;
    private JButton btnGenerar;
    private JButton btnCalcular;
    private JLabel lblResultado;
    
    public MapaDeGrafo() {
        initComponents();

        mapa = new Mapa(cantidadAleatoriaCiudades(), 1, 5);

        // LienzoMapa dentro de jPanel2
        lienzo = new LienzoMapa(mapa);
        jPanel2.setLayout(new BorderLayout());
        jPanel2.removeAll();
        jPanel2.add(lienzo, BorderLayout.CENTER);
        jPanel2.revalidate();
        jPanel2.repaint();

        // Agregar controles de generación aleatoria y algoritmos a jPanel1
        agregarControles();
        
        // Asignamos los valores al comboBox inicio y destino
        recargarCombos();

        // Evitamos duplicados al seleccionar ciudades sin apilar listeners
        jComboInicio.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && !actualizado) {
                actualizarDestinos();
            }
        });

        // Generar nuevo grafo aleatorio (mínimo 10 nodos, cantidad aleatoria)
        btnGenerar.addActionListener(e -> {
          int cantidad = cantidadAleatoriaCiudades();
          mapa = new Mapa(cantidad, 1, 5);
          lienzo.setMapa(mapa);
          recargarCombos();
          lblResultado.setText("<html><body style='width:210px'>Grafo generado (" + cantidad + " ciudades).</body></html>");
        });

        // Calcular ruta, mostrar costo y comparar rapidez entre algoritmos
        btnCalcular.addActionListener(e -> ejecutarRuta());

        // Fijar tamaño de los combo boxes para que no crezcan al redimensionar la ventana
        Dimension tamCombo = new Dimension(240, 32);
        jComboInicio.setPreferredSize(tamCombo);
        jComboInicio.setMinimumSize(tamCombo);
        jComboInicio.setMaximumSize(tamCombo);

        jComboDestino.setPreferredSize(tamCombo);
        jComboDestino.setMinimumSize(tamCombo);
        jComboDestino.setMaximumSize(tamCombo);

        // Panel izquierdo con ancho fijo para mantener alineados los controles
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setBackground(new Color(51, 51, 51));
        panelIzquierdo.setLayout(new javax.swing.BoxLayout(panelIzquierdo, javax.swing.BoxLayout.Y_AXIS));
        panelIzquierdo.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelIzquierdo.setPreferredSize(new Dimension(265, 476));
        panelIzquierdo.setMinimumSize(new Dimension(265, 476));
        panelIzquierdo.setMaximumSize(new Dimension(265, Integer.MAX_VALUE));

        jLabel1.setFont(new Font("Arial", Font.BOLD, 16));
        jLabel2.setFont(new Font("Arial", Font.BOLD, 16));

        // Alinear a la izquierda para que BoxLayout respete preferredSize/maximumSize
        jLabel1.setAlignmentX(LEFT_ALIGNMENT);
        jComboInicio.setAlignmentX(LEFT_ALIGNMENT);
        jLabel2.setAlignmentX(LEFT_ALIGNMENT);
        jComboDestino.setAlignmentX(LEFT_ALIGNMENT);
        if (panelExtra != null) {
            panelExtra.setAlignmentX(LEFT_ALIGNMENT);
            // evitar que BoxLayout estire las filas (los botones se veian muy altos)
            panelExtra.setMaximumSize(new Dimension(241, panelExtra.getPreferredSize().height));
        }
        lblResultado.setAlignmentX(LEFT_ALIGNMENT);

        panelIzquierdo.add(jLabel1);
        panelIzquierdo.add(javax.swing.Box.createVerticalStrut(4));
        panelIzquierdo.add(jComboInicio);
        panelIzquierdo.add(javax.swing.Box.createVerticalStrut(12));
        panelIzquierdo.add(jLabel2);
        panelIzquierdo.add(javax.swing.Box.createVerticalStrut(4));
        panelIzquierdo.add(jComboDestino);
        if (panelExtra != null) {
            panelIzquierdo.add(javax.swing.Box.createVerticalStrut(12));
            panelIzquierdo.add(panelExtra);
        }
        // resultados debajo de los controles, fuera de la cuadricula para que no se corten
        panelIzquierdo.add(javax.swing.Box.createVerticalStrut(12));
        panelIzquierdo.add(lblResultado);

        // Reorganizar ventana: panel izquierdo a la izquierda y lienzo del grafo al centro
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout(8, 0));
        getContentPane().add(panelIzquierdo, BorderLayout.WEST);
        getContentPane().add(jPanel2, BorderLayout.CENTER);

        setResizable(true);
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
    }

    
    /**
     * Genera de forma aleatoria la cantidad de ciudades (nodos) del grafo,
     * entre MIN_CIUDADES (10, minimo que pide el proyecto) y MAX_CIUDADES.
     * @return cantidad aleatoria de ciudades
     */
    private int cantidadAleatoriaCiudades() {
        int maximo = Math.min(MAX_CIUDADES, Ciudades.values().length);
        return random.nextInt(MIN_CIUDADES, maximo + 1);
    }

    private void agregarControles() {
        // una casilla por algoritmo para poder elegir 2 o mas
        checkAlgoritmos = new JCheckBox[NOMBRES_ALGORITMOS.length];
        for (int i = 0; i < NOMBRES_ALGORITMOS.length; i++) {
            checkAlgoritmos[i] = new JCheckBox(NOMBRES_ALGORITMOS[i]);
            checkAlgoritmos[i].setOpaque(false);
            checkAlgoritmos[i].setForeground(Color.WHITE);
            checkAlgoritmos[i].setFont(new Font("Arial", Font.PLAIN, 13));
        }
        btnGenerar = new JButton("Generar Grafo Aleatorio");
        btnCalcular = new JButton("Calcular Ruta");
        lblResultado = new JLabel("<html><body style='width:210px'>Selecciona origen, destino y al menos 2 algoritmos.</body></html>");
        lblResultado.setForeground(Color.WHITE);
        lblResultado.setFont(new Font("Arial", Font.PLAIN, 13));

        panelExtra = new JPanel(new GridLayout(0, 1, 4, 4));
        panelExtra.setOpaque(false);
        panelExtra.add(btnGenerar);
        panelExtra.add(crearEtiqueta("Algoritmos (elige 2 o más):"));
        for (JCheckBox check : checkAlgoritmos) {
            panelExtra.add(check);
        }
        panelExtra.add(btnCalcular);

        panelExtra.setBounds(14, 370, 295, 255);
        jPanel1.add(panelExtra);
        jPanel1.revalidate();
        jPanel1.repaint();
    }
       
    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void recargarCombos() {
        actualizado = true;
        jComboInicio.setModel(new DefaultComboBoxModel<>());
        jComboDestino.setModel(new DefaultComboBoxModel<>());

        for (Ciudad c : mapa.getCiudades()) {
            jComboInicio.addItem(c.getNombre());
            jComboDestino.addItem(c.getNombre());
        }

        comboUno = (Ciudades) jComboInicio.getSelectedItem();
        if (comboUno != null) {
            jComboDestino.removeItem(comboUno);
        }
        if (jComboDestino.getItemCount() > 0) {
            jComboDestino.setSelectedIndex(0);
        }
        actualizado = false;
    }
    
    /**
     * Este metodo nos ayuda a evitar seleccionar la misma ciudad
     * Esto funciona cuando se selecciona una ciudad de inicio
     * Eliminando la ciudad destino
     * Motivo: Nos evita recorrer desde inicio a destino desde el mismo origen.
     */
    private void actualizarDestinos() {
            actualizado = true;
            comboUno = (Ciudades) jComboInicio.getSelectedItem();
            ciudades = comboUno;
            Object destinoActual = jComboDestino.getSelectedItem();

            jComboDestino.removeAllItems();
            for (Ciudad c : mapa.getCiudades()) {
                if (!c.getNombre().equals(comboUno)) {
                    jComboDestino.addItem(c.getNombre());
                }
            }

            if (destinoActual != null && !destinoActual.equals(comboUno)) {
                jComboDestino.setSelectedItem(destinoActual);
            }
            actualizado = false;
    }
    

    private void ejecutarRuta() {
        Ciudades oEnum = (Ciudades) jComboInicio.getSelectedItem();
        Ciudades dEnum = (Ciudades) jComboDestino.getSelectedItem();
        if (oEnum == null || dEnum == null) {
            return;
        }

        Ciudad cOrigen = UtilidadesGrafo.buscarCiudad(mapa, oEnum);
        Ciudad cDestino = UtilidadesGrafo.buscarCiudad(mapa, dEnum);

        // algoritmos que el usuario marco
        List<String> elegidos = new ArrayList<>();
        for (JCheckBox check : checkAlgoritmos) {
            if (check.isSelected()) {
                elegidos.add(check.getText());
            }
        }
        if (elegidos.size() < 2) {
            lblResultado.setText("<html><body style='width:210px'>Selecciona al menos 2 algoritmos para comparar.</body></html>");
            return;
        }

        // ejecutar cada algoritmo elegido y medir su tiempo
        StringBuilder tabla = new StringBuilder("<b>Resultados:</b><br>");
        String masRapido = "";
        double mejorMs = Double.MAX_VALUE;
        List<Ciudad> rutaMasRapido = Collections.emptyList();

        // tiempos promedio medidos sin imprimir en consola
        double[] tiempos = medirTiempos(elegidos, oEnum, dEnum);

        for (int i = 0; i < elegidos.size(); i++) {
            String nombreAlg = elegidos.get(i);
            // ejecucion normal (con mensajes en consola) para obtener la ruta
            List<Ciudad> r = correrAlgoritmo(nombreAlg, oEnum, dEnum);
            double ms = tiempos[i];

            tabla.append(nombreAlg).append(": ").append(String.format("%.3f", ms)).append(" ms");
            tabla.append(r.isEmpty() ? " | sin ruta" : " | costo " + calcularCostoTotal(r)).append("<br>");

            if (ms < mejorMs) {
                mejorMs = ms;
                masRapido = nombreAlg;
                rutaMasRapido = r;
            }
        }

        tabla.append("<br><b>Más rápido: ").append(masRapido).append("</b>");
        String resumenLienzo;
        if (rutaMasRapido.isEmpty()) {
            tabla.append("<br>No existe un camino dirigido de ").append(oEnum).append(" a ").append(dEnum).append(".");
            resumenLienzo = "No existe un camino dirigido de " + oEnum + " a " + dEnum + ". Más rápido: " + masRapido;
        } else {
            int costo = calcularCostoTotal(rutaMasRapido);
            tabla.append("<br><b>Ruta:</b> ").append(textoRuta(rutaMasRapido));
            tabla.append("<br>Costo de la ruta: ").append(costo);
            resumenLienzo = "Más rápido: " + masRapido + " (" + String.format("%.3f", mejorMs) + " ms) | Costo: " + costo;
        }
        lblResultado.setText("<html><body style='width:210px'>" + tabla + "</body></html>");
        lienzo.setRutaResultado(cOrigen, cDestino, rutaMasRapido, resumenLienzo);
    }
    
    /**
     * Mide el tiempo promedio de cada algoritmo de forma justa:
     * Priemro apaga la consola porque imprimir es mucho mas lento que el algoritmo.
     * Luego ejecuta cada algoritmo algunas veces sin medir (calentamiento), 
     * porque Java ejecuta mas lento un codigo las primeras veces.
     * Por ultimo, ejecuta cada algoritmo "REPETICIONES" veces y saca el promedio.
     * @return tiempo promedio en milisegundos de cada algoritmo (mismo orden que la lista)
     */
    private double[] medirTiempos(List<String> elegidos, Ciudades oEnum, Ciudades dEnum) {
        double[] tiempos = new double[elegidos.size()];
        PrintStream consola = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            for (String alg : elegidos) {
                for (int c = 0; c < CALENTAMIENTO; c++) {
                    correrAlgoritmo(alg, oEnum, dEnum);
                }
            }
            for (int i = 0; i < elegidos.size(); i++) {
                long t0 = System.nanoTime();
                for (int r = 0; r < REPETICIONES; r++) {
                    correrAlgoritmo(elegidos.get(i), oEnum, dEnum);
                }
                tiempos[i] = (System.nanoTime() - t0) / 1_000_000.0 / REPETICIONES;
            }
        } finally {
            System.setOut(consola); // volver a encender la consola
        }
        return tiempos;
    }

    /**
     * Convierte la ruta en texto
     * @param ruta lista de ciudades de la ruta
     * @return la ruta como texto
     */
    private String textoRuta(List<Ciudad> ruta) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < ruta.size(); i++) {
            texto.append(ruta.get(i).getNombre());
            if (i < ruta.size() - 1) {
                texto.append(" → ");
            }
        }
        return texto.toString();
    }

    private List<Ciudad> correrAlgoritmo(String alg, Ciudades oEnum, Ciudades dEnum) {
        if ("Bellman-Ford".equals(alg)) {
            return BellmanFord.ejecutar(mapa, oEnum, dEnum);
        } else if ("DAG-Shortest Path".equals(alg)) {
            return OrdenTopologico.ejecutar(mapa, oEnum, dEnum);
        } else if ("Floyd-Warshall".equals(alg)) {
            return FloydWarshall.ejecutar(mapa, oEnum, dEnum);
        }
        return Dijkstra.ejecutar(mapa, oEnum, dEnum);
    }
    private int calcularCostoTotal(List<Ciudad> ruta) {
        if (ruta == null || ruta.size() < 2) {
            return 0;
        }
        int suma = 0;
        for (int i = 0; i < ruta.size() - 1; i++) {
            Ciudad u = ruta.get(i);
            Ciudad v = ruta.get(i + 1);
            int mejorArista = Integer.MAX_VALUE;
            for (Carretera c : u.getCarreteras()) {
                if (c.getDestino().equals(v) && c.getCosto() < mejorArista) {
                    mejorArista = c.getCosto();
                }
            }
            if (mejorArista != Integer.MAX_VALUE) {
                suma += mejorArista;
            }
        }
        return suma;
    }

    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jComboInicio = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jComboDestino = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 102), 5, true));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 594, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 594, Short.MAX_VALUE)
        );

        jComboInicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboInicioActionPerformed(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Seleccione ciudad de inicio:");

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Seleccione ciudad destino:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboInicio, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addGap(0, 160, Short.MAX_VALUE))
                    .addComponent(jComboDestino, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(153, 153, 153)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jComboInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(jComboDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(140, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jComboInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboInicioActionPerformed
        //TODO        
    }//GEN-LAST:event_jComboInicioActionPerformed
   
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MapaDeGrafo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MapaDeGrafo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MapaDeGrafo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MapaDeGrafo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MapaDeGrafo().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<Ciudades> jComboDestino;
    private javax.swing.JComboBox<Ciudades> jComboInicio;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    // End of variables declaration//GEN-END:variables
}
