package soporte.documento;

import soporte.extension.Exportable;
import soporte.extension.Imprimible;
import soporte.extension.impl.ExportadorCsv;
import soporte.extension.impl.ImpresionCarta;

/** DOCUMENTO CONCRETO: reporte de una solicitud. Se puede exportar a CSV e imprimir. */
public class ReporteSolicitud extends Documento {

    public ReporteSolicitud(String folio, String laboratorio, String equipo, String problema, String estado) {
        super(folio, "Reporte de falla en " + equipo);
        agregarCampo("laboratorio", laboratorio);
        agregarCampo("equipo", equipo);
        agregarCampo("problema", problema);
        agregarCampo("estado", estado);
        registrarExtension(Exportable.class, new ExportadorCsv(this));
        registrarExtension(Imprimible.class, new ImpresionCarta(this));
    }

    @Override
    public String tipo() {
        return "Reporte de solicitud";
    }
}
