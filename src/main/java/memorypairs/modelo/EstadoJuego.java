package memorypairs.modelo;

/**
 * Representa los posibles estados en los que puede estar una partida.
 * <p>
 * Se usa un tipo enumerado ({@code enum}) porque la partida solo puede estar
 * en uno de estos tres estados, y así se evita usar números o textos sueltos.
 * </p>
 *
 * @author Miguel Ángel Rodríguez López
 * @author Luis Fernando Samboni Molina
 * @author Fabio Yesid Sánchez Estrada
 * @author Brandon Alexis Romero Peñaranda
 * @author Brandon Rincón Cala
 * @version 1.0
 */
public enum EstadoJuego {

    /**
     * La partida sigue activa: quedan parejas por encontrar
     * y todavía hay tiempo en el cronómetro.
     */
    EN_CURSO,

    /**
     * El jugador encontró las 8 parejas antes de que se acabara el tiempo.
     */
    VICTORIA,

    /**
     * El cronómetro llegó a cero y todavía quedaban parejas sin encontrar.
     */
    DERROTA
}
