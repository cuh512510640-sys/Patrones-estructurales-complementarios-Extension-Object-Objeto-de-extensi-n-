package soporte;

import soporte.cliente.CentroDocumentos;
import soporte.documento.Documento;
import soporte.documento.NotaInterna;
import soporte.documento.OrdenTrabajo;
import soporte.documento.ReporteSolicitud;
import soporte.extension.Exportable;
import soporte.extension.Firmable;
import soporte.extension.impl.ExportadorTextoPlano;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

/**
 * Punto de entrada. Cada tipo de documento ofrece capacidades distintas; el cliente
 * las pide por tipo y maneja explícitamente las que no existen.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Soporte Técnico - Patrón Extension Object ===");
        System.out.println("=== Documentos con capacidades opcionales ===\n");
        CentroDocumentos centro = new CentroDocumentos();

        ReporteSolicitud reporte = new ReporteSolicitud("SOL-1001", "LAB-1", "PC-07",
                "No enciende el monitor, cable VGA dañado", "CERRADA");
        OrdenTrabajo orden = new OrdenTrabajo("OT-0042", "Ana Ruiz", "Cambio de fuente de poder", 650);
        NotaInterna nota = new NotaInterna("NI-0005", "Luis Ortega", "Revisar el switch del LAB-2 el viernes");

        System.out.println("[1] El contrato principal es igual para todos; las capacidades no");
        for (Documento documento : List.of(reporte, orden, nota)) {
            List<String> capacidades = documento.capacidadesDisponibles();
            System.out.println("    • " + documento.resumen());
            System.out.println("        capacidades: " + (capacidades.isEmpty() ? "ninguna" : String.join(", ", capacidades)));
        }
        System.out.println();

        System.out.println("[2] Reporte de solicitud: usa las extensiones disponibles y maneja la que falta");
        centro.exportar(reporte);
        centro.imprimir(reporte);
        centro.firmar(reporte, "Mtro. Roberto Lara");
        System.out.println();

        System.out.println("[3] Orden de trabajo: otra combinación de capacidades");
        centro.exportar(orden);
        centro.imprimir(orden);
        centro.firmar(orden, "Mtro. Roberto Lara");
        System.out.println("    ¿La orden quedó firmada? " + orden.obtenerExtension(Firmable.class)
                .map(f -> f.estaFirmado() ? "sí" : "no").orElse("no aplica"));
        System.out.println();

        System.out.println("[4] Nota interna: ninguna capacidad, ningún error");
        centro.exportar(nota);
        centro.imprimir(nota);
        centro.firmar(nota, "Luis Ortega");
        System.out.println();

        System.out.println("[5] Agregar una extensión en tiempo de ejecución (sin tocar la clase NotaInterna)");
        nota.registrarExtension(Exportable.class, new ExportadorTextoPlano(nota));
        System.out.println("    capacidades de " + nota.folio() + ": " + nota.capacidadesDisponibles());
        centro.exportar(nota);
        try {
            nota.registrarExtension(Exportable.class, new ExportadorTextoPlano(nota));
        } catch (IllegalStateException e) {
            System.out.println("    Rechazado: " + e.getMessage());
        }
        System.out.println();

        System.out.println("[6] La clase base no está inflada con métodos que no todos necesitan");
        List<String> metodosBase = Arrays.stream(Documento.class.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .map(Method::getName).sorted().toList();
        System.out.println("    Métodos públicos de Documento: " + metodosBase);
        boolean sinCapacidades = metodosBase.stream().noneMatch(n -> List.of("exportar", "vistaImpresion", "firmar").contains(n));
        System.out.println("    ¿Documento declara exportar/vistaImpresion/firmar? " + (sinCapacidades ? "no" : "sí"));
    }
}
