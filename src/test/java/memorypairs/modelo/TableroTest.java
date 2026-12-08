package memorypairs.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link Tablero}.
 * <p>
 * Verifican que el tablero tenga 16 cartas y 8 parejas válidas, que el barajado
 * no pierda ni duplique cartas y que se detecte cuándo ya no quedan parejas.
 * </p>
 *
 * @author Brandon Alexis Romero Peñaranda
 * @version 1.0
 */
public class TableroTest {

    /**
     * Tablero nuevo que se usa en cada prueba.
     */
    private Tablero tablero;

    /**
     * Crea un tablero nuevo antes de cada prueba.
     */
    @BeforeEach
    public void prepararTablero() {
        tablero = new Tablero();
    }

    /**
     * El tablero es de 4x4 y tiene exactamente 16 cartas.
     */
    @Test
    @DisplayName("El tablero es de 4x4 con 16 cartas")
    public void tableroTiene16Cartas() {
        assertEquals(4, tablero.getFilas());
        assertEquals(4, tablero.getColumnas());
        assertEquals(16, tablero.getTotalCartas());
    }

    /**
     * El tablero tiene 8 parejas válidas, sin cartas sueltas ni parejas duplicadas.
     */
    @Test
    @DisplayName("El tablero tiene 8 parejas válidas")
    public void tableroTieneParejasValidas() {
        assertTrue(tablero.tieneParejasValidas());
    }

    /**
     * Cada pareja debe tener una carta en español y otra en inglés.
     */
    @Test
    @DisplayName("Hay 8 cartas en español y 8 en inglés")
    public void mitadEspanolMitadIngles() {
        int espanol = 0;
        int ingles = 0;
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            if (tablero.obtenerCarta(i).getIdioma().equals(Carta.IDIOMA_ESPANOL)) {
                espanol++;
            } else {
                ingles++;
            }
        }
        assertEquals(8, espanol);
        assertEquals(8, ingles);
    }

    /**
     * Al mezclar, las cartas cambian de lugar pero siguen siendo las mismas 16.
     * Se comparan los textos usando un TreeSet antes y después de mezclar.
     */
    @Test
    @DisplayName("Mezclar no pierde ni duplica cartas")
    public void mezclarConservaLasCartas() {
        TreeSet<String> antes = new TreeSet<String>();
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            antes.add(tablero.obtenerCarta(i).toString());
        }
        tablero.mezclarCartas();
        TreeSet<String> despues = new TreeSet<String>();
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            despues.add(tablero.obtenerCarta(i).toString());
        }
        assertEquals(16, tablero.getTotalCartas());
        assertEquals(antes, despues);
        assertTrue(tablero.tieneParejasValidas());
    }

    /**
     * Se puede pedir cualquier carta entre 0 y 15.
     */
    @Test
    @DisplayName("obtenerCarta funciona en los extremos del tablero")
    public void obtenerCartaEnLosExtremos() {
        assertNotNull(tablero.obtenerCarta(0));
        assertNotNull(tablero.obtenerCarta(15));
    }

    /**
     * Pedir una posición que no existe lanza una excepción.
     */
    @Test
    @DisplayName("obtenerCarta rechaza posiciones fuera del tablero")
    public void obtenerCartaFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> tablero.obtenerCarta(-1));
        assertThrows(IllegalArgumentException.class, () -> tablero.obtenerCarta(16));
    }

    /**
     * Un tablero nuevo tiene parejas pendientes; si todas se emparejan, ya no.
     */
    @Test
    @DisplayName("quedanParesPendientes detecta cuando todo está emparejado")
    public void quedanParesPendientes() {
        assertTrue(tablero.quedanParesPendientes());
        assertEquals(0, tablero.contarParesEncontrados());

        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            tablero.obtenerCarta(i).marcarComoEmparejada();
        }

        assertFalse(tablero.quedanParesPendientes());
        assertEquals(8, tablero.contarParesEncontrados());
    }

    /**
     * Inicializar de nuevo deja todas las cartas boca abajo y sin emparejar.
     */
    @Test
    @DisplayName("inicializarTablero deja todas las cartas como nuevas")
    public void inicializarTableroReiniciaCartas() {
        tablero.obtenerCarta(0).marcarComoEmparejada();
        tablero.inicializarTablero();
        for (int i = 0; i < tablero.getTotalCartas(); i++) {
            assertFalse(tablero.obtenerCarta(i).isVolteada());
            assertFalse(tablero.obtenerCarta(i).isEmparejada());
        }
        assertEquals(16, tablero.getTotalCartas());
    }
}
