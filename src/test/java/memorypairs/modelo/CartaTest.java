package memorypairs.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link Carta}.
 * <p>
 * Verifican que una carta se cree correctamente, que se pueda voltear y
 * ocultar, y que solo forme pareja con su equivalente en el otro idioma.
 * </p>
 *
 * @author Brandon Alexis Romero Peñaranda
 * @version 1.0
 */
public class CartaTest {

    /**
     * Carta en español usada en las pruebas ("Herencia").
     */
    private Carta herencia;

    /**
     * Carta en inglés que es pareja de {@link #herencia} ("Inheritance").
     */
    private Carta inheritance;

    /**
     * Carta en inglés de otra pareja ("Class").
     */
    private Carta clase;

    /**
     * Crea cartas nuevas antes de cada prueba, para que una prueba
     * no afecte a las demás.
     */
    @BeforeEach
    public void prepararCartas() {
        herencia = new Carta(3, "Herencia", Carta.IDIOMA_ESPANOL);
        inheritance = new Carta(3, "Inheritance", Carta.IDIOMA_INGLES);
        clase = new Carta(4, "Class", Carta.IDIOMA_INGLES);
    }

    /**
     * Una carta nueva debe guardar sus datos y empezar boca abajo y sin emparejar.
     */
    @Test
    @DisplayName("Una carta nueva empieza boca abajo y sin emparejar")
    public void cartaNuevaEmpiezaBocaAbajo() {
        assertEquals(3, herencia.getIdPar());
        assertEquals("Herencia", herencia.getTexto());
        assertEquals(Carta.IDIOMA_ESPANOL, herencia.getIdioma());
        assertFalse(herencia.isVolteada());
        assertFalse(herencia.isEmparejada());
    }

    /**
     * Voltear pone la carta boca arriba y ocultar la vuelve a poner boca abajo.
     */
    @Test
    @DisplayName("Voltear y ocultar cambian el estado de la carta")
    public void voltearYOcultar() {
        herencia.voltear();
        assertTrue(herencia.isVolteada());
        herencia.ocultar();
        assertFalse(herencia.isVolteada());
    }

    /**
     * Una carta emparejada debe quedar visible aunque se intente ocultar.
     */
    @Test
    @DisplayName("Una carta emparejada no se puede ocultar")
    public void cartaEmparejadaNoSeOculta() {
        herencia.marcarComoEmparejada();
        herencia.ocultar();
        assertTrue(herencia.isVolteada());
        assertTrue(herencia.isEmparejada());
    }

    /**
     * "Herencia" e "Inheritance" tienen el mismo idPar y distinto idioma: son pareja.
     */
    @Test
    @DisplayName("Dos cartas del mismo par en idiomas distintos son pareja")
    public void parejaBilingueCorrecta() {
        assertTrue(herencia.esParejaDe(inheritance));
        assertTrue(inheritance.esParejaDe(herencia));
    }

    /**
     * Cartas de pares diferentes no son pareja.
     */
    @Test
    @DisplayName("Cartas de pares diferentes no son pareja")
    public void paresDiferentesNoSonPareja() {
        assertFalse(herencia.esParejaDe(clase));
    }

    /**
     * Dos cartas en el mismo idioma no forman coincidencia,
     * aunque tengan el mismo idPar (criterio de la sección 6.3).
     */
    @Test
    @DisplayName("Dos cartas del mismo idioma no son pareja")
    public void mismoIdiomaNoEsPareja() {
        Carta otraEnEspanol = new Carta(3, "Herencia", Carta.IDIOMA_ESPANOL);
        assertFalse(herencia.esParejaDe(otraEnEspanol));
    }

    /**
     * Una carta no es pareja de sí misma ni de {@code null}.
     */
    @Test
    @DisplayName("Una carta no es pareja de sí misma ni de null")
    public void noEsParejaDeSiMismaNiDeNull() {
        assertFalse(herencia.esParejaDe(herencia));
        assertFalse(herencia.esParejaDe(null));
    }

    /**
     * El constructor debe rechazar datos inválidos.
     */
    @Test
    @DisplayName("El constructor rechaza datos inválidos")
    public void constructorRechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Carta(0, "Clase", Carta.IDIOMA_ESPANOL));
        assertThrows(IllegalArgumentException.class,
                () -> new Carta(1, "   ", Carta.IDIOMA_ESPANOL));
        assertThrows(IllegalArgumentException.class,
                () -> new Carta(1, "Clase", "FR"));
    }
}
