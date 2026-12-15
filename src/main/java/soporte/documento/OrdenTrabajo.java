package soporte.documento;

import soporte.extension.Firmable;
import soporte.extension.Imprimible;
import soporte.extension.impl.FirmaElectronica;
import soporte.extension.impl.ImpresionCarta;

/** DOCUMENTO CONCRETO: orden de trabajo. Se imprime y se firma, pero NO se exporta. */
public class OrdenTrabajo extends Documento {

    public OrdenTrabajo(String folio, String tecnico, String actividad, double costo) {
        super(folio, "Orden de trabajo para " + tecnico);
        agregarCampo("tecnico", tecnico);
        agregarCampo("actividad", actividad);
        agregarCampo("costo", String.format("%.2f", costo));
        registrarExtension(Imprimible.class, new ImpresionCarta(this));
        registrarExtension(Firmable.class, new FirmaElectronica(this));
    }

    @Override
    public String tipo() {
        return "Orden de trabajo";
    }
}
