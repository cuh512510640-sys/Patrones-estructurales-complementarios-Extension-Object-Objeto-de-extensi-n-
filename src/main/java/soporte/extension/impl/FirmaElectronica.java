package soporte.extension.impl;

import soporte.documento.Documento;
import soporte.extension.Firmable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * EXTENSIÓN CONCRETA: firma electrónica SIMULADA.
 * Calcula un sello SHA-256 con el folio, los campos y el firmante. Es local: no usa
 * certificados ni servicios externos.
 */
public class FirmaElectronica implements Firmable {

    private final Documento documento;
    private String sello;
    private String firmante;

    public FirmaElectronica(Documento documento) {
        this.documento = documento;
    }

    @Override
    public String nombreCapacidad() {
        return "Firmable (sello SHA-256)";
    }

    @Override
    public String firmar(String firmante) {
        if (estaFirmado()) {
            throw new IllegalStateException(documento.folio() + " ya fue firmado por " + this.firmante);
        }
        String datos = documento.folio() + "|" + documento.campos() + "|" + firmante;
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256").digest(datos.getBytes(StandardCharsets.UTF_8));
            this.sello = HexFormat.of().formatHex(resumen).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
        this.firmante = firmante;
        return sello;
    }

    @Override
    public boolean estaFirmado() {
        return sello != null;
    }
}
