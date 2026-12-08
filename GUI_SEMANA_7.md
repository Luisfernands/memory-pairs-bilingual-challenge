# Memory Pairs — interfaz JavaFX (Semanas 7 y 8)

Se conservaron las clases de modelo `Carta`, `Tablero`, `Partida` y `EstadoJuego` y las tres clases de pruebas JUnit de la Semana 5. Se agregó:

- `src/main/java/memorypairs/interfaz/MemoryPairsApp.java`: pantalla principal, interacción, pausa, reinicio, temporizador y avisos.
- `src/main/resources/memorypairs/interfaz/estilos.css`: diseño visual.
- `pom.xml`: dependencia JavaFX Controls 21.0.10 y plugin JavaFX Maven 0.0.8.

## Ejecutar desde NetBeans 32 con JDK 21

1. Extraer este ZIP en otra carpeta. No sobrescribir el proyecto anterior para conservarlo.
2. En NetBeans, abrir la carpeta `MemoryPairs` que contiene `pom.xml`.
3. Clic derecho en el proyecto → **Test**. Se espera que sigan pasando las 32 pruebas.
4. Clic derecho en el proyecto → **Goals...** (o **Run Maven → Goals...**, según el menú).
5. Escribir `clean javafx:run` y ejecutar. La primera vez Maven descargará JavaFX; se requiere conexión a Internet.
6. Si falla al resolver dependencias, revisar el acceso de Maven a Maven Central y el JDK seleccionado.

Alternativa si tienes Maven en PATH: abrir CMD en la carpeta del `pom.xml` y ejecutar `mvn clean javafx:run`.

## Capturas para el manual

1. Pantalla inicial antes de seleccionar cartas.
2. Una carta descubierta y su traducción, tras acertar.
3. Dos cartas no coincidentes durante su breve visualización (1 segundo).
4. Pantalla en pausa, con botón Continuar.
5. Tablero parcialmente completado con puntaje e intentos.
6. Aviso de victoria y bonificación del tiempo restante.
7. Aviso de derrota al agotarse el tiempo.
8. Resultados de Test en NetBeans (`Tests run: 32` y `BUILD SUCCESS`).

> La interfaz gráfica no pudo ejecutarse en este entorno de preparación porque aquí no hay acceso Maven/JavaFX. Se debe verificar ejecutándola en NetBeans antes de documentar con capturas reales.
