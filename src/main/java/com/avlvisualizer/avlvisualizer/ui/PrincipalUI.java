package com.avlvisualizer.avlvisualizer.ui;

import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;

public class PrincipalUI {

    public BorderPane root;
    private PanelControles panelControles;
    private PanelVisualizacion panelVisualizacion;
    private ArbolAVL arbol;
    private ListView<String> listaHistorial;
    private Label labelNodos;
    private Label labelAltura;
    private Label labelEstado;

    public PrincipalUI() {
        this.arbol = new ArbolAVL();
    }

    public BorderPane crearUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2d2d2d;");

        root.setLeft(crearPanelIzquierdo());
        root.setCenter(crearPanelCentral());
        root.setRight(crearPanelDerecho());

        return root;
    }

    // ============ PANEL IZQUIERDO ============
    private VBox crearPanelIzquierdo() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #252526; -fx-border-color: #007ACC; -fx-border-width: 0 2 0 0;");
        panel.setPrefWidth(280);
        panel.setMinWidth(280);
        panel.setMaxWidth(280);

        panelControles = new PanelControles(arbol, this);
        panel.getChildren().add(panelControles.crearControles());

        return panel;
    }

    // ============ PANEL CENTRAL ============
    private VBox crearPanelCentral() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #2d2d2d;");

        HBox barra = new HBox(20);
        barra.setPadding(new Insets(12, 15, 12, 15));
        barra.setStyle("-fx-background-color: #252526; -fx-border-color: #444; -fx-border-width: 1;");
        barra.setAlignment(Pos.CENTER_LEFT);

        labelNodos = new Label("NODOS: 0");
        labelNodos.setStyle("-fx-text-fill: #007ACC; -fx-font-size: 12;");

        labelAltura = new Label("ALTURA: 0");
        labelAltura.setStyle("-fx-text-fill: #007ACC; -fx-font-size: 12;");

        labelEstado = new Label("ESTADO: Vacío");
        labelEstado.setStyle("-fx-text-fill: #51cf66; -fx-font-size: 12;");

        Label info = new Label("💡 Click derecho en nodos | Hover = info");
        info.setStyle("-fx-text-fill: #888; -fx-font-size: 11;");

        barra.getChildren().addAll(labelNodos, labelAltura, labelEstado, new Label("  "), info);
        HBox.setHgrow(info, Priority.ALWAYS);

        panelVisualizacion = new PanelVisualizacion(arbol, this);
        javafx.scene.layout.Pane canvasPane = panelVisualizacion.crearPanel();

        panel.getChildren().addAll(barra, canvasPane);
        VBox.setVgrow(canvasPane, Priority.ALWAYS);

        return panel;
    }

    // ============ PANEL DERECHO (MÁS PEQUEÑO) ============
    private VBox crearPanelDerecho() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #252526; -fx-border-color: #007ACC; -fx-border-width: 0 0 0 2;");
        panel.setPrefWidth(180);  // ← REDUCIDO de 280 a 180
        panel.setMinWidth(180);
        panel.setMaxWidth(180);

        Label titulo = new Label("📜 HISTORIAL");
        titulo.setStyle("-fx-font-size: 12; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox botones = new HBox(3);  // ← GAP reducido de 5 a 3
        botones.setAlignment(Pos.CENTER);

        Button btnInicio = new Button("⏮️");
        Button btnAtras = new Button("⬅️");
        Button btnAdelante = new Button("➡️");
        Button btnFinal = new Button("⏭️");

        for (Button btn : new Button[]{btnInicio, btnAtras, btnAdelante, btnFinal}) {
            btn.setPrefWidth(35);  // ← REDUCIDO de 55 a 35
            btn.setStyle("-fx-font-size: 10;");
        }

        botones.getChildren().addAll(btnInicio, btnAtras, btnAdelante, btnFinal);

        listaHistorial = new ListView<>();
        listaHistorial.setStyle("-fx-control-inner-background: #1e1e1e; -fx-text-fill: #cccccc; -fx-font-size: 10;");
        listaHistorial.getItems().add("(sin operaciones)");

        panel.getChildren().addAll(titulo, botones, listaHistorial);
        VBox.setVgrow(listaHistorial, Priority.ALWAYS);

        return panel;
    }

    // ============ GETTERS ============

    public ArbolAVL getArbol() {
        return arbol;
    }

    public PanelVisualizacion getPanelVisualizacion() {
        return panelVisualizacion;
    }

    public PanelControles getPanelControles() {
        return panelControles;
    }

    public ListView<String> getListaHistorial() {
        return listaHistorial;
    }

    public void actualizarUI() {
        if (panelVisualizacion != null) {
            panelVisualizacion.redibujar();
        }
    }

    public Label getLabelNodos() {
        return labelNodos;
    }

    public Label getLabelAltura() {
        return labelAltura;
    }

    public Label getLabelEstado() {
        return labelEstado;
    }
}