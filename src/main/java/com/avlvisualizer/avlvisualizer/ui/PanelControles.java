package com.avlvisualizer.avlvisualizer.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.concurrent.Task;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import java.util.List;

/**
 * PanelControles CORREGIDO:
 * - Slider correcto (lento a la izquierda, rápido a la derecha)
 * - Eliminación visual correcta
 * - Mejor manejo de animaciones
 */
public class PanelControles {
    private ArbolAVL arbol;
    private PrincipalUI principal;

    private TextField inputInsertar;
    private TextField inputEliminar;
    private TextField inputBuscar;
    private Label labelOperaciones;
    private Slider sliderVelocidad;
    private Label labelVelocidad;
    private long duracionAnimacion = 800; // Default

    private boolean operacionEnProgreso = false;

    public PanelControles(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
    }

    public VBox crearControles() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(0));
        vbox.setStyle("-fx-background-color: #252526;");

        Label titulo = new Label("⚙️ CONTROLES");
        titulo.setStyle("-fx-font-size: 13; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-text-fill: #444;");

        VBox grupoInsertar = crearGrupoInsertar();
        VBox grupoEliminar = crearGrupoEliminar();
        VBox grupoBuscar = crearGrupoBuscar();

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-text-fill: #444;");

        VBox grupoVelocidad = crearGrupoVelocidad();

        Separator sep3 = new Separator();
        sep3.setStyle("-fx-text-fill: #444;");

        Button btnLimpiar = new Button("🗑️ LIMPIAR ÁRBOL");
        btnLimpiar.setPrefHeight(35);
        btnLimpiar.setStyle("-fx-font-size: 11; -fx-background-color: #6a9955; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLimpiar.setOnAction(e -> limpiarArbol());

        Label labelOps = new Label("OPERACIONES:");
        labelOps.setStyle("-fx-font-size: 11; -fx-text-fill: #888;");

        labelOperaciones = new Label("0");
        labelOperaciones.setStyle("-fx-font-size: 16; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox hboxOps = new HBox(5);
        hboxOps.getChildren().addAll(labelOps, labelOperaciones);

        vbox.getChildren().addAll(
                titulo,
                sep1,
                grupoInsertar,
                grupoEliminar,
                grupoBuscar,
                sep2,
                grupoVelocidad,
                sep3,
                btnLimpiar,
                hboxOps
        );

        return vbox;
    }

    // ============ SLIDER VELOCIDAD - ETIQUETAS CORREGIDAS ============
    private VBox crearGrupoVelocidad() {
        VBox grupo = new VBox(6);

        Label label = new Label("⚡ Velocidad de Animación");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        // 200 a 2000ms (izq = rápido, der = lento)
        sliderVelocidad = new Slider(200, 2000, 800);
        sliderVelocidad.setStyle("-fx-font-size: 11;");
        sliderVelocidad.setShowTickLabels(false);
        sliderVelocidad.setShowTickMarks(false);

        sliderVelocidad.valueProperty().addListener((obs, oldVal, newVal) -> {
            duracionAnimacion = newVal.longValue();
            labelVelocidad.setText(duracionAnimacion + "ms");
        });

        HBox hboxSlider = new HBox(10);
        hboxSlider.setAlignment(Pos.CENTER);

        Label labelRapido = new Label("Rápido");
        labelRapido.setStyle("-fx-font-size: 9; -fx-text-fill: #888;");

        labelVelocidad = new Label("800ms");
        labelVelocidad.setStyle("-fx-font-size: 11; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        Label labelLento = new Label("Lento");
        labelLento.setStyle("-fx-font-size: 9; -fx-text-fill: #888;");

        hboxSlider.getChildren().addAll(labelRapido, sliderVelocidad, labelVelocidad, labelLento);
        HBox.setHgrow(sliderVelocidad, Priority.ALWAYS);

        grupo.getChildren().addAll(label, hboxSlider);
        return grupo;
    }

    private VBox crearGrupoInsertar() {
        VBox grupo = new VBox(6);

        Label label = new Label("📥 Insertar (ej: 5,10,15)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputInsertar = new TextField();
        inputInsertar.setPromptText("Valores separados por coma");
        inputInsertar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnInsertar = new Button("Insertar");
        btnInsertar.setPrefHeight(30);
        btnInsertar.setStyle("-fx-font-size: 11; -fx-background-color: #007ACC; -fx-text-fill: white; -fx-font-weight: bold;");
        btnInsertar.setOnAction(e -> insertarValores());

        grupo.getChildren().addAll(label, inputInsertar, btnInsertar);
        return grupo;
    }

    private VBox crearGrupoEliminar() {
        VBox grupo = new VBox(6);

        Label label = new Label("🗑️ Eliminar (ej: 10,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputEliminar = new TextField();
        inputEliminar.setPromptText("Valores a eliminar");
        inputEliminar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setPrefHeight(30);
        btnEliminar.setStyle("-fx-font-size: 11; -fx-background-color: #f44747; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarValores());

        grupo.getChildren().addAll(label, inputEliminar, btnEliminar);
        return grupo;
    }

    private VBox crearGrupoBuscar() {
        VBox grupo = new VBox(6);

        Label label = new Label("🔍 Buscar (ej: 5,15,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputBuscar = new TextField();
        inputBuscar.setPromptText("Valores a buscar");
        inputBuscar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnBuscar = new Button("Buscar");
        btnBuscar.setPrefHeight(30);
        btnBuscar.setStyle("-fx-font-size: 11; -fx-background-color: #dcdcaa; -fx-text-fill: #1e1e1e; -fx-font-weight: bold;");
        btnBuscar.setOnAction(e -> buscarValores());

        grupo.getChildren().addAll(label, inputBuscar, btnBuscar);
        return grupo;
    }

    // ============ INSERCIÓN PASO A PASO ============
    private void insertarValores() {
        String input = inputInsertar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }

        if (operacionEnProgreso) {
            mostrarAlerta("Aviso", "Espera a que termine la operación anterior", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            inputInsertar.clear();
            iniciarInsertacionPasoAPaso(valores);

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    private void iniciarInsertacionPasoAPaso(int[] valores) {
        operacionEnProgreso = true;

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                for (int i = 0; i < valores.length; i++) {
                    final int valor = valores[i];
                    final int numeroInserccion = i + 1;
                    final int totalInserciones = valores.length;

                    if (arbol.buscar(valor) != null) {
                        System.out.println("Valor " + valor + " ya existe, saltando...");
                        continue;
                    }

                    javafx.application.Platform.runLater(() -> {
                        arbol.insertar(valor);
                        actualizarUI();
                        System.out.println("Insertado nodo " + numeroInserccion + " de " + totalInserciones + ": " + valor);
                    });

                    Thread.sleep(duracionAnimacion + 200);
                }

                javafx.application.Platform.runLater(() -> {
                    operacionEnProgreso = false;
                    mostrarAlerta("Éxito", "Inserción completada", Alert.AlertType.INFORMATION);
                });

                return null;
            }
        };

        new Thread(task).setDaemon(true);
        new Thread(task).start();
    }

    // ============ ELIMINACIÓN PASO A PASO - CORREGIDA ============
    public void eliminarValores() {  // ← AHORA ES PUBLIC
        String input = inputEliminar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }

        if (operacionEnProgreso) {
            mostrarAlerta("Aviso", "Espera a que termine la operación anterior", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // Verificar que todos existan
            for (int valor : valores) {
                if (arbol.buscar(valor) == null) {
                    mostrarAlerta("Error", "Valor " + valor + " no existe", Alert.AlertType.ERROR);
                    return;
                }
            }

            inputEliminar.clear();
            iniciarEliminacionPasoAPaso(valores);

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    private void iniciarEliminacionPasoAPaso(int[] valores) {
        operacionEnProgreso = true;

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                for (int i = 0; i < valores.length; i++) {
                    final int valor = valores[i];
                    final int numeroEliminacion = i + 1;
                    final int totalEliminaciones = valores.length;

                    javafx.application.Platform.runLater(() -> {
                        // 1. Encontrar y marcar nodo
                        NodoAVL nodo = arbol.buscar(valor);
                        if (nodo != null) {
                            nodo.colorVisualizacion = "eliminando";
                            // Marcar para eliminar visualmente
                            if (principal.getPanelVisualizacion() != null) {
                                principal.getPanelVisualizacion().marcarNodoParaEliminar(nodo);
                            }
                        }
                        actualizarUI();
                        System.out.println("Nodo " + valor + " marcado para eliminar");
                    });

                    Thread.sleep(duracionAnimacion / 2);

                    javafx.application.Platform.runLater(() -> {
                        // 2. Eliminar del árbol
                        arbol.eliminar(valor);

                        // 3. IMPORTANTE: Limpiar colorVisualizacion de TODOS los nodos
                        List<NodoAVL> todosNodos = arbol.obtenerTodosNodos();
                        for (NodoAVL n : todosNodos) {
                            n.colorVisualizacion = null;
                        }

                        // 4. Recalcular y redibujar TODO
                        if (principal.getPanelVisualizacion() != null) {
                            principal.getPanelVisualizacion().recalcularYRedibujar();
                        }

                        actualizarUI();
                        System.out.println("Eliminado nodo " + numeroEliminacion + " de " + totalEliminaciones + ": " + valor);
                    });

                    Thread.sleep(duracionAnimacion + 200);
                }

                javafx.application.Platform.runLater(() -> {
                    operacionEnProgreso = false;
                    mostrarAlerta("Éxito", "Eliminación completada", Alert.AlertType.INFORMATION);
                });

                return null;
            }
        };

        new Thread(task).setDaemon(true);
        new Thread(task).start();
    }

    private void buscarValores() {
        String input = inputBuscar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Aviso", "Por favor ingresa valores a buscar", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            List<Integer> encontrados = arbol.buscarMultiples(valores);

            String[] colores = {"busqueda-color1", "busqueda-color2", "busqueda-color3", "busqueda-color4"};

            List<NodoAVL> todosNodos = arbol.obtenerTodosNodos();
            for (int i = 0; i < encontrados.size(); i++) {
                int valorBuscado = encontrados.get(i);
                String color = colores[i % colores.length];

                for (NodoAVL nodo : todosNodos) {
                    if (nodo.valor == valorBuscado) {
                        nodo.colorVisualizacion = color;
                    }
                }
            }

            String mensaje = "Encontrados " + encontrados.size() + " de " + valores.length + " valores";
            mostrarAlerta("Búsqueda", mensaje, Alert.AlertType.INFORMATION);

            inputBuscar.clear();
            actualizarUI();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    private void limpiarArbol() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText("¿Deseas limpiar el árbol?");
        confirmacion.setContentText("Se eliminarán todos los nodos.");

        if (confirmacion.showAndWait().isPresent() &&
                confirmacion.getResult() == ButtonType.OK) {

            arbol.limpiar();
            limpiarInputs();

            if (principal.getListaHistorial() != null) {
                principal.getListaHistorial().getItems().clear();
                principal.getListaHistorial().getItems().add("(sin operaciones)");
            }

            actualizarUI();
            mostrarAlerta("Éxito", "Árbol limpiado", Alert.AlertType.INFORMATION);
        }
    }

    private void actualizarUI() {
        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().redibujar();
        }

        actualizarContadorOperaciones();

        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().clear();
            java.util.List<String> ops = arbol.obtenerOperaciones();
            for (String op : ops) {
                principal.getListaHistorial().getItems().add(op);
            }
        }

        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().guardarEstadoActual();
        }

        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().animarCambios(duracionAnimacion);
        }
    }

    private void actualizarContadorOperaciones() {
        int totalOps = arbol.obtenerOperaciones().size();
        labelOperaciones.setText(String.valueOf(totalOps));
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private int[] parsearValores(String input) {
        String[] partes = input.split(",");
        int[] valores = new int[partes.length];

        for (int i = 0; i < partes.length; i++) {
            valores[i] = Integer.parseInt(partes[i].trim());
        }

        return valores;
    }

    private void limpiarInputs() {
        inputInsertar.clear();
        inputEliminar.clear();
        inputBuscar.clear();
    }

    public void actualizarContador(int nodos, int altura, String estado) {
        if (principal.getLabelNodos() != null) {
            principal.getLabelNodos().setText("NODOS: " + nodos);
        }
        if (principal.getLabelAltura() != null) {
            principal.getLabelAltura().setText("ALTURA: " + altura);
        }
        if (principal.getLabelEstado() != null) {
            principal.getLabelEstado().setText("ESTADO: " + estado);
        }
    }

    public void registrarOperacion(String operacion) {
        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().add(operacion);
        }
    }

    /**
     * Elimina un nodo específico por su valor
     * Se usa desde el click derecho en PanelVisualizacion
     */
    public void eliminarNodoPorValor(int valor) {
        if (operacionEnProgreso) {
            mostrarAlerta("Aviso", "Espera a que termine la operación anterior", Alert.AlertType.WARNING);
            return;
        }

        NodoAVL nodo = arbol.buscar(valor);
        if (nodo == null) {
            mostrarAlerta("Error", "Nodo no encontrado", Alert.AlertType.ERROR);
            return;
        }

        inputEliminar.setText(String.valueOf(valor));
        eliminarValores();
    }
}