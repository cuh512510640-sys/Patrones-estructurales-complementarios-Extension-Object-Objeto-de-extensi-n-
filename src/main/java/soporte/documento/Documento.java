package soporte.documento;

import soporte.extension.Extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OBJETO BASE (Sujeto).
 *
 * Conserva el CONTRATO PRINCIPAL de cualquier documento (folio, título, campos y
 * resumen) y ADMINISTRA sus extensiones opcionales, que se registran y consultan
 * por TIPO EXPLÍCITO. No tiene métodos exportar(), imprimir() ni firmar(): esas
 * capacidades viven en objetos de extensión separados.
 */
public abstract class Documento {

    private final String folio;
    private final String titulo;
    private final Map<String, String> campos = new LinkedHashMap<>();
    private final Map<Class<? extends Extension>, Extension> extensiones = new LinkedHashMap<>();

    protected Documento(String folio, String titulo) {
        this.folio = folio;
        this.titulo = titulo;
    }

    // ------------------------------------------------------ contrato principal

    public String folio() {
        return folio;
    }

    public String titulo() {
        return titulo;
    }

    public abstract String tipo();

    public Map<String, String> campos() {
        return Collections.unmodifiableMap(campos);
    }

    public String resumen() {
        return tipo() + " " + folio + " - " + titulo + " (" + campos.size() + " campos)";
    }

    protected void agregarCampo(String nombre, String valor) {
        campos.put(nombre, valor);
    }

    // ------------------------------------------------- manejo de extensiones

    /**
     * Registra una extensión bajo su tipo (Exportable.class, Imprimible.class, ...).
     * El tipo explícito evita registrar, por ejemplo, un exportador como Imprimible.
     */
    public final <E extends Extension> void registrarExtension(Class<E> tipo, E extension) {
        if (extension == null) {
            throw new IllegalArgumentException("La extensión no puede ser nula");
        }
        if (extensiones.containsKey(tipo)) {
            throw new IllegalStateException(folio + " ya tiene registrada la capacidad " + tipo.getSimpleName());
        }
        extensiones.put(tipo, extension);
    }

    /** Consulta una extensión por su tipo. Vacío si el documento no la ofrece. */
    public final <E extends Extension> Optional<E> obtenerExtension(Class<E> tipo) {
        return Optional.ofNullable(tipo.cast(extensiones.get(tipo)));
    }

    public boolean tieneExtension(Class<? extends Extension> tipo) {
        return extensiones.containsKey(tipo);
    }

    public List<String> capacidadesDisponibles() {
        List<String> nombres = new ArrayList<>();
        extensiones.values().forEach(extension -> nombres.add(extension.nombreCapacidad()));
        return nombres;
    }
}
