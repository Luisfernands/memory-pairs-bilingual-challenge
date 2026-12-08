package memorypairs.modelo;

/**
 * Controla una partida completa de Memory Pairs: la selección de cartas,
 * el puntaje, los intentos y el cronómetro.
 * <p>
 * Reglas que aplica esta clase (definidas en la Entrega 1):
 * </p>
 * <ul>
 *   <li>El jugador voltea dos cartas por intento.</li>
 *   <li>Si forman pareja: +100 puntos y quedan descubiertas.</li>
 *   <li>Si no forman pareja: -10 puntos y se ocultan después de 1 segundo.</li>
 *   <li>Hay 120 segundos para encontrar las 8 parejas.</li>
 *   <li>Si gana, cada segundo sobrante suma +5 puntos al puntaje final.</li>
 * </ul>
 * <p>
 * Esta clase no maneja tiempo real ni ventanas. La interfaz JavaFX (Entrega 3)
 * será la que llame a {@link #descontarSegundo()} cada segundo y a
 * {@link #ocultarCartasNoCoincidentes()} cuando pase el segundo de espera.
 * Así la lógica se puede probar fácilmente con JUnit.
 * </p>
 *
 * @author Miguel Ángel Rodríguez López
 * @author Luis Fernando Samboni Molina
 * @author Fabio Yesid Sánchez Estrada
 * @author Brandon Alexis Romero Peñaranda
 * @author Brandon Rincón Cala
 * @version 1.0
 */
public class Partida {

    /**
     * Puntos que se suman por cada pareja encontrada.
     */
    public static final int PUNTOS_POR_ACIERTO = 100;

    /**
     * Puntos que se restan por cada intento fallido.
     */
    public static final int PENALIZACION_POR_FALLO = 10;

    /**
     * Puntos extra por cada segundo que sobre al ganar.
     */
    public static final int BONUS_POR_SEGUNDO = 5;

    /**
     * Tiempo límite de la partida, en segundos.
     */
    public static final int TIEMPO_LIMITE = 120;

    /**
     * Tablero con las cartas de esta partida.
     */
    private Tablero tablero;

    /**
     * Puntaje acumulado (sin contar el bonus de tiempo).
     */
    private int puntaje;

    /**
     * Cantidad de intentos realizados (cada intento = voltear dos cartas).
     */
    private int intentos;

    /**
     * Cantidad de intentos fallidos.
     */
    private int fallos;

    /**
     * Segundos que le quedan al jugador.
     */
    private int tiempoRestante;

    /**
     * Primera carta que el jugador volteó en el intento actual,
     * o {@code null} si todavía no ha volteado ninguna.
     */
    private Carta primeraCartaSeleccionada;

    /**
     * Segunda carta que el jugador volteó en el intento actual,
     * o {@code null} si todavía no la ha volteado.
     */
    private Carta segundaCartaSeleccionada;

    /**
     * Crea una partida nueva con un tablero mezclado,
     * puntaje en cero y el cronómetro en 120 segundos.
     */
    public Partida() {
        this(new Tablero());
    }

    /**
     * Crea una partida usando un tablero que se recibe como parámetro.
     * Es útil para las pruebas unitarias.
     *
     * @param tablero tablero con el que se jugará la partida (no puede ser {@code null})
     * @throws IllegalArgumentException si el tablero es {@code null}
     */
    public Partida(Tablero tablero) {
        if (tablero == null) {
            throw new IllegalArgumentException("El tablero no puede ser null.");
        }
        this.tablero = tablero;
        this.puntaje = 0;
        this.intentos = 0;
        this.fallos = 0;
        this.tiempoRestante = TIEMPO_LIMITE;
        this.primeraCartaSeleccionada = null;
        this.segundaCartaSeleccionada = null;
    }

    /**
     * Procesa el clic del jugador sobre una carta del tablero.
     * <p>
     * Funciona así:
     * </p>
     * <ol>
     *   <li>Si la partida ya terminó, la carta ya está emparejada, ya está volteada
     *       o hay dos cartas falladas esperando ocultarse, el clic se ignora.</li>
     *   <li>Si es la primera carta del intento, solo se voltea.</li>
     *   <li>Si es la segunda carta, se cuenta el intento y se compara con la primera:
     *       si son pareja se suman 100 puntos; si no, se restan 10 y quedan
     *       visibles hasta que se llame a {@link #ocultarCartasNoCoincidentes()}.</li>
     * </ol>
     *
     * @param indice posición de la carta en el tablero (de 0 a 15)
     * @return {@code true} solo si con esta selección se completó una pareja correcta
     * @throws IllegalArgumentException si el índice está fuera del tablero
     */
    public boolean procesarSeleccion(int indice) {
        Carta carta = tablero.obtenerCarta(indice);

        if (verificarEstadoPartida() != EstadoJuego.EN_CURSO) {
            return false;
        }
        if (hayCartasPorOcultar()) {
            return false;
        }
        if (carta.isEmparejada() || carta.isVolteada()) {
            return false;
        }

        carta.voltear();

        if (primeraCartaSeleccionada == null) {
            primeraCartaSeleccionada = carta;
            return false;
        }

        segundaCartaSeleccionada = carta;
        intentos++;

        if (primeraCartaSeleccionada.esParejaDe(segundaCartaSeleccionada)) {
            primeraCartaSeleccionada.marcarComoEmparejada();
            segundaCartaSeleccionada.marcarComoEmparejada();
            puntaje = puntaje + PUNTOS_POR_ACIERTO;
            limpiarSeleccion();
            return true;
        }

        fallos++;
        puntaje = puntaje - PENALIZACION_POR_FALLO;
        return false;
    }

