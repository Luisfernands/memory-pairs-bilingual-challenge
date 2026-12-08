package memorypairs.modelo;

/**
 * Representa una carta del juego.
 * <p>
 * Cada carta muestra un término de programación en un idioma (español o inglés).
 * Dos cartas forman pareja cuando tienen el mismo {@code idPar} pero están en
 * idiomas diferentes. Por ejemplo, "Herencia" (español) e "Inheritance" (inglés)
 * comparten el mismo identificador de pareja.
 * </p>
 * <p>
 * Todos los atributos son privados (encapsulamiento): desde afuera solo se
 * pueden consultar con los métodos {@code get} y {@code is}, y solo se pueden
 * cambiar mediante los métodos que respetan las reglas del juego.
 * </p>
 *
 * @author Miguel Ángel Rodríguez López
 * @author Luis Fernando Samboni Molina
 * @author Fabio Yesid Sánchez Estrada
 * @author Brandon Alexis Romero Peñaranda
 * @author Brandon Rincón Cala
 * @version 1.0
 */
public class Carta {

    /**
     * Código que identifica a las cartas escritas en español.
     */
    public static final String IDIOMA_ESPANOL = "ES";

    /**
     * Código que identifica a las cartas escritas en inglés.
     */
    public static final String IDIOMA_INGLES = "EN";

    /**
     * Número que comparten las dos cartas de una misma pareja.
     * Por ejemplo, "Algoritmo" y "Algorithm" tienen el mismo idPar.
     */
    private int idPar;

    /**
     * Palabra o término que muestra la carta (por ejemplo, "Clase" o "Class").
     */
    private String texto;

    /**
     * Idioma de la carta. Solo puede ser {@link #IDIOMA_ESPANOL} o {@link #IDIOMA_INGLES}.
     */
    private String idioma;

    /**
     * Indica si la carta está boca arriba ({@code true}) o boca abajo ({@code false}).
     */
    private boolean volteada;

    /**
     * Indica si la carta ya fue emparejada correctamente.
     * Una carta emparejada queda descubierta y no se puede volver a seleccionar.
     */
    private boolean emparejada;

    /**
     * Crea una carta nueva, boca abajo y sin emparejar.
     *
     * @param idPar  número de la pareja a la que pertenece la carta (debe ser mayor que cero)
     * @param texto  término que muestra la carta (no puede estar vacío)
     * @param idioma idioma de la carta: {@link #IDIOMA_ESPANOL} o {@link #IDIOMA_INGLES}
     * @throws IllegalArgumentException si alguno de los datos no es válido
     */
    public Carta(int idPar, String texto, String idioma) {
        if (idPar <= 0) {
            throw new IllegalArgumentException("El idPar debe ser mayor que cero.");
        }
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El texto de la carta no puede estar vacío.");
        }
        if (!IDIOMA_ESPANOL.equals(idioma) && !IDIOMA_INGLES.equals(idioma)) {
            throw new IllegalArgumentException("El idioma debe ser ES o EN.");
        }
        this.idPar = idPar;
        this.texto = texto.trim();
        this.idioma = idioma;
        this.volteada = false;
        this.emparejada = false;
    }

    /**
     * Pone la carta boca arriba para que el jugador vea su texto.
     * <p>
     * Si la carta ya está emparejada no pasa nada, porque ya está descubierta.
     * </p>
     */
    public void voltear() {
        if (!emparejada) {
            volteada = true;
        }
    }

    /**
     * Pone la carta boca abajo otra vez.
     * <p>
     * Se usa cuando el jugador falla. Una carta emparejada nunca se oculta,
     * porque según las reglas debe quedar visible el resto de la partida.
     * </p>
     */
    public void ocultar() {
        if (!emparejada) {
            volteada = false;
        }
    }

    /**
     * Marca la carta como emparejada. A partir de ese momento queda
     * boca arriba y ya no se puede seleccionar ni ocultar.
     */
    public void marcarComoEmparejada() {
        emparejada = true;
        volteada = true;
    }

    /**
     * Revisa si esta carta y otra carta forman una pareja bilingüe correcta.
     * <p>
     * Para que sean pareja se deben cumplir tres condiciones:
     * </p>
     * <ol>
     *   <li>No pueden ser la misma carta.</li>
     *   <li>Deben tener el mismo {@code idPar}.</li>
     *   <li>Deben estar en idiomas diferentes (dos cartas en español no son pareja).</li>
     * </ol>
     *
     * @param otraCarta la carta con la que se compara
     * @return {@code true} si las dos cartas son pareja; {@code false} en caso contrario
     */
    public boolean esParejaDe(Carta otraCarta) {
        if (otraCarta == null || otraCarta == this) {
            return false;
        }
        boolean mismoPar = this.idPar == otraCarta.idPar;
        boolean idiomasDiferentes = !this.idioma.equals(otraCarta.idioma);
        return mismoPar && idiomasDiferentes;
    }

    /**
     * Devuelve el número de pareja de la carta.
     *
     * @return el idPar de la carta
     */
    public int getIdPar() {
        return idPar;
    }

    /**
     * Devuelve el término que muestra la carta.
     *
     * @return el texto de la carta
     */
    public String getTexto() {
        return texto;
    }

    /**
     * Devuelve el idioma de la carta.
     *
     * @return {@link #IDIOMA_ESPANOL} o {@link #IDIOMA_INGLES}
     */
    public String getIdioma() {
        return idioma;
    }

    /**
     * Indica si la carta está boca arriba.
     *
     * @return {@code true} si la carta está volteada
     */
    public boolean isVolteada() {
        return volteada;
    }

    /**
     * Indica si la carta ya fue emparejada.
     *
     * @return {@code true} si la carta ya encontró su pareja
     */
    public boolean isEmparejada() {
        return emparejada;
    }

    /**
     * Devuelve una descripción corta de la carta, útil para depurar
     * (por ejemplo: {@code [ES] Herencia}).
     *
     * @return texto con el idioma y el término de la carta
     */
    @Override
    public String toString() {
        return "[" + idioma + "] " + texto;
    }
}
