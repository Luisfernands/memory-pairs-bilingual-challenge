package memorypairs.interfaz;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import memorypairs.modelo.Carta;
import memorypairs.modelo.EstadoJuego;
import memorypairs.modelo.Partida;
import memorypairs.modelo.Tablero;

/**
 * Interfaz gráfica del juego Memory Pairs: Bilingual Challenge.
 */
public class MemoryPairsApp extends Application {

    private Partida partida;
    private final Button[] botones = new Button[Tablero.TOTAL_CARTAS];
    private final Label puntaje = new Label();
    private final Label tiempo = new Label();
    private final Label intentos = new Label();
    private final Label parejas = new Label();
    private final Label estado = new Label("Encuentra cada término y su traducción al inglés.");
    private final Button pausar = new Button("Pausar");
    private Timeline cronometro;
    private PauseTransition ocultacion;
    private boolean pausado;
    private boolean resultadoMostrado;

    @Override
    public void start(Stage escenario) {
        partida = new Partida();

        Label titulo = new Label("MEMORY PAIRS: BILINGUAL CHALLENGE");
        titulo.getStyleClass().add("titulo");
        HBox cabecera = new HBox(titulo);
        cabecera.getStyleClass().add("cabecera");

        HBox informacion = new HBox(35,
                dato("Puntaje", puntaje), dato("Tiempo", tiempo), dato("Intentos", intentos));
        informacion.setAlignment(Pos.CENTER_LEFT);
        informacion.getStyleClass().add("informacion");

        GridPane tablero = new GridPane();
        tablero.setAlignment(Pos.CENTER);
        tablero.setHgap(12);
        tablero.setVgap(12);
        for (int i = 0; i < botones.length; i++) {
            final int indice = i;
            Button carta = new Button("?");
            carta.setMinSize(130, 91);
            carta.setPrefSize(145, 100);
            carta.getStyleClass().add("carta");
            carta.setOnAction(evento -> seleccionar(indice));
            botones[i] = carta;
            tablero.add(carta, i % 4, i / 4);
        }

        Label tituloControl = new Label("PANEL DE CONTROL");
        tituloControl.getStyleClass().add("titulo-control");
        Label categoria = new Label("POO y software");
        categoria.getStyleClass().add("valor-lateral");
        parejas.getStyleClass().add("valor-lateral");

        Button reiniciar = new Button("Reiniciar partida");
        reiniciar.getStyleClass().add("boton-principal");
        reiniciar.setMaxWidth(Double.MAX_VALUE);
        reiniciar.setOnAction(evento -> reiniciar());

        pausar.getStyleClass().add("boton-secundario");
        pausar.setMaxWidth(Double.MAX_VALUE);
        pausar.setOnAction(evento -> alternarPausa());

        VBox lateral = new VBox(15, tituloControl, new Separator(),
                new Label("Categoría actual"), categoria,
                new Label("Pares completados"), parejas,
                new Separator(), reiniciar, pausar);
        lateral.getStyleClass().add("lateral");
        lateral.setPrefWidth(220);

        HBox centro = new HBox(24, tablero, lateral);
        centro.setAlignment(Pos.CENTER);
        centro.getStyleClass().add("centro");
        HBox.setHgrow(tablero, Priority.ALWAYS);

        estado.getStyleClass().add("estado");
        estado.setWrapText(true);
        HBox pie = new HBox(estado);
        pie.getStyleClass().add("pie");

        VBox contenido = new VBox(informacion, centro);
        VBox.setVgrow(centro, Priority.ALWAYS);
        BorderPane principal = new BorderPane();
        principal.setTop(cabecera);
        principal.setCenter(contenido);
        principal.setBottom(pie);
        StackPane marco = new StackPane(principal);
        marco.getStyleClass().add("marco");

        Scene escena = new Scene(marco, 955, 725);
        var css = getClass().getResource("/memorypairs/interfaz/estilos.css");
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        }
        escenario.setTitle("Memory Pairs: Bilingual Challenge");
        escenario.setScene(escena);
        escenario.setMinWidth(925);
        escenario.setMinHeight(700);
        escenario.show();

