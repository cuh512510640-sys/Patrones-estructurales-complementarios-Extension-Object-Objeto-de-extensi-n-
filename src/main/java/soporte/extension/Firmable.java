package soporte.extension;

/** EXTENSIÓN ABSTRACTA: capacidad de firmar el documento electrónicamente. */
public interface Firmable extends Extension {

    /** Firma el documento y devuelve el sello generado. */
    String firmar(String firmante);

    boolean estaFirmado();
}
