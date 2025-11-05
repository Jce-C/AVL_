package com.avlvisualizer.avlvisualizer;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import com.avlvisualizer.avlvisualizer.ui.PrincipalUI;

/**
 * Clase Main: Punto de entrada de la aplicación JavaFX
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            // Crear la interfaz principal
            PrincipalUI principalUI = new PrincipalUI();
            BorderPane root = principalUI.crearUI();

            // Crear la escena
            Scene scene = new Scene(root, 1400, 900);

            // Configurar la ventana
            stage.setTitle("Visualizador de Árboles AVL");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setWidth(1300);
            stage.setHeight(715);

            // Mostrar la ventana
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}