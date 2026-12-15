package soporte.extension;

/** EXTENSIÓN ABSTRACTA: capacidad de exportar el documento a un formato de archivo. */
public interface Exportable extends Extension {

    String formato();

    /** Devuelve el contenido exportado como texto. */
    String exportar();
}
