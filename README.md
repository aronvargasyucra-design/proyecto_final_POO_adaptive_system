# Procesador adaptativo de documentos

Proyecto final de Programación Orientada a Objetos · Tema 2 · UTP

Una aplicación de consola analiza texto o archivos TXT y selecciona una estrategia según la cantidad de bytes UTF-8 y la latencia de la operación anterior. Los dos plugins Java y el plugin Scala funcionan en una sola JVM. El historial H2 se conserva al salir.

## Preparación

Instala un JDK 21 completo y Git. Abre la carpeta que contiene el POM padre, config.json y los dos scripts mvnw. En Windows puedes abrir INICIAR.cmd o ejecutar en PowerShell:

~~~powershell
java -version
javac -version
.\mvnw.cmd -version
.\mvnw.cmd clean verify
.\mvnw.cmd -pl launcher exec:java
~~~

En macOS o Linux:

~~~bash
chmod +x mvnw
./mvnw -version
./mvnw clean verify
./mvnw -pl launcher exec:java
~~~

La primera compilación requiere Internet. El Wrapper descarga Maven 3.9.9. En verify se publican los módulos en el repositorio Maven local para que la ejecución aislada de launcher resuelva las dependencias. Repite clean verify tras cambiar código. Para ejecutar solo las pruebas desde la raíz usa ./mvnw test. La versión fijada de Scala es 3.3.3. El compilador Scala se descarga mediante Maven.

## Uso

| Opción | Operación |
|---|---|
| 1 | Escribe un nombre y una línea de texto |
| 2 | Introduce la ruta del TXT sin comillas, por ejemplo ejemplos/breve.txt o ejemplos/extenso.txt |
| 3 | Lista las decisiones en orden descendente de ID |
| 4 | Introduce el ID de un registro y edita su nota |
| 5 | Elige el ID y confirma con SI solo si quieres eliminarlo |
| 6 | Ejecuta los tres casos con reloj simulado y guarda tres registros DEMO |
| 0 | Sale y cierra H2 |

En modo normal el reloj mide la ejecución real. Con la configuración inicial la demostración produce los siguientes resultados:

| Caso | Bytes | Latencia previa | Estrategia | Resultado |
|---|---:|---:|---|---|
| DEMO-1 | 12 | 0 ms | Fast | 3 palabras |
| DEMO-2 | 14 | 600 ms | Safe | 0 controles inesperados |
| DEMO-3 | 102408 | 15 ms | Precise | 25602 palabras, sol aparece 17068 veces |

El tercer caso mide más de 100 KiB. Para contrastarlo, el archivo real ejemplos/extenso.txt ocupa 126000 bytes, contiene 24000 palabras y repite agua 12000 veces. Los tiempos reales dependen de la máquina. La demo usa un monitor independiente.

## Configuración y privacidad

El JSON se lee al inicio. limiteBytes acepta de 2 a 10000000 y limiteMs de 1 a 60000. La lista plugins contiene los nombres de clases de confianza del paquete pe.utp. Se requieren los ID Fast, Safe y Precise. Usa la base local incluida para prácticas sin información sensible. Las variables DOC_USER y DOC_PASSWORD se toman del entorno del proceso, no de un lector de archivos .env. Si decides configurarlas, hazlo antes de la primera conexión y conserva los valores al reiniciar. Nunca publiques contraseñas. Si H2 está bloqueado, cierra la otra sesión.

## Estructura y evidencias

- [Arquitectura y requisitos](docs/architecture.md) y [UML](docs/diagrams/clases.svg).
- [Contrato](plugin-api/src/main/java/pe/utp/Strategy.java), [monitor](adaptive-core/src/main/java/pe/utp/AdaptiveMonitor.java) y [algoritmo Scala](plugins-scala/src/main/scala/pe/utp/PreciseProcessor.scala).
- [Esquema SQL](db/schema.sql) y [pruebas](launcher/src/test/java/pe/utp/SistemaTest.java).
- [Resultados](docs/evidencias/final-build.txt) y [cobertura CSV](docs/evidencias/cobertura/jacoco.csv). Para navegar la cobertura abre docs/evidencias/cobertura/index.html localmente. Cada verify actualiza launcher/target/site/jacoco-aggregate y launcher/target/surefire-reports.
- Abre docs/doxygen/html/index.html localmente para consultar la API Java. Para regenerarla instala Doxygen y Graphviz, ejecuta doxygen Doxyfile y copia docs/diagrams dentro de docs/doxygen/html. La estrategia Scala se describe en architecture.md y en su propio archivo.
- La presentación interactiva se abre localmente en docs/Presentacion.html. Usa las flechas para navegar. El simulador es didáctico. La evidencia ejecutable es el programa Java.

## Alcance y procedencia

Reelaboración del [avance del equipo](https://github.com/aronvargasyucra-design/proyecto_final_POO_adaptive_system/tree/10fc99f4ca4779331367157f6a3955e7fab4cb5c/POO_Project) para el tema 2 de la consigna del curso. La estructura nueva parte de la raíz. Conserva la idea de los siete módulos y sustituye las clases anteriores.

## Verificación del sistema

En la opción 6, la línea «Regla aplicada» muestra los valores que provocaron la decisión. La opción 3 presenta cada registro con su ID y nota. Se verificaron 20 pruebas, incluidas la cancelación de una eliminación y la recuperación tras una entrada vacía. JaCoCo registró 175 de 181 líneas cubiertas (96,69 %).

Los datos de ejemplo contienen tildes. Por ello breve.txt tiene 46 caracteres y 48 bytes, mientras extenso.txt tiene 120000 caracteres y 126000 bytes.