    /**
     * Indica si hay dos cartas falladas que todavía están boca arriba
     * esperando a que pase el segundo para ocultarse.
     *
     * @return {@code true} si hay cartas pendientes por ocultar
     */
    public boolean hayCartasPorOcultar() {
        return segundaCartaSeleccionada != null;
    }

    /**
     * Pone boca abajo las dos cartas de un intento fallido y deja todo
     * listo para el siguiente intento. La interfaz debe llamar este método
     * cuando pase el segundo de espera.
     */
    public void ocultarCartasNoCoincidentes() {
        if (primeraCartaSeleccionada != null) {
            primeraCartaSeleccionada.ocultar();
        }
        if (segundaCartaSeleccionada != null) {
            segundaCartaSeleccionada.ocultar();
        }
        limpiarSeleccion();
    }

    /**
     * Resta un segundo al cronómetro. La interfaz debe llamarlo una vez por segundo.
     * <p>
     * Si la partida ya terminó (por victoria o derrota) el tiempo no cambia,
     * y nunca baja de cero.
     * </p>
     */
    public void descontarSegundo() {
        if (verificarEstadoPartida() == EstadoJuego.EN_CURSO && tiempoRestante > 0) {
            tiempoRestante--;
        }
    }

    /**
     * Revisa en qué estado está la partida.
     * <ul>
     *   <li>{@link EstadoJuego#VICTORIA}: ya no quedan parejas pendientes.</li>
     *   <li>{@link EstadoJuego#DERROTA}: el tiempo llegó a cero y aún faltan parejas.</li>
     *   <li>{@link EstadoJuego#EN_CURSO}: en cualquier otro caso.</li>
     * </ul>
     *
     * @return el estado actual de la partida
     */
    public EstadoJuego verificarEstadoPartida() {
        if (!tablero.quedanParesPendientes()) {
            return EstadoJuego.VICTORIA;
        }
        if (tiempoRestante <= 0) {
            return EstadoJuego.DERROTA;
        }
        return EstadoJuego.EN_CURSO;
    }

    /**
     * Calcula el puntaje final de la partida.
     * <p>
     * Si el jugador ganó, al puntaje se le suman 5 puntos por cada segundo
     * sobrante. Si perdió o la partida sigue en curso, no hay bonus.
     * </p>
     * <p>
     * Ejemplo: 8 aciertos (800) y 3 fallos (-30) con 40 segundos sobrantes (+200)
     * da un puntaje final de 970.
     * </p>
     *
     * @return el puntaje final
     */
    public int calcularPuntajeFinal() {
        if (verificarEstadoPartida() == EstadoJuego.VICTORIA) {
            return puntaje + (tiempoRestante * BONUS_POR_SEGUNDO);
        }
        return puntaje;
    }

    /**
     * Reinicia la partida: crea las cartas de nuevo, las mezcla y pone
     * puntaje, intentos y cronómetro en sus valores iniciales.
     * Lo usará el botón "Reiniciar Partida" de la interfaz.
     */
    public void reiniciar() {
        tablero.inicializarTablero();
        tablero.mezclarCartas();
        puntaje = 0;
        intentos = 0;
        fallos = 0;
        tiempoRestante = TIEMPO_LIMITE;
        limpiarSeleccion();
    }

    /**
     * Borra las cartas seleccionadas del intento actual para empezar uno nuevo.
     * Es privado porque solo lo usa internamente esta clase.
     */
    private void limpiarSeleccion() {
        primeraCartaSeleccionada = null;
        segundaCartaSeleccionada = null;
    }

    /**
     * Devuelve el tablero de la partida.
     *
     * @return el tablero con las cartas
     */
    public Tablero getTablero() {
        return tablero;
    }

    /**
     * Devuelve el puntaje acumulado (sin el bonus de tiempo).
     *
     * @return puntaje actual
     */
    public int getPuntaje() {
        return puntaje;
    }

    /**
     * Devuelve cuántos intentos ha hecho el jugador.
     *
     * @return número de intentos
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Devuelve cuántos intentos han sido fallidos.
     *
     * @return número de fallos
     */
    public int getFallos() {
        return fallos;
    }

    /**
     * Devuelve los segundos que le quedan al jugador.
     *
     * @return tiempo restante en segundos
     */
    public int getTiempoRestante() {
        return tiempoRestante;
    }

    /**
     * Devuelve la primera carta seleccionada en el intento actual.
     *
     * @return la primera carta, o {@code null} si no hay ninguna seleccionada
     */
    public Carta getPrimeraCartaSeleccionada() {
        return primeraCartaSeleccionada;
    }

    /**
     * Devuelve la segunda carta seleccionada en el intento actual.
     *
     * @return la segunda carta, o {@code null} si no hay ninguna seleccionada
     */
    public Carta getSegundaCartaSeleccionada() {
        return segundaCartaSeleccionada;
    }
}
