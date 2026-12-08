package memorypairs.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link Partida}.
 * <p>
 * Verifican las reglas del juego: +100 por acierto, -10 por fallo,
 * cronómetro de 120 segundos, victoria, derrota y bonus de +5 por segundo.
 * </p>
 * <p>
 * Como el tablero se mezcla al azar, las pruebas no saben de antemano dónde
 * está cada carta. Por eso se usan los métodos auxiliares
 * {@link #buscarPareja(int)} y {@link #buscarNoPareja(int)}.
 * </p>
 *
 * @author Brandon Alexis Romero Peñaranda
 * @version 1.0
 */
public class PartidaTest {

    /**
     * Partida nueva que se usa en cada prueba.
     */
    private Partida partida;

    /**
     * Crea una partida nueva antes de cada prueba.
     */
    @BeforeEach
    public void prepararPartida() {
        partida = new Partida();
    }

    /**
     * Busca la posición de la carta que es pareja de la carta en {@code posicion}.
     *
     * @param posicion posición de una carta del tablero
     * @return posición de su pareja, o -1 si no se encuentra
     */
    private int buscarPareja(int posicion) {
        Tablero tablero = partida.getTablero();
        Carta carta = tablero.obtenerCarta(posicion);
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            if (carta.esParejaDe(tablero.obtenerCarta(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Busca una carta que NO sea pareja de la carta en {@code posicion}.
     *
     * @param posicion posición de una carta del tablero
     * @return posición de una carta que no es su pareja
     */
    private int buscarNoPareja(int posicion) {
        Tablero tablero = partida.getTablero();
        Carta carta = tablero.obtenerCarta(posicion);
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            if (i != posicion && !carta.esParejaDe(tablero.obtenerCarta(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Encuentra todas las parejas del tablero, una por una.
     */
    private void resolverTablero() {
        Tablero tablero = partida.getTablero();
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            if (!tablero.obtenerCarta(i).isEmparejada()) {
                partida.procesarSeleccion(i);
                partida.procesarSeleccion(buscarPareja(i));
            }
        }
    }

    /**
     * Una partida nueva empieza con 0 puntos, 0 intentos, 120 segundos y en curso.
     */
    @Test
    @DisplayName("Una partida nueva empieza con los valores iniciales")
    public void partidaNuevaValoresIniciales() {
        assertEquals(0, partida.getPuntaje());
        assertEquals(0, partida.getIntentos());
        assertEquals(120, partida.getTiempoRestante());
        assertEquals(EstadoJuego.EN_CURSO, partida.verificarEstadoPartida());
    }

    /**
     * La primera carta de un intento solo se voltea; todavía no cuenta como intento.
     */
    @Test
    @DisplayName("La primera carta solo se voltea")
    public void primeraCartaSoloSeVoltea() {
        boolean resultado = partida.procesarSeleccion(0);
        assertFalse(resultado);
        assertTrue(partida.getTablero().obtenerCarta(0).isVolteada());
        assertEquals(0, partida.getIntentos());
    }

    /**
     * Encontrar una pareja suma 100 puntos y las dos cartas quedan emparejadas.
     */
    @Test
    @DisplayName("Un acierto suma 100 puntos")
    public void aciertoSuma100() {
        int pareja = buscarPareja(0);
        partida.procesarSeleccion(0);
        boolean resultado = partida.procesarSeleccion(pareja);

        assertTrue(resultado);
        assertEquals(100, partida.getPuntaje());
        assertEquals(1, partida.getIntentos());
        assertTrue(partida.getTablero().obtenerCarta(0).isEmparejada());
        assertTrue(partida.getTablero().obtenerCarta(pareja).isEmparejada());
    }

    /**
     * Fallar resta 10 puntos y las cartas quedan visibles hasta que se ocultan.
     */
    @Test
    @DisplayName("Un fallo resta 10 puntos y luego las cartas se ocultan")
    public void falloResta10() {
        int otra = buscarNoPareja(0);
        partida.procesarSeleccion(0);
        boolean resultado = partida.procesarSeleccion(otra);

        assertFalse(resultado);
        assertEquals(-10, partida.getPuntaje());
        assertEquals(1, partida.getFallos());
        assertTrue(partida.hayCartasPorOcultar());
        assertTrue(partida.getTablero().obtenerCarta(0).isVolteada());

        partida.ocultarCartasNoCoincidentes();

        assertFalse(partida.hayCartasPorOcultar());
        assertFalse(partida.getTablero().obtenerCarta(0).isVolteada());
        assertFalse(partida.getTablero().obtenerCarta(otra).isVolteada());
        assertNull(partida.getPrimeraCartaSeleccionada());
    }

    /**
     * Mientras dos cartas falladas siguen visibles, no se puede voltear otra.
     */
    @Test
    @DisplayName("No se puede seleccionar mientras hay cartas por ocultar")
    public void noSeSeleccionaMientrasHayCartasPorOcultar() {
        int otra = buscarNoPareja(0);
        partida.procesarSeleccion(0);
        partida.procesarSeleccion(otra);

        int tercera = (otra == 1) ? 2 : 1;
        partida.procesarSeleccion(tercera);

        assertFalse(partida.getTablero().obtenerCarta(tercera).isVolteada());
        assertEquals(1, partida.getIntentos());
    }

    /**
     * Una pareja ya encontrada no se puede volver a seleccionar.
     */
    @Test
    @DisplayName("Una carta emparejada no se puede volver a seleccionar")
    public void cartaEmparejadaNoSeSelecciona() {
        int pareja = buscarPareja(0);
        partida.procesarSeleccion(0);
        partida.procesarSeleccion(pareja);

        partida.procesarSeleccion(0);

        assertNull(partida.getPrimeraCartaSeleccionada());
        assertEquals(1, partida.getIntentos());
    }

    /**
     * Hacer clic dos veces en la misma carta no cuenta como intento.
     */
    @Test
    @DisplayName("Hacer clic dos veces en la misma carta no cuenta")
    public void mismaCartaDosVeces() {
        partida.procesarSeleccion(0);
        partida.procesarSeleccion(0);
        assertEquals(0, partida.getIntentos());
        assertEquals(0, partida.getPuntaje());
    }

    /**
     * Cada llamada a descontarSegundo resta un segundo al cronómetro.
     */
    @Test
    @DisplayName("El cronómetro descuenta de a un segundo")
    public void cronometroDescuenta() {
        partida.descontarSegundo();
        partida.descontarSegundo();
        assertEquals(118, partida.getTiempoRestante());
    }

    /**
     * Si se acaban los 120 segundos sin completar el tablero, se pierde.
     */
    @Test
    @DisplayName("Si se acaba el tiempo la partida termina en derrota")
    public void derrotaPorTiempo() {
        for (int i = 0; i < 120; i++) {
            partida.descontarSegundo();
        }
        assertEquals(0, partida.getTiempoRestante());
        assertEquals(EstadoJuego.DERROTA, partida.verificarEstadoPartida());

        partida.descontarSegundo();
        assertEquals(0, partida.getTiempoRestante());
    }

    /**
     * Después de perder ya no se pueden voltear cartas.
     */
    @Test
    @DisplayName("Después de perder no se pueden seleccionar cartas")
    public void noSeJuegaDespuesDePerder() {
        for (int i = 0; i < 120; i++) {
            partida.descontarSegundo();
        }
        partida.procesarSeleccion(0);
        assertFalse(partida.getTablero().obtenerCarta(0).isVolteada());
    }

    /**
     * Al encontrar las 8 parejas a tiempo se gana con 800 puntos.
     */
    @Test
    @DisplayName("Encontrar las 8 parejas produce la victoria")
    public void victoriaAlCompletarTablero() {
        resolverTablero();
        assertEquals(EstadoJuego.VICTORIA, partida.verificarEstadoPartida());
        assertEquals(800, partida.getPuntaje());
        assertEquals(8, partida.getTablero().contarParesEncontrados());
    }

    /**
     * Puntaje final con victoria: 8 aciertos (800) - 1 fallo (10) + 100 segundos x 5 (500) = 1290.
     */
    @Test
    @DisplayName("El puntaje final suma el bonus de tiempo al ganar")
    public void puntajeFinalConBonus() {
        int otra = buscarNoPareja(0);
        partida.procesarSeleccion(0);
        partida.procesarSeleccion(otra);
        partida.ocultarCartasNoCoincidentes();

        for (int i = 0; i < 20; i++) {
            partida.descontarSegundo();
        }
        resolverTablero();

        assertEquals(100, partida.getTiempoRestante());
        assertEquals(790, partida.getPuntaje());
        assertEquals(1290, partida.calcularPuntajeFinal());
    }

    /**
     * Si se pierde, el puntaje final no incluye bonus de tiempo.
     */
    @Test
    @DisplayName("Sin victoria no hay bonus de tiempo")
    public void puntajeFinalSinBonus() {
        int pareja = buscarPareja(0);
        partida.procesarSeleccion(0);
        partida.procesarSeleccion(pareja);
        for (int i = 0; i < 120; i++) {
            partida.descontarSegundo();
        }
        assertEquals(100, partida.calcularPuntajeFinal());
    }

    /**
     * Al ganar el cronómetro se detiene.
     */
    @Test
    @DisplayName("Al ganar el cronómetro se detiene")
    public void cronometroSeDetieneAlGanar() {
        resolverTablero();
        partida.descontarSegundo();
        assertEquals(120, partida.getTiempoRestante());
    }

    /**
     * Reiniciar deja la partida como nueva.
     */
    @Test
    @DisplayName("Reiniciar deja la partida como nueva")
    public void reiniciarPartida() {
        resolverTablero();
        partida.descontarSegundo();
        partida.reiniciar();

        assertEquals(0, partida.getPuntaje());
        assertEquals(0, partida.getIntentos());
        assertEquals(120, partida.getTiempoRestante());
        assertEquals(EstadoJuego.EN_CURSO, partida.verificarEstadoPartida());
        assertTrue(partida.getTablero().tieneParejasValidas());
    }

    /**
     * No se puede crear una partida sin tablero.
     */
    @Test
    @DisplayName("No se puede crear una partida con tablero null")
    public void partidaSinTablero() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(null));
    }
}
