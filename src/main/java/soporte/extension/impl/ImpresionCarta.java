package soporte.extension.impl;

import soporte.documento.Documento;
import soporte.extension.Imprimible;

import java.util.ArrayList;
import java.util.List;

/** EXTENSIÓN CONCRETA: arma la vista de impresión en tamaño carta con encabezado institucional. */
public class ImpresionCarta implements Imprimible {

    private static final int ANCHO = 56;
    private final Documento documento;

    public ImpresionCarta(Documento documento) {
        this.documento = documento;
    }

    @Override
    public String nombreCapacidad() {
        return "Imprimible (carta)";
    }

    @Override
    public List<String> vistaImpresion() {
        List<String> lineas = new ArrayList<>();
        String borde = "+" + "-".repeat(ANCHO) + "+";
        lineas.add(borde);
        lineas.add(renglon("CENTRO UNIVERSITARIO HIDALGUENSE - Soporte técnico"));
        lineas.add(renglon(documento.tipo().toUpperCase() + "  " + documento.folio()));
        lineas.add(borde);
        documento.campos().forEach((nombre, valor) -> lineas.add(renglon(nombre + ": " + valor)));
        lineas.add(borde);
        return lineas;
    }

    private static String renglon(String texto) {
        String recortado = texto.length() > ANCHO - 2 ? texto.substring(0, ANCHO - 5) + "..." : texto;
        return "| " + recortado + " ".repeat(ANCHO - 1 - recortado.length()) + "|";
    }
}
