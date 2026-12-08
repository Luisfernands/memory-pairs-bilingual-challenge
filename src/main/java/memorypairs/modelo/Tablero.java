package memorypairs.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * Representa el tablero del juego: una cuadrícula de 4 filas por 4 columnas
 * con 16 cartas (8 parejas bilingües).
 * <p>
 * Las cartas se guardan en un {@link ArrayList}, que es un contenedor secuencial:
 * cada carta ocupa una posición de 0 a 15. Se eligió {@code ArrayList} porque el
 * juego consulta mucho las cartas por su posición y casi no agrega ni quita cartas.
 * </p>
 * <p>
 * Relación entre clases: el tablero <b>contiene</b> a sus cartas (composición),
 * porque las cartas se crean con el tablero y no existen fuera de él.
 * </p>
 *
 * @author Miguel Ángel Rodríguez López
 * @author Luis Fernando Samboni Molina
 * @author Fabio Yesid Sánchez Estrada
 * @author Brandon Alexis Romero Peñaranda
 * @author Brandon Rincón Cala
 * @version 1.0
 */
public class Tablero {

    /**
     * Número de filas del tablero.
     */
    public static final int FILAS = 4;

    /**
     * Número de columnas del tablero.
     */
    public static final int COLUMNAS = 4;

    /**
     * Cantidad total de cartas (4 x 4 = 16).
     */
    public static final int TOTAL_CARTAS = FILAS * COLUMNAS;

    /**
     * Cantidad de parejas del tablero (16 / 2 = 8).
     */
    public static final int TOTAL_PAREJAS = TOTAL_CARTAS / 2;

    /**
     * Banco de vocabulario de la Entrega 1 (sección 6.1).
     * Cada fila tiene el término en español y su equivalente en inglés.
     */
    private static final String[][] BANCO_PAREJAS = {
        {"Algoritmo", "Algorithm"},
        {"Variable", "Variable"},
        {"Herencia", "Inheritance"},
        {"Clase", "Class"},
        {"Objeto", "Object"},
        {"Método", "Method"},
        {"Bucle", "Loop"},
        {"Condición", "Condition"}
    };

    /**
     * Lista con las 16 cartas del tablero, en el orden en que se muestran
     * (posición 0 = esquina superior izquierda, posición 15 = esquina inferior derecha).
     */
    private List<Carta> cartas;

    /**
     * Número de filas de este tablero.
     */
    private int filas;

    /**
     * Número de columnas de este tablero.
     */
    private int columnas;

    /**
     * Crea un tablero listo para jugar: genera las 16 cartas
     * a partir del banco de vocabulario y las mezcla.
     */
    public Tablero() {
        this.filas = FILAS;
        this.columnas = COLUMNAS;
        this.cartas = new ArrayList<Carta>();
        inicializarTablero();
        mezclarCartas();
    }

    /**
     * Crea las 16 cartas del tablero (sin mezclarlas).
     * <p>
     * Por cada fila del banco de vocabulario se crean dos cartas con el mismo
     * {@code idPar}: una en español y otra en inglés. Si el tablero ya tenía
     * cartas, se borran y se crean de nuevo (sirve para reiniciar).
     * </p>
     */
    public void inicializarTablero() {
        cartas.clear();
        for (int i = 0; i < BANCO_PAREJAS.length; i++) {
            int idPar = i + 1;
            cartas.add(new Carta(idPar, BANCO_PAREJAS[i][0], Carta.IDIOMA_ESPANOL));
            cartas.add(new Carta(idPar, BANCO_PAREJAS[i][1], Carta.IDIOMA_INGLES));
        }
    }

    /**
     * Cambia el orden de las cartas de forma aleatoria (barajar).
     * Se usa el método {@link Collections#shuffle(List)} de Java.
     */
    public void mezclarCartas() {
        Collections.shuffle(cartas);
    }

    /**
     * Devuelve la carta que está en una posición del tablero.
     *
     * @param posicion número de la casilla, de 0 a 15
     * @return la carta que está en esa posición
     * @throws IllegalArgumentException si la posición está fuera del tablero
     */
    public Carta obtenerCarta(int posicion) {
        if (posicion < 0 || posicion >= cartas.size()) {
            throw new IllegalArgumentException(
                    "La posición " + posicion + " no existe. Debe estar entre 0 y "
                    + (cartas.size() - 1) + ".");
        }
        return cartas.get(posicion);
    }

    /**
     * Indica si todavía hay parejas por encontrar.
     * <p>
     * Recorre las cartas con un ciclo for-each: si encuentra al menos una
     * carta sin emparejar, quiere decir que la partida no ha terminado.
     * </p>
     *
     * @return {@code true} si queda al menos una pareja pendiente
     */
    public boolean quedanParesPendientes() {
        for (Carta carta : cartas) {
            if (!carta.isEmparejada()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Cuenta cuántas parejas ya se encontraron.
     * Como cada pareja tiene dos cartas, se cuentan las cartas emparejadas
     * y se divide entre dos.
     *
     * @return número de parejas encontradas (de 0 a 8)
     */
    public int contarParesEncontrados() {
        int cartasEmparejadas = 0;
        for (Carta carta : cartas) {
            if (carta.isEmparejada()) {
                cartasEmparejadas++;
            }
        }
        return cartasEmparejadas / 2;
    }

    /**
     * Comprueba que el tablero esté bien armado, según los criterios de la Entrega 1:
     * exactamente 16 cartas, 8 parejas distintas y cada pareja con una carta en
     * español y otra en inglés.
     * <p>
     * Usa un {@link TreeSet} (contenedor tipo conjunto) para guardar los idPar,
     * porque un conjunto no admite repetidos: si al final tiene 8 elementos,
     * hay exactamente 8 parejas diferentes.
     * </p>
     *
     * @return {@code true} si el tablero cumple todas las condiciones
     */
    public boolean tieneParejasValidas() {
        if (cartas.size() != TOTAL_CARTAS) {
            return false;
        }
        TreeSet<Integer> idsDiferentes = new TreeSet<Integer>();
        for (Carta carta : cartas) {
            idsDiferentes.add(carta.getIdPar());
        }
        if (idsDiferentes.size() != TOTAL_PAREJAS) {
            return false;
        }
        for (Carta carta : cartas) {
            int companeras = 0;
            for (Carta otra : cartas) {
                if (carta.esParejaDe(otra)) {
                    companeras++;
                }
            }
            if (companeras != 1) {
                return false;
            }
        }
        return true;
    }

    /**
     * Devuelve la cantidad de cartas que hay en el tablero.
     *
     * @return número de cartas (16 en un tablero normal)
     */
    public int getTotalCartas() {
        return cartas.size();
    }

    /**
     * Devuelve el número de filas del tablero.
     *
     * @return número de filas (4)
     */
    public int getFilas() {
        return filas;
    }

    /**
     * Devuelve el número de columnas del tablero.
     *
     * @return número de columnas (4)
     */
    public int getColumnas() {
        return columnas;
    }
}
