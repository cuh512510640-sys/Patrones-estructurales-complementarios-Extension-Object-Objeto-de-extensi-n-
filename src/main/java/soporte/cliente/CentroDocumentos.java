package soporte.cliente;

import soporte.documento.Documento;
import soporte.extension.Exportable;
import soporte.extension.Firmable;
import soporte.extension.Imprimible;

/**
 * CLIENTE: centro de documentos del sistema de soporte.
 *
 * Trabaja con cualquier {@link Documento}. Para usar una capacidad opcional la
 * PIDE por su tipo; si el documento no la ofrece, lo maneja de forma explícita
 * en lugar de fallar.
 */
public class CentroDocumentos {

    public void exportar(Documento documento) {
        documento.obtenerExtension(Exportable.class).ifPresentOrElse(
                exportable -> {
                    System.out.println("    ✔ Exportación a " + exportable.formato().toUpperCase() + ":");
                    exportable.exportar().lines().forEach(linea -> System.out.println("        " + linea));
                },
                () -> System.out.println("    ✖ " + documento.folio() + " no se puede exportar: la capacidad Exportable no está disponible"));
    }

    public void imprimir(Documento documento) {
        documento.obtenerExtension(Imprimible.class).ifPresentOrElse(
                imprimible -> {
                    System.out.println("    ✔ Vista de impresión:");
                    imprimible.vistaImpresion().forEach(linea -> System.out.println("        " + linea));
                },
                () -> System.out.println("    ✖ " + documento.folio() + " no se puede imprimir: la capacidad Imprimible no está disponible"));
    }

    public void firmar(Documento documento, String firmante) {
        documento.obtenerExtension(Firmable.class).ifPresentOrElse(
                firmable -> System.out.println("    ✔ Firmado por " + firmante + ". Sello: " + firmable.firmar(firmante)),
                () -> System.out.println("    ✖ " + documento.folio() + " no admite firma: la capacidad Firmable no está disponible"));
    }
}
