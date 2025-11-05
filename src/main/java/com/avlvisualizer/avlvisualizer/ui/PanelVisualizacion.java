package com.avlvisualizer.avlvisualizer.ui;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.animation.AnimationTimer;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import com.avlvisualizer.avlvisualizer.animaciones.AnimadorNodos;
import java.util.*;

/**
 * PanelVisualizacion MEJORADO:
 * - Mejor espaciado entre nodos (sin solapamiento)
 * - Eliminación visual correcta
 * - Animaciones suaves
 * - Slider invertido corregido
 */
public class PanelVisualizacion {
    private ArbolAVL arbol;
    private PrincipalUI principal;
    private Pane pane;
    private AnimadorNodos animador;
    private Map<NodoAVL, Circle> circulos;
    private Map<NodoAVL, Text> textos;
    private Map<NodoAVL, Text> balanceTextos;
    private Map<NodoAVL, Double> currentX;
    private Map<NodoAVL, Double> currentY;
    private Map<NodoAVL, Double> targetX;
    private Map<NodoAVL, Double> targetY;
    private Map<NodoAVL, Double> currentOpacity;

    private static final double RADIO = 25;
    private static final double ESPACIO_Y = 100;
    private boolean animacionEnCurso = false;
    private Set<NodoAVL> nodosEliminando = new HashSet<>();

    public PanelVisualizacion(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
        this.animador = new AnimadorNodos(arbol);
        this.circulos = new HashMap<>();
        this.textos = new HashMap<>();
        this.balanceTextos = new HashMap<>();
        this.currentX = new HashMap<>();
        this.currentY = new HashMap<>();
        this.targetX = new HashMap<>();
        this.targetY = new HashMap<>();
        this.currentOpacity = new HashMap<>();
    }

