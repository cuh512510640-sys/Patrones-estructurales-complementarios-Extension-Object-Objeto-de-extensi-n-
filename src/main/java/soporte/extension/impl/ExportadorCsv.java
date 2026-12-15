package soporte.extension.impl;

import soporte.documento.Documento;
import soporte.extension.Exportable;

import java.util.Map;

/** EXTENSIÓN CONCRETA: exporta los campos del documento como CSV (encabezado + una fila). */
public class ExportadorCsv implements Exportable {

    private final Documento documento;

    public ExportadorCsv(Documento documento) {
        this.documento = documento;
    }

    @Override
    public String nombreCapacidad() {
        return "Exportable (CSV)";
    }

    @Override
    public String formato() {
        return "csv";
    }

    @Override
    public String exportar() {
        StringBuilder encabezado = new StringBuilder("folio");
        StringBuilder fila = new StringBuilder(documento.folio());
        for (Map.Entry<String, String> campo : documento.campos().entrySet()) {
            encabezado.append(',').append(campo.getKey());
            fila.append(',').append(escapar(campo.getValue()));
        }
        return encabezado + "\n" + fila;
    }

    private static String escapar(String valor) {
        if (valor.contains(",") || valor.contains("\"")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
