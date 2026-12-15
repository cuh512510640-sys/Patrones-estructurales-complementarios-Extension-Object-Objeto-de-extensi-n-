# Patrón Extension Object: documentos con capacidades opcionales

Caso de uso del proyecto personal **Sistema de Gestión de Soporte Técnico para Laboratorios de Informática** (Centro Universitario Hidalguense), implementado en Java con el patrón **Extension Object** (Objeto de extensión).

---

## 1. Problema y caso de uso

### Problema
El sistema maneja varios tipos de **documentos**. Todos tienen un folio, un título y campos, pero no todos pueden hacer lo mismo:

| Documento | ¿Exportar? | ¿Imprimir? | ¿Firmar? |
|---|---|---|---|
| Reporte de solicitud | ✔ (CSV, para estadísticas) | ✔ | ✖ |
| Orden de trabajo | ✖ | ✔ | ✔ (la autoriza el coordinador) |
| Nota interna | ✖ | ✖ | ✖ |

Hay dos soluciones ingenuas, y ninguna funciona bien:
- **Poner `exportar()`, `imprimir()` y `firmar()` en la clase base.** La clase se infla, y muchos documentos tendrían métodos vacíos o que lanzan `UnsupportedOperationException`. Cada capacidad nueva (por ejemplo, "Archivable" o "Enviable por correo") obligaría a modificar la clase base y todas sus subclases.
- **Hacer que cada documento implemente las interfaces directamente.** Las capacidades quedan fijas al compilar y no se pueden agregar a un documento en tiempo de ejecución. Además, el código de exportar o imprimir se mezcla con el del documento.

### Caso de uso: *Procesar documentos en el centro de documentos*
- **Actor:** personal de soporte o coordinación, a través del centro de documentos.
- **Flujo principal:**
  1. El usuario elige un documento y una acción: exportar, imprimir o firmar.
  2. El sistema pide al documento la capacidad necesaria.
  3. Si el documento la tiene, la usa y muestra el resultado.
- **Flujo alterno:** el documento no tiene esa capacidad, así que el sistema avisa de forma explícita (*"no se puede exportar: la capacidad Exportable no está disponible"*) en lugar de fallar.
- **Extensión en ejecución:** a una nota interna se le agrega la capacidad de exportar a texto sin modificar su clase.

---

## 2. Patrón aplicado: Extension Object

> Las interfaces opcionales se ofrecen como **objetos de extensión separados**. El objeto base solo las **registra y las entrega cuando se le piden por tipo**, sin implementarlas él mismo.

| Rol del patrón | Clase | Responsabilidad |
|---|---|---|
| **Sujeto / objeto base** | `documento/Documento` (abstracta) | Conserva el **contrato principal**: `folio()`, `titulo()`, `campos()`, `resumen()` y `tipo()`. Además administra las extensiones con `registrarExtension`, `obtenerExtension`, `tieneExtension` y `capacidadesDisponibles`. |
| **Sujetos concretos** | `documento/ReporteSolicitud`, `OrdenTrabajo`, `NotaInterna` | Cada uno registra **sus** extensiones en el constructor. La nota interna no registra ninguna. |
| **Extensión (interfaz común)** | `extension/Extension` | `nombreCapacidad()`. Permite guardar y listar extensiones de cualquier tipo. |
| **Extensiones abstractas** | `extension/Exportable`, `Imprimible`, `Firmable` | Definen cada capacidad: `exportar()`, `vistaImpresion()`, `firmar()`. |
| **Extensiones concretas** | `extension/impl/ExportadorCsv`, `ExportadorTextoPlano`, `ImpresionCarta`, `FirmaElectronica` | Implementan la capacidad usando **solo el contrato principal** del documento. |
| **Cliente** | `cliente/CentroDocumentos` | Pide la extensión por su tipo y maneja explícitamente el caso en que no exista. |

### Cómo cumple los criterios de aceptación
- **El objeto base conserva su contrato y registra o consulta extensiones por tipo explícito.**
  ```java
  public final <E extends Extension> void registrarExtension(Class<E> tipo, E extension)
  public final <E extends Extension> Optional<E> obtenerExtension(Class<E> tipo)
  ```
  El tipo genérico `E` obliga a que la extensión registrada **sea** del tipo con que se registra. Por ejemplo, un `ImpresionCarta` no se puede registrar como `Exportable.class`, porque el compilador lo rechaza.
- **Cada extensión encapsula una capacidad independiente, y la base no implementa lo que no todos necesitan.** La parte [6] del programa lista por reflexión los métodos públicos de `Documento`. Ninguno es `exportar`, `vistaImpresion` ni `firmar`.
- **El cliente obtiene y usa una extensión disponible, y maneja explícitamente la que falta** (salida del programa):
  ```
  [2] ✔ Exportación a CSV:  folio,laboratorio,equipo,problema,estado / SOL-1001,LAB-1,PC-07,...
      ✔ Vista de impresión: (formato carta)
      ✖ SOL-1001 no admite firma: la capacidad Firmable no está disponible
  [3] ✖ OT-0042 no se puede exportar: la capacidad Exportable no está disponible
      ✔ Firmado por Mtro. Roberto Lara. Sello: dfaf76a6be772bc4
  ```
  El cliente usa `ifPresentOrElse`, así que la rama "no disponible" está escrita en el código y no depende de una excepción.

### ¿Cómo se agregan extensiones?

**1. Una capacidad nueva:** se crea su interfaz, que extiende `Extension`, y al menos una implementación.
```java
public interface Archivable extends Extension {
    String archivar(String ubicacion);
}

public class ArchivoDigital implements Archivable {
    /* usa documento.folio(), documento.campos() ... */
}
```
No se modifica `Documento` ni las extensiones existentes.

