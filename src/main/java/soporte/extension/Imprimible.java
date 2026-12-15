package soporte.extension;

import java.util.List;

/** EXTENSIÓN ABSTRACTA: capacidad de generar una vista lista para imprimir. */
public interface Imprimible extends Extension {

    List<String> vistaImpresion();
}
