/**
 * Modelo (lógica de negocio) del juego <b>Memory Pairs: Bilingual Challenge</b>.
 * <p>
 * Este paquete contiene únicamente las clases que manejan las reglas del juego.
 * No tiene nada de JavaFX: la interfaz gráfica (Entrega 3) solo usará estas
 * clases. Gracias a esa separación entre Modelo y Vista, las reglas se pueden
 * probar con JUnit sin abrir ninguna ventana.
 * </p>
 * <ul>
 *   <li>{@link memorypairs.modelo.Carta}: una carta con un término en español o en inglés.</li>
 *   <li>{@link memorypairs.modelo.Tablero}: las 16 cartas (8 parejas) en una cuadrícula de 4x4.</li>
 *   <li>{@link memorypairs.modelo.Partida}: controla turnos, puntaje, intentos y cronómetro.</li>
 *   <li>{@link memorypairs.modelo.EstadoJuego}: indica si la partida sigue, se ganó o se perdió.</li>
 * </ul>
 */
package memorypairs.modelo;