    public Pane crearPanel() {
        pane = new Pane();
        pane.setStyle("-fx-background-color: #1a1a2e;");
        pane.setPrefHeight(700);
        pane.setMinHeight(600);

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                redibujar();
            }
        };
        timer.start();

        return pane;
    }

    public void redibujar() {
        if (pane.getWidth() == 0 || pane.getHeight() == 0) return;

        actualizarContadores();

        if (arbol.estaVacio()) {
            if (!pane.getChildren().isEmpty()) return;
            pane.getChildren().clear();
            limpiarMapas();
            Label msg = new Label("Árbol vacío - Inserta valores");
            msg.setStyle("-fx-text-fill: #666; -fx-font-size: 18;");
            msg.setLayoutX(pane.getWidth() / 2 - 150);
            msg.setLayoutY(pane.getHeight() / 2 - 20);
            pane.getChildren().add(msg);
            return;
        }

        if (circulos.isEmpty()) {
            inicializarArbol();
        } else {
            pane.getChildren().clear();
            int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
            double offsetBase = calcularOffsetOptimo(altura);
            dibujarRamas(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);
            actualizarPosicionesVisuales();

            for (NodoAVL nodo : circulos.keySet()) {
                Circle circulo = circulos.get(nodo);
                Text texto = textos.get(nodo);
                Text textoBalance = balanceTextos.get(nodo);
                if (circulo != null && texto != null && textoBalance != null) {
                    pane.getChildren().addAll(circulo, texto, textoBalance);
                }
            }
        }
    }

    // ============ CÁLCULO ÓPTIMO DE POSICIONES ============
    private double calcularOffsetOptimo(int altura) {
        double ancho = pane.getWidth();
        // Mayor espaciado: reduce solapamiento
        double offsetBase = Math.min(ancho / Math.pow(2, altura + 2.0), 280);
        return Math.max(offsetBase, 120);
    }

    private void inicializarArbol() {
        pane.getChildren().clear();
        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        double offsetBase = calcularOffsetOptimo(altura);

        calcularPosiciones(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);

        for (NodoAVL nodo : targetX.keySet()) {
            currentX.put(nodo, targetX.get(nodo));
            currentY.put(nodo, targetY.get(nodo));
            currentOpacity.put(nodo, 1.0);
        }

        dibujarRamas(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);
        crearNodos(arbol.raiz);
    }

    // ============ CÁLCULO DE POSICIONES (Mejorado) ============
    private void calcularPosiciones(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;

        targetX.put(nodo, x);
        targetY.put(nodo, y);

        if (nodo.izquierdo != null) {
            calcularPosiciones(nodo.izquierdo, x - offset, y + ESPACIO_Y, offset / 2.2);
        }
        if (nodo.derecho != null) {
            calcularPosiciones(nodo.derecho, x + offset, y + ESPACIO_Y, offset / 2.2);
        }
    }

    private void crearNodos(NodoAVL nodo) {
        if (nodo == null) return;

        crearNodos(nodo.izquierdo);
        crearNodos(nodo.derecho);

        double x = currentX.getOrDefault(nodo, 50.0);
        double y = currentY.getOrDefault(nodo, 50.0);
        double opacity = currentOpacity.getOrDefault(nodo, 1.0);

        Color color = obtenerColorNodo(nodo);
        Circle circulo = new Circle(x, y, RADIO);
        circulo.setFill(color);
        circulo.setStroke(Color.web("#FFFFFF"));
        circulo.setStrokeWidth(2);
        circulo.setOpacity(opacity);

        Text texto = new Text(String.valueOf(nodo.valor));
        texto.setFont(new Font("Arial", 18));
        texto.setFill(Color.BLACK);
        texto.setTextAlignment(TextAlignment.CENTER);
        texto.setLayoutX(x - 8);
        texto.setLayoutY(y + 7);
        texto.setOpacity(opacity);

        int balanceFactor = nodo.obtenerBalanceFactor();
        Text textoBalance = new Text(String.valueOf(balanceFactor));
        textoBalance.setFont(new Font("Arial", 12));
        textoBalance.setFill(Color.web("#FFD700"));
        textoBalance.setTextAlignment(TextAlignment.CENTER);
        textoBalance.setLayoutX(x - 6);
        textoBalance.setLayoutY(y - 35);
        textoBalance.setOpacity(opacity);

        pane.getChildren().addAll(circulo, texto, textoBalance);
        circulos.put(nodo, circulo);
        textos.put(nodo, texto);
        balanceTextos.put(nodo, textoBalance);

        configurarEventosNodo(circulo, nodo);
    }

    private void dibujarRamas(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;

        if (nodo.izquierdo != null) {
            double xIzq = currentX.getOrDefault(nodo.izquierdo, targetX.getOrDefault(nodo.izquierdo, x - offset));
            double yIzq = currentY.getOrDefault(nodo.izquierdo, targetY.getOrDefault(nodo.izquierdo, y + ESPACIO_Y));

            Line linea = new Line(x, y, xIzq, yIzq);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            pane.getChildren().add(0, linea);

            dibujarRamas(nodo.izquierdo, xIzq, yIzq, offset / 2.2);
        }

        if (nodo.derecho != null) {
            double xDer = currentX.getOrDefault(nodo.derecho, targetX.getOrDefault(nodo.derecho, x + offset));
            double yDer = currentY.getOrDefault(nodo.derecho, targetY.getOrDefault(nodo.derecho, y + ESPACIO_Y));

            Line linea = new Line(x, y, xDer, yDer);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            pane.getChildren().add(0, linea);

            dibujarRamas(nodo.derecho, xDer, yDer, offset / 2.2);
        }
    }

    private void actualizarPosicionesVisuales() {
        List<NodoAVL> nodosAEliminar = new ArrayList<>(nodosEliminando);

        for (NodoAVL nodo : circulos.keySet()) {
            Circle circulo = circulos.get(nodo);
            Text texto = textos.get(nodo);
            Text textoBalance = balanceTextos.get(nodo);

            if (circulo == null) continue;

            double x = currentX.getOrDefault(nodo, 50.0);
            double y = currentY.getOrDefault(nodo, 50.0);
            double opacity = currentOpacity.getOrDefault(nodo, 1.0);

            circulo.setCenterX(x);
            circulo.setCenterY(y);
            circulo.setOpacity(opacity);

            if (texto != null) {
                // ============ ANIMACIÓN SUAVE DE REEMPLAZO ============
                if (nodo.estaReemplazando) {
                    // Animar progresivamente el cambio de valor
                    nodo.progreso += 0.08;  // Velocidad de transición
                    if (nodo.progreso > 1.0) {
                        nodo.progreso = 1.0;
                        nodo.estaReemplazando = false;
                    }

                    // El valor ya cambió en ArbolAVL, aquí solo mostramos la transición de color
                    Color colorTransicion = Color.web("#FFA500");  // Naranja durante transición
                    texto.setFill(colorTransicion);
                } else {
                    texto.setFill(Color.BLACK);
                }

                texto.setText(String.valueOf(nodo.valor));
                texto.setLayoutX(x - 8);
                texto.setLayoutY(y + 7);
                texto.setOpacity(opacity);
            }

            if (textoBalance != null) {
                int balance = nodo.obtenerBalanceFactor();
                textoBalance.setText(String.valueOf(balance));
                textoBalance.setLayoutX(x - 6);
                textoBalance.setLayoutY(y - 35);
                textoBalance.setOpacity(opacity);
            }

            Color color = obtenerColorNodo(nodo);
            circulo.setFill(color);

            // Si está en eliminando, animar fade out
            if (nodosEliminando.contains(nodo)) {
                double opacidadActual = currentOpacity.getOrDefault(nodo, 1.0);
                if (opacidadActual > 0) {
                    currentOpacity.put(nodo, opacidadActual - 0.05);
                } else {
                    nodosAEliminar.remove(nodo);
                }
            }
        }

        // Limpiar nodos completamente desvanecidos
        for (NodoAVL nodo : nodosAEliminar) {
            if (currentOpacity.getOrDefault(nodo, 1.0) <= 0) {
                Circle c = circulos.remove(nodo);
                Text t = textos.remove(nodo);
                Text tb = balanceTextos.remove(nodo);
                if (c != null) pane.getChildren().remove(c);
                if (t != null) pane.getChildren().remove(t);
                if (tb != null) pane.getChildren().remove(tb);
                nodosEliminando.remove(nodo);
            }
        }
    }

    public void animarCambios(long duracionMs) {
        if (animacionEnCurso) return;
        animacionEnCurso = true;

        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        double offsetBase = calcularOffsetOptimo(altura);

        targetX.clear();
        targetY.clear();
        calcularPosiciones(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);

        final Map<NodoAVL, Double> startX = new HashMap<>(currentX);
        final Map<NodoAVL, Double> startY = new HashMap<>(currentY);
        final Map<NodoAVL, Double> startOpacity = new HashMap<>(currentOpacity);

        for (NodoAVL nodo : targetX.keySet()) {
            if (!startX.containsKey(nodo)) {
                startX.put(nodo, 50.0);
                startY.put(nodo, 50.0);
                startOpacity.put(nodo, 0.0);
                currentX.put(nodo, 50.0);
                currentY.put(nodo, 50.0);
                currentOpacity.put(nodo, 0.0);
            }
        }

        for (NodoAVL nodo : targetX.keySet()) {
            if (!circulos.containsKey(nodo)) {
                crearNodos(nodo);
            }
        }

        long startTime = System.currentTimeMillis();
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed >= duracionMs) {
                    for (NodoAVL nodo : targetX.keySet()) {
                        currentX.put(nodo, targetX.get(nodo));
                        currentY.put(nodo, targetY.get(nodo));
                        currentOpacity.put(nodo, 1.0);
                    }
                    redibujar();
                    animacionEnCurso = false;
                    this.stop();
                    return;
                }

                double progress = (double) elapsed / duracionMs;
                progress = 1 - Math.pow(1 - progress, 3);

                for (NodoAVL nodo : targetX.keySet()) {
                    double sx = startX.getOrDefault(nodo, 50.0);
                    double sy = startY.getOrDefault(nodo, 50.0);
                    double sOpacity = startOpacity.getOrDefault(nodo, 0.0);

                    double tx = targetX.get(nodo);
                    double ty = targetY.get(nodo);
                    double tOpacity = 1.0;

                    currentX.put(nodo, lerp(sx, tx, progress));
                    currentY.put(nodo, lerp(sy, ty, progress));
                    currentOpacity.put(nodo, lerp(sOpacity, tOpacity, progress));
                }
            }
        };
        timer.start();
    }

    private double lerp(double start, double end, double t) {
        return start + (end - start) * t;
    }

    // ============ ELIMINACIÓN VISUAL ============
    public void marcarNodoParaEliminar(NodoAVL nodo) {
        if (nodo != null) {
            nodo.colorVisualizacion = "eliminando";
            nodosEliminando.add(nodo);
            currentOpacity.put(nodo, 1.0);
        }
    }

    // ============ COLOR DE NODOS ============
    private Color obtenerColorNodo(NodoAVL nodo) {
        Color color = Color.web("#FFFF00");

        if (nodo.colorVisualizacion != null) {
            if (nodo.colorVisualizacion.equals("eliminando")) {
                return Color.web("#FF0000");
            }
            switch (nodo.colorVisualizacion) {
                case "busqueda-color1": color = Color.web("#ff6b6b"); break;
                case "busqueda-color2": color = Color.web("#51cf66"); break;
                case "busqueda-color3": color = Color.web("#ffd43b"); break;
                case "busqueda-color4": color = Color.web("#a78bfa"); break;
            }
        }
        return color;
    }

    private void actualizarContadores() {
        if (arbol.estaVacio()) {
            principal.getPanelControles().actualizarContador(0, 0, "Vacío");
            return;
        }

        int cantNodos = arbol.obtenerTodosNodos().size();
        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        String estado = "Balanceado";

        principal.getPanelControles().actualizarContador(cantNodos, altura, estado);
    }

    private void configurarEventosNodo(Circle circulo, NodoAVL nodo) {
        // ============ TOOLTIP (Info al pasar ratón) ============
        Tooltip tooltip = new Tooltip();
        tooltip.setStyle("-fx-font-size: 11; -fx-text-fill: #000; -fx-background-color: #FFFF00; -fx-border-color: #FFD700; -fx-border-width: 1;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        tooltip.setHideDelay(javafx.util.Duration.millis(0));

        circulo.setOnMouseEntered(event -> {
            tooltip.setText(generarInfoTooltip(nodo));
            Tooltip.install(circulo, tooltip);
            tooltip.show(circulo, event.getScreenX() + 10, event.getScreenY() + 10);
        });

        circulo.setOnMouseExited(event -> {
            tooltip.hide();
        });

        circulo.setOnMouseMoved(event -> {
            if (tooltip.isShowing()) {
                tooltip.setX(event.getScreenX() + 10);
                tooltip.setY(event.getScreenY() + 10);
            }
        });

        // ============ CLICK DERECHO (Eliminar nodo) ============
        circulo.setOnMouseClicked(event -> {
            if (event.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                event.consume();
                mostrarMenuContextual(circulo, nodo, event);
            }
        });
    }

    private void mostrarMenuContextual(Circle circulo, NodoAVL nodo, javafx.scene.input.MouseEvent event) {
        javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu();

        javafx.scene.control.MenuItem eliminar = new javafx.scene.control.MenuItem("🗑️ Eliminar");
        eliminar.setStyle("-fx-font-size: 12;");
        eliminar.setOnAction(e -> {
            if (principal.getPanelControles() != null) {
                // Usar el nuevo método público
                principal.getPanelControles().eliminarNodoPorValor(nodo.valor);
            }
        });

        javafx.scene.control.MenuItem info = new javafx.scene.control.MenuItem("ℹ️ Info");
        info.setStyle("-fx-font-size: 12;");
        info.setOnAction(e -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Información del Nodo");
            alert.setHeaderText("Nodo: " + nodo.valor);
            alert.setContentText(generarInfoTooltip(nodo).replace("\n", "\n"));
            alert.showAndWait();
        });

        menu.getItems().addAll(eliminar, info);
        menu.show(circulo, event.getScreenX(), event.getScreenY());
    }

    private String generarInfoTooltip(NodoAVL nodo) {
        return "Valor: " + nodo.valor + "\nAltura: " + nodo.altura +
                "\nBalance Factor: " + nodo.obtenerBalanceFactor();
    }

    public void guardarEstadoActual() {
        if (animador != null) {
            animador.guardarEstado("Op", "");
        }
    }

    /**
     * Recalcula todas las posiciones y redibuja el árbol completamente
     * Útil después de eliminaciones importantes (como la raíz)
     */
    public void recalcularYRedibujar() {
        if (arbol.estaVacio()) {
            pane.getChildren().clear();
            limpiarMapas();
            return;
        }

        // CRÍTICO: Limpiar COMPLETAMENTE todos los mapas y tooltips
        for (Circle circulo : circulos.values()) {
            if (circulo != null) {
                Tooltip.uninstall(circulo, new Tooltip());
            }
        }

        circulos.clear();
        textos.clear();
        balanceTextos.clear();
        currentX.clear();
        currentY.clear();
        targetX.clear();
        targetY.clear();
        currentOpacity.clear();
        nodosEliminando.clear();

        pane.getChildren().clear();

        // Reinicializar el árbol
        inicializarArbol();

        // Animar los cambios suavemente
        animarCambios(600);
    }

    public AnimadorNodos getAnimador() {
        return animador;
    }

    private void limpiarMapas() {
        circulos.clear();
        textos.clear();
        balanceTextos.clear();
        currentX.clear();
        currentY.clear();
        targetX.clear();
        targetY.clear();
        currentOpacity.clear();
        nodosEliminando.clear();
    }
}