        cronometro = new Timeline(new KeyFrame(Duration.seconds(1), evento -> {
            if (pausado || resultadoMostrado) {
                return;
            }
            partida.descontarSegundo();
            actualizarPantalla();
            comprobarFin();
        }));
        cronometro.setCycleCount(Animation.INDEFINITE);
        cronometro.play();
        actualizarPantalla();
    }

    private VBox dato(String rotulo, Label valor) {
        Label etiqueta = new Label(rotulo);
        etiqueta.getStyleClass().add("rotulo-dato");
        valor.getStyleClass().add("valor-dato");
        return new VBox(5, etiqueta, valor);
    }

    private void seleccionar(int indice) {
        if (pausado || resultadoMostrado || partida.verificarEstadoPartida() != EstadoJuego.EN_CURSO) {
            return;
        }
        Carta carta = partida.getTablero().obtenerCarta(indice);
        if (carta.isVolteada() || carta.isEmparejada() || partida.hayCartasPorOcultar()) {
            return;
        }
        boolean acierto = partida.procesarSeleccion(indice);
        actualizarPantalla();
        if (acierto) {
            estado.setText("¡Pareja encontrada! (+100 puntos)");
            comprobarFin();
        } else if (partida.hayCartasPorOcultar()) {
            estado.setText("No coinciden. Memoriza las cartas: se ocultarán en un segundo. (−10 puntos)");
            ocultacion = new PauseTransition(Duration.seconds(1));
            ocultacion.setOnFinished(evento -> {
                if (!resultadoMostrado) {
                    partida.ocultarCartasNoCoincidentes();
                    actualizarPantalla();
                }
                ocultacion = null;
            });
            ocultacion.play();
        } else {
            estado.setText("Ahora selecciona una segunda carta.");
        }
    }

    private void actualizarPantalla() {
        puntaje.setText(partida.getPuntaje() + " pts");
        int segundos = partida.getTiempoRestante();
        tiempo.setText(String.format("%02d:%02d", segundos / 60, segundos % 60));
        intentos.setText(Integer.toString(partida.getIntentos()));
        parejas.setText(partida.getTablero().contarParesEncontrados() + " / 8");

        for (int i = 0; i < botones.length; i++) {
            Carta carta = partida.getTablero().obtenerCarta(i);
            Button boton = botones[i];
            boton.getStyleClass().removeAll("carta-descubierta", "carta-correcta", "carta-oculta");
            if (carta.isEmparejada()) {
                boton.setText(carta.getIdioma() + "\n" + carta.getTexto());
                boton.getStyleClass().add("carta-correcta");
            } else if (carta.isVolteada() && !pausado) {
                boton.setText(carta.getIdioma() + "\n" + carta.getTexto());
                boton.getStyleClass().add("carta-descubierta");
            } else {
                boton.setText(pausado ? "—" : "?");
                boton.getStyleClass().add("carta-oculta");
            }
            boton.setDisable(pausado || resultadoMostrado || carta.isEmparejada()
                    || (partida.hayCartasPorOcultar() && !carta.isEmparejada()));
        }
    }

    private void alternarPausa() {
        if (resultadoMostrado) {
            return;
        }
        pausado = !pausado;
        if (pausado) {
            cronometro.pause();
            if (ocultacion != null) ocultacion.pause();
            pausar.setText("Continuar");
            estado.setText("Partida en pausa. Presiona Continuar para reanudar.");
        } else {
            cronometro.play();
            if (ocultacion != null) ocultacion.play();
            pausar.setText("Pausar");
            estado.setText("¡Continúa buscando las parejas!");
        }
        actualizarPantalla();
    }

    private void reiniciar() {
        if (ocultacion != null) {
            ocultacion.stop();
            ocultacion = null;
        }
        partida.reiniciar();
        pausado = false;
        resultadoMostrado = false;
        pausar.setText("Pausar");
        pausar.setDisable(false);
        estado.setText("Partida nueva: encuentra las 8 parejas antes de que termine el tiempo.");
        if (cronometro != null) cronometro.play();
        actualizarPantalla();
    }

    private void comprobarFin() {
        if (resultadoMostrado) return;
        EstadoJuego resultado = partida.verificarEstadoPartida();
        if (resultado == EstadoJuego.EN_CURSO) return;
        resultadoMostrado = true;
        cronometro.stop();
        if (ocultacion != null) {
            ocultacion.stop();
            ocultacion = null;
        }
        pausar.setDisable(true);
        actualizarPantalla();
        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.setTitle("Resultado de la partida");
        aviso.setHeaderText(resultado == EstadoJuego.VICTORIA ? "¡Ganaste!" : "Tiempo agotado");
        aviso.setContentText((resultado == EstadoJuego.VICTORIA
                ? "Encontraste las 8 parejas.\n" : "No alcanzaste a completar las 8 parejas.\n")
                + "Puntaje final: " + partida.calcularPuntajeFinal() + " puntos\n"
                + "Intentos: " + partida.getIntentos() + "\n"
                + "Parejas encontradas: " + partida.getTablero().contarParesEncontrados() + " / 8\n\n"
                + "Puedes pulsar Reiniciar partida para jugar otra vez.");
        estado.setText(resultado == EstadoJuego.VICTORIA ? "¡Victoria! Puntaje final: "
                + partida.calcularPuntajeFinal() : "Se agotó el tiempo. Reinicia para intentarlo nuevamente.");
        aviso.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
