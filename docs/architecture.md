# Arquitectura del procesador de documentos

## Problema y alcance

Un estudiante quiere conocer la extensión de sus apuntes y detectar términos repetidos en textos largos. Un conteo simple le basta para una nota breve. El sistema conserva el mismo contrato de salida en todos los casos y decide cuánto análisis adicional ejecutar. Se admite una línea de consola o un TXT UTF-8 que quepa en memoria. La solución está pensada para uso local y un operador por sesión.

## Requisitos y criterios de aceptación

| ID | Función | Evidencia reproducible |
|---|---|---|
| RF1 | Validar nombre y contenido | Una cadena de espacios se rechaza y el menú sigue disponible |
| RF2 | Contar puntos de código y palabras | La entrada Sol mar produce 7 caracteres y 2 palabras |
| RF3 | Seleccionar por tamaño y tiempo | Con el JSON original, la opción 6 recorre Fast, Safe y Precise |
| RF4 | Integrar Java y Scala | El tercer caso genera frecuencias desde PreciseProcessor.scala |
| RF5 | Registrar decisiones | Cada éxito guarda el tamaño, la latencia previa, el motivo, el tiempo actual y el resultado |
| RF6 | Consultar, editar y borrar | Una nota persiste al reiniciar y se puede eliminar el registro previa confirmación |
| RNF1 | Reproducibilidad | El Wrapper fija Maven 3.9.9 y ambos lenguajes producen bytecode 65 |
| RNF2 | Extensibilidad | Se puede sustituir una clase en JSON por otra compatible con el mismo ID |
| RNF3 | Tratamiento de errores | Se rechazan clases incompatibles o duplicadas y el éxito se imprime tras el INSERT |

## Modelo de objetos

![Clases principales](diagrams/clases.svg)

La punta triangular continua representa herencia y la discontinua, realización de interfaz. El rombo negro indica composición. El monitor posee tres reglas privadas y recibe un gestor que puede compartir con otro monitor. Main coordina la sesión y el repositorio. El método final de BaseProcessor reúne los conteos comunes y llama al método protegido de la subclase. Scala implementa directamente DocumentProcessor. El método execute devuelve Result de Analisis en todos los casos.

## Dependencias de compilación

![Módulos](diagrams/componentes.svg)

Las flechas van del consumidor a la dependencia. El núcleo importa el contrato y objetos del dominio. Los nombres concretos llegan al gestor desde el JSON. Reflection busca las clases en el classpath, valida su tipo antes de construirlas y comprueba la unicidad de cada ID. La aplicación falla al inicio si falta una estrategia requerida. Agregar un ID con una política nueva requiere modificar las reglas.

## Secuencia de una petición

~~~mermaid
sequenceDiagram
    actor U as Usuario
    participant M as Main
    participant A as AdaptiveMonitor
    participant G as PluginManager
    participant P as DocumentProcessor
    U->>M: Texto o ruta TXT
    M->>A: procesar(documento)
    A->>A: Medir bytes y consultar tiempo anterior
    A->>G: obtener(id, contexto)
    G->>P: supports(contexto)
    P-->>G: compatible
    G-->>A: instancia
    A->>P: execute(documento)
    P-->>A: Result de Analisis
    A->>A: Actualizar tiempo
    A-->>M: Registro
    M->>M: Guardar mediante JDBC
    M-->>U: ID, motivo y resultado
~~~

## Política y métricas

Se mide el texto en bytes UTF-8. El tiempo abarca exclusivamente execute con reloj monotónico y se trunca a milisegundos. La primera lectura previa vale cero. Con el JSON original se aplica primero el límite inclusivo de 102400 bytes (100 KiB). Si no se alcanza, una duración previa estrictamente mayor de 500 ms implica Safe. Los demás casos usan Fast. Así, 500 ms da Fast en una entrada pequeña y 501 ms da Safe. En caso de coincidencia gana el tamaño.

Fast cuenta palabras separadas por espacios en blanco y puntos de código. Safe añade una inspección de controles que no son espacios en blanco. Es una comprobación de calidad textual, sin garantía de acelerar la sesión. Precise agrupa tokens en minúsculas conservando puntuación, resuelve empates por orden léxico y limita a 48 unidades UTF-16 la palabra mostrada. Scala utiliza una colección Java convertida mediante CollectionConverters. La semántica es estadística y no lingüística.

## Persistencia y límites

![JDBC y tabla única](diagrams/persistencia.svg)

Cada fila de historial representa una ejecución independiente. Las notas son editables y las métricas no se reescriben. El monitor conserva su estado en memoria durante la sesión. Al reiniciar se conserva la tabla, pero la latencia empieza en cero. Los nombres, notas y palabras del resumen podrían contener datos personales. La carpeta data está excluida del control de versiones.

El sistema carga el texto completo, no analiza Word, PDF ni imágenes. Los tiempos de DEMO son simulados y los nombres DEMO- los distinguen. El modo normal usa System.nanoTime. No se han efectuado pruebas de rendimiento comparativas.
