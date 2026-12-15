package soporte.documento;

/** DOCUMENTO CONCRETO: nota interna del equipo de soporte. Sin capacidades opcionales. */
public class NotaInterna extends Documento {

    public NotaInterna(String folio, String autor, String texto) {
        super(folio, "Nota de " + autor);
        agregarCampo("autor", autor);
        agregarCampo("texto", texto);
    }

    @Override
    public String tipo() {
        return "Nota interna";
    }
}
