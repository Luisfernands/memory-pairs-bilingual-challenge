# Memory Pairs: Bilingual Challenge — Entrega 2 (Semana 5)

Paradigmas de Programación · Politécnico Grancolombiano

Código fuente del **modelo** (lógica de negocio) del juego, con pruebas unitarias en
JUnit 5 y documentación Javadoc. No incluye interfaz gráfica: la parte en JavaFX
corresponde a la Entrega 3.

## Contenido

```
MemoryPairs/
├── pom.xml                         Proyecto Maven (Java 17 + JUnit 5)
├── src/main/java/memorypairs/modelo/
│   ├── Carta.java                  Una carta (término en español o inglés)
│   ├── Tablero.java                16 cartas en cuadrícula 4x4 (ArrayList)
│   ├── Partida.java                Turnos, puntaje, intentos y cronómetro
│   ├── EstadoJuego.java            EN_CURSO, VICTORIA o DERROTA
│   └── package-info.java           Descripción del paquete para el Javadoc
├── src/test/java/memorypairs/modelo/
│   ├── CartaTest.java              8 pruebas
│   ├── TableroTest.java            8 pruebas
│   └── PartidaTest.java            16 pruebas
└── javadoc/                        Documentación generada (abrir index.html)
```

## Cómo abrirlo y ejecutar las pruebas

**NetBeans / IntelliJ IDEA / Eclipse:** abrir la carpeta `MemoryPairs` como proyecto
Maven (el IDE reconoce el `pom.xml` y descarga JUnit solo). Luego clic derecho en
`src/test/java` → *Run Tests* / *Ejecutar pruebas*.

**Desde la terminal (con Maven instalado):**

```
mvn test          # ejecuta las 32 pruebas
mvn javadoc:javadoc   # vuelve a generar el Javadoc en target/site/apidocs
```

**Ver el Javadoc:** abrir `javadoc/index.html` en el navegador.

## Resultado de las pruebas

32 pruebas, 32 exitosas, 0 fallidas.