**2. Asignarla a un tipo de documento:** se registra en su constructor.
```java
registrarExtension(Exportable.class, new ExportadorCsv(this));
```

**3. Asignarla a un documento concreto en tiempo de ejecución:** se registra desde fuera.
```java
nota.registrarExtension(Exportable.class, new ExportadorTextoPlano(nota));   // parte [5]
```
Registrar dos veces la misma capacidad se rechaza (`IllegalStateException`).

**4. Consultarla desde el cliente:**
```java
documento.obtenerExtension(Exportable.class).ifPresentOrElse(
        exportable -> System.out.println(exportable.exportar()),
        () -> System.out.println("no se puede exportar"));
```
`tieneExtension(Firmable.class)` y `capacidadesDisponibles()` sirven para mostrar en la pantalla solo los botones que aplican.

### Diferencia entre Extension Object y Decorator

| | **Extension Object** | **Decorator** |
|---|---|---|
| **Qué hace** | Agrega **interfaces nuevas** (capacidades distintas) a un objeto | **Envuelve** un objeto para ampliar el comportamiento de **la misma interfaz** |
| **Interfaz que ve el cliente** | Cambia: pide `Exportable`, `Imprimible`, etc., que el objeto base no tiene | No cambia: el decorador **es** del mismo tipo que el objeto envuelto |
| **Cómo se usa** | El cliente **pregunta** por la extensión (`obtenerExtension`) y maneja si no existe | El cliente **no sabe** que hay un decorador; llama la operación de siempre |
| **Estructura** | El objeto base **contiene** un mapa de extensiones (estructura "de lado") | Cadena de **envoltorios** (capas, una dentro de otra) |
| **Identidad** | Se conserva: siempre se trabaja con el mismo `Documento` | Cambia: el objeto externo es el decorador, no el original |
| **Ejemplo en este proyecto** | Un reporte que **además** se puede exportar a CSV | En el proyecto Decorator, un `ServicioSoporte` al que se le **suma** respaldo o urgencia en `costo()` y `ejecutar()` |

En resumen, Decorator responde a la pregunta *"¿cómo hago lo mismo, pero con algo extra?"*. Extension Object responde a *"¿este objeto sabe hacer algo más, y cómo se lo pido?"*.

---

## 3. Estructura de carpetas

```
Patrones-estructurales-complementarios-Extension-Object-Objeto-de-extensi-n-/
├── README.md
├── pom.xml
├── .gitignore
├── docs/
│   ├── flujo_agentico.md
│   ├── infografia_patron.png
│   └── uml/
│       ├── diagrama_clases.svg
│       └── diagrama_secuencia.svg
└── src/main/java/soporte/
    ├── Principal.java                        ← demostración ejecutable
    ├── documento/
    │   ├── Documento.java                    ← Objeto base (contrato + manejo de extensiones)
    │   ├── ReporteSolicitud.java             ← Exportable + Imprimible
    │   ├── OrdenTrabajo.java                 ← Imprimible + Firmable
    │   └── NotaInterna.java                  ← sin extensiones
    ├── extension/
    │   ├── Extension.java                    ← interfaz común
    │   ├── Exportable.java                   ← extensión abstracta
    │   ├── Imprimible.java                   ← extensión abstracta
    │   ├── Firmable.java                     ← extensión abstracta
    │   └── impl/
    │       ├── ExportadorCsv.java            ← extensión concreta
    │       ├── ExportadorTextoPlano.java     ← extensión concreta
    │       ├── ImpresionCarta.java           ← extensión concreta
    │       └── FirmaElectronica.java         ← extensión concreta (SHA-256 local)
    └── cliente/
        └── CentroDocumentos.java             ← Cliente
```

---

## 4. Requisitos

- **Java 17** o superior (JDK). Se probó con OpenJDK 21.
- No requiere dependencias externas, base de datos ni conexión a red. La firma es una simulación local con SHA-256 del JDK: no usa certificados.
- Maven es opcional.

---

## 5. Instrucciones para ejecutar

### Opción A: solo con el JDK
```bash
git clone https://github.com/cuh512510640-sys/Patrones-estructurales-complementarios-Extension-Object-Objeto-de-extensi-n-.git
cd Patrones-estructurales-complementarios-Extension-Object-Objeto-de-extensi-n-

# Compilar
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Ejecutar
java -cp out soporte.Principal
```

En Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out soporte.Principal
```

### Opción B: con Maven
```bash
mvn -q compile
java -cp target/classes soporte.Principal
```

### Salida esperada (resumen)
```
[1] Capacidades: reporte (CSV, impresión) · orden (impresión, firma) · nota (ninguna)
[2] Reporte: ✔ exporta CSV · ✔ imprime · ✖ no admite firma
[3] Orden:   ✖ no se puede exportar · ✔ imprime · ✔ firmada (sello dfaf76a6be772bc4)
[4] Nota:    ✖ exportar · ✖ imprimir · ✖ firmar (todo manejado, sin errores)
[5] Se registra ExportadorTextoPlano en la nota → ✔ exporta TXT; registrar otra vez se rechaza
[6] Métodos públicos de Documento: no incluyen exportar, vistaImpresion ni firmar
```

---

## 6. Documentación adicional

- Diagrama de clases: [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg)
- Diagrama de secuencia: [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg)
- Infografía: [`docs/infografia_patron.png`](docs/infografia_patron.png)
- Flujo agéntico: [`docs/flujo_agentico.md`](docs/flujo_agentico.md)
