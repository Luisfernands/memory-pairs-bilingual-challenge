# Guía rápida para explicar el código (uso interno del equipo)

Esta guía no es para entregar: sirve para que cualquiera del equipo pueda
explicar el código si el tutor pregunta.

## 1. ¿Qué es "el modelo"?

Es la parte del programa que tiene **las reglas del juego**, sin nada de pantallas.
La idea es separar el "qué pasa" (modelo) del "cómo se ve" (vista, JavaFX).
Por eso se puede probar con JUnit sin abrir ninguna ventana.

## 2. Las clases, en una frase cada una

| Clase | Qué hace | Ejemplo |
|---|---|---|
| `Carta` | Guarda un término, su idioma y si está volteada o emparejada | "Herencia" [ES] |
| `Tablero` | Crea las 16 cartas, las mezcla y responde preguntas sobre ellas | ¿Quedan parejas? |
| `Partida` | Aplica las reglas: clics, puntos, intentos, tiempo, victoria/derrota | +100, −10, +5/seg |
| `EstadoJuego` | Dice si la partida va EN_CURSO, es VICTORIA o DERROTA | |

Relación: una **Partida** usa un **Tablero**, y el **Tablero** contiene 16 **Cartas**
(composición: las cartas se crean con el tablero y no existen sin él).

## 3. Lo que aplicamos de las lecturas

**Encapsulamiento (Lectura 4).** Todos los atributos son `private`. Desde afuera solo
se leen con `getPuntaje()`, `isVolteada()`, etc. Así nadie puede poner
`puntaje = 9999` a mano; el puntaje solo cambia con las reglas de `procesarSeleccion`.

**Cohesión y bajo acoplamiento (Lectura 4).** Cada clase hace una sola cosa. La
`Carta` solo sabe si es pareja de otra; el `Tablero` solo maneja cartas; la `Partida`
solo aplica reglas. Si mañana cambiamos el vocabulario, solo tocamos `Tablero`.

**Contenedores (Lectura 5).**
- `ArrayList<Carta>` en `Tablero`: contenedor secuencial, ideal porque accedemos
  mucho por posición (`cartas.get(posicion)`) y casi no agregamos ni quitamos.
- `TreeSet<Integer>` en `tieneParejasValidas()`: un conjunto no guarda repetidos,
  así que si después de meter los 16 `idPar` quedan 8, hay exactamente 8 parejas.
- Ciclos `for-each` para recorrer las cartas (`for (Carta carta : cartas)`).

## 4. Cómo funciona un turno (`Partida.procesarSeleccion`)

1. El jugador hace clic en una carta → si es la primera, solo se voltea.
2. Hace clic en otra → se cuenta un intento y se comparan:
   - **Son pareja** (mismo `idPar`, distinto idioma): +100 y quedan descubiertas.
   - **No son pareja**: −10 y quedan visibles. La interfaz espera 1 segundo y llama
     `ocultarCartasNoCoincidentes()`.
3. Los clics se ignoran si la carta ya está emparejada, ya está volteada, hay dos
   cartas esperando ocultarse o la partida ya terminó.

**¿Por qué el modelo no cuenta el tiempo solo?** Porque contar segundos reales es
trabajo de la interfaz (un `Timeline` de JavaFX en la Entrega 3). El modelo solo tiene
`descontarSegundo()`, y la interfaz lo llamará cada segundo. Así, en las pruebas
podemos "adelantar" 120 segundos en un instante.

## 5. Puntaje final (ejemplo para el tutor)

8 aciertos × 100 = 800 · 1 fallo × −10 = −10 · sobran 100 seg × 5 = +500
**Total = 1290** (es justo lo que verifica la prueba `puntajeFinalConBonus`).

## 6. Las pruebas JUnit

Están en `src/test/java`. Cada prueba tiene un nombre en español (`@DisplayName`)
que dice lo que verifica. Son las reglas de la sección 6.3 de la Entrega 1:
16 cartas y 8 parejas, dos cartas del mismo idioma no son pareja, una pareja
encontrada no se vuelve a seleccionar, 120 segundos, victoria, derrota y puntaje.

`@BeforeEach` crea un objeto nuevo antes de cada prueba, para que ninguna afecte
a las otras. Como el tablero se mezcla al azar, las pruebas no buscan cartas en
posiciones fijas: usan `buscarPareja()` para encontrar dónde quedó cada pareja.

## 7. Reparto sugerido para explicar (según la Entrega 1)

- Integrante 1: `Carta`
- Integrante 2: `Tablero` y los contenedores
- Integrante 3: `Partida` y el puntaje
- Integrante 4: las pruebas JUnit
- Integrante 5: cómo se conectará esto con JavaFX en la Entrega 3
