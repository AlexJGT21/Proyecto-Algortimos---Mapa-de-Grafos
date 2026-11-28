
package Componentes;

import java.util.AbstractList;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author le0jx
 */
public class Ciudad {
    
    private Ciudades nombre;
    private List<Carretera> carreteras;
    
    /**
     * Constructor que inicia la lista de carreteras.
     */
    public Ciudad() {
        this.carreteras = new ArrayList<>();
    }

    /**
     * Constructor de las ciudades y las carreteras
     * @param nombre Nombre de las ciudades
     */
    public Ciudad(Ciudades nombre) {
        this.nombre = nombre;
        this.carreteras = new ArrayList<>();
    }

    /**
     * constructor con parametros de la ciudad/nodo
     * @param nombre nombre de la ciudad
     * @param carreteras carreteras que nacen de la ciudad
     */
    public Ciudad(Ciudades nombre, List<Carretera> carreteras) {
        this.nombre = nombre;
        this.carreteras = (carreteras != null)? carreteras : new ArrayList<>();
    }

    /**
     * get del nombre de la ciudad
     * @return el nombre de la ciudad
     */
    public Ciudades getNombre() {
        return nombre;
    }

    /**
     * set del nombre de la ciudad
     * @param nombre el nombre de la ciudad
     */
    public void setNombre(Ciudades nombre) {
        this.nombre = nombre;
    }

    /**
     * get de la lista de carreteras que nacen de la ciudad
     * @return la lista de carreteras de la ciudad
     */
    public List<Carretera> getCarreteras() {
        return carreteras;
    }

    /**
     * set de la lista de carreteras que nacen de la ciudad
     * @param carreteras carreteras de la ciudad
     */
    public void setCarreteras(List<Carretera> carreteras) {
        this.carreteras = carreteras;
    }
    
    /**
     * añadir una carretera a la lista de carreteras que nacen de la ciudad
     * @param carretera carretera a añadir
     */
    public void añadirCarretera(Carretera carretera){
        if (this.carreteras == null) {
            this.carreteras =  new ArrayList<>();            
        }
        this.carreteras.add(carretera);
    }

    @Override
    public String toString() {
        return "Ciudad{" + "nombre=" + nombre + ", carreteras=" + carreteras + '}';
    }
    
}
