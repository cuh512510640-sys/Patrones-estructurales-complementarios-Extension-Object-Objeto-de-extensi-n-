package soporte.extension;

/**
 * INTERFAZ COMÚN de todas las extensiones.
 * Permite que el documento las guarde y las liste sin conocer su tipo concreto.
 */
public interface Extension {

    /** Nombre legible de la capacidad, por ejemplo "Exportable (CSV)". */
    String nombreCapacidad();
}
