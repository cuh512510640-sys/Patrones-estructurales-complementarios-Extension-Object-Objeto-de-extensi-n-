package soporte.extension.impl;

import soporte.documento.Documento;
import soporte.extension.Exportable;

/** EXTENSIÓN CONCRETA: exporta el documento como texto plano "campo: valor". */
public class ExportadorTextoPlano implements Exportable {

    private final Documento documento;

    public ExportadorTextoPlano(Documento documento) {
        this.documento = documento;
    }

    @Override
    public String nombreCapacidad() {
        return "Exportable (TXT)";
    }

    @Override
    public String formato() {
        return "txt";
    }

    @Override
    public String exportar() {
        StringBuilder texto = new StringBuilder(documento.titulo() + " [" + documento.folio() + "]");
        documento.campos().forEach((nombre, valor) -> texto.append("\n").append(nombre).append(": ").append(valor));
        return texto.toString();
    }
}
