# Flujo agéntico: Extension Object

Este documento describe el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso y la validación humana que hizo el equipo.

## 1. Objetivo

Construir, con apoyo de un agente de IA, un caso de uso en Java del proyecto personal (**Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**) que aplique el patrón **Extension Object**. Los documentos del sistema (reportes, órdenes de trabajo y notas internas) deben ofrecer capacidades opcionales (Exportable, Imprimible y Firmable) como objetos de extensión separados, sin inflar la clase base.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Caso de uso, criterios de aceptación y entregables publicados en Classroom |
| SRS v0.1 del proyecto personal | Reportes de solicitudes, órdenes de trabajo, exportación para estadísticas y autorización del coordinador |
| Infografía de referencia | Material del docente sobre Extension Object |
| Proyectos anteriores de patrones | Decorator (para la comparación del README), Builder (orden de trabajo) y las mismas convenciones de documentación |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Diseño del objeto base y de las extensiones; generación de código, diagramas, infografía y documentación; publicación en GitHub |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones] → 1. Análisis → 2. Diseño → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se identificaron las capacidades que solo algunos documentos necesitan. También se vio que poner `exportar()`, `imprimir()` y `firmar()` en la clase base obligaría a escribir métodos vacíos.
2. **Diseño.** El agente propuso:
   - La clase base `Documento`, con su contrato principal y un mapa de extensiones indexado por tipo.
   - Métodos genéricos `registrarExtension(Class<E>, E)` y `obtenerExtension(Class<E>)`, que devuelve un `Optional`.
   - Tres extensiones abstractas y cuatro implementaciones.
   - Un cliente que maneja la ausencia de una capacidad con `ifPresentOrElse`.
3. **Generación del código.** El agente escribió las clases en las carpetas `documento`, `extension`, `extension/impl` y `cliente`, más `Principal` con seis demostraciones. Entre ellas está una prueba por reflexión de que la clase base no declara las capacidades.
4. **Ejecución y ajustes.** Se compiló con `javac` y se ejecutó `Principal`. Hubo dos ajustes:
   - `registrarExtension` y `obtenerExtension` se declararon `final`, porque se llaman desde los constructores.
   - Se agregó la impresión de la orden de trabajo para mostrar sus dos capacidades.
5. **Diagramas UML en SVG.** El agente generó dos diagramas:
   - `diagrama_clases.svg`, con los roles del patrón.
   - `diagrama_secuencia.svg`, con tres escenarios: extensión disponible, extensión ausente y extensión agregada en tiempo de ejecución.
6. **Infografía y documentación.** El agente elaboró `infografia_patron.png` y redactó el `README.md` (con la comparación con Decorator) y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se hizo commit y se subió al repositorio de GitHub. La URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/soporte/documento/Documento.java` | Objeto base |
| `src/main/java/soporte/documento/ReporteSolicitud.java` | Documento concreto |
| `src/main/java/soporte/documento/OrdenTrabajo.java` | Documento concreto |
| `src/main/java/soporte/documento/NotaInterna.java` | Documento concreto |
| `src/main/java/soporte/extension/Extension.java` | Interfaz común de las extensiones |
| `src/main/java/soporte/extension/Exportable.java`, `Imprimible.java`, `Firmable.java` | Extensiones abstractas |
| `src/main/java/soporte/extension/impl/*.java` | Extensiones concretas |
| `src/main/java/soporte/cliente/CentroDocumentos.java` | Cliente |
| `src/main/java/soporte/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| El objeto base conserva su contrato y registra/consulta extensiones por tipo | Revisión de `Documento`: contrato principal y métodos genéricos con `Class<E>` | ✅ Aprobado |
| Cada extensión encapsula una capacidad y la base no implementa lo que no necesita | Salida [6]: los métodos públicos de `Documento` no incluyen exportar, vistaImpresion ni firmar | ✅ Aprobado |
| El cliente usa una extensión disponible | Salidas [2] y [3]: CSV generado, vista de impresión y sello de firma | ✅ Aprobado |
| El cliente maneja explícitamente una extensión ausente | Salidas [2], [3] y [4]: mensajes "no disponible" sin excepciones | ✅ Aprobado |
| Se pueden agregar extensiones en tiempo de ejecución | Salida [5]: la nota pasa a ser exportable y el duplicado se rechaza | ✅ Aprobado |
| El README explica cómo agregar extensiones y la diferencia con Decorator | Lectura y discusión en equipo de la sección 2 del README | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Los diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones del equipo (no del agente):**
- Usar los documentos del sistema como caso de uso.
- Elegir qué capacidades tiene cada tipo de documento.
- Consultar las extensiones por tipo explícito (`Class<E>`) en lugar de por nombre de texto.
- Simular la firma localmente con SHA-256.
- Aprobar la versión final antes de subirla.
