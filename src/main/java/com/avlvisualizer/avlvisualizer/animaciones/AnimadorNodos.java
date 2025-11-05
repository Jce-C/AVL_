package com.avlvisualizer.avlvisualizer.animaciones;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.EstadoArbol;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase AnimadorNodos: Maneja las animaciones suaves del árbol
 *
 * Responsabilidades:
 * - Animar movimiento de nodos
 * - Guardar estados para el historial
 * - Reproducir estados (ir atrás/adelante)
 * - Manejar interpolación de posiciones
 */
public class AnimadorNodos {

    private ArbolAVL arbol;
    private List<EstadoArbol> historial;
    private int indiceActual;

    // Para animaciones
    private AnimationTimer animationTimer;
    private boolean animando;
    private double velocidadAnimacion; // 0.0 a 1.0

    // ============ CONSTRUCTOR ============

    public AnimadorNodos(ArbolAVL arbol) {
        this.arbol = arbol;
        this.historial = new ArrayList<>();
        this.indiceActual = -1;
        this.velocidadAnimacion = 0.05; // 5% por frame
        this.animando = false;

        // Guardar estado inicial (árbol vacío)
        guardarEstado("Inicio", "");
    }

    // ============ GUARDAR ESTADOS (HISTORIAL) ============

    /**
     * Guarda el estado actual del árbol en el historial
     * @param operacion Nombre de la operación (ej: "Insertado 5")
     * @param detalle Detalle adicional (ej: "Rotación Derecha")
     */
    public void guardarEstado(String operacion, String detalle) {
        // Si no estamos al final del historial, eliminar los estados "del futuro"
        if (indiceActual < historial.size() - 1) {
            historial = new ArrayList<>(historial.subList(0, indiceActual + 1));
        }

        // Crear nuevo estado
        EstadoArbol nuevoEstado = new EstadoArbol(
                arbol.raiz,
                operacion,
                detalle,
                historial.size() + 1
        );

        historial.add(nuevoEstado);
        indiceActual = historial.size() - 1;
    }

    /**
     * Retorna la lista completa del historial
     */
    public List<EstadoArbol> obtenerHistorial() {
        return historial;
    }

    /**
     * Retorna el estado actual
     */
    public EstadoArbol obtenerEstadoActual() {
        if (indiceActual >= 0 && indiceActual < historial.size()) {
            return historial.get(indiceActual);
        }
        return null;
    }

    // ============ NAVEGACIÓN POR HISTORIAL ============

    /**
     * Ir al estado anterior (Atrás)
     * @return true si se pudo ir atrás, false si ya estamos al inicio
     */
    public boolean irAtras() {
        if (indiceActual > 0) {
            indiceActual--;
            restaurarEstado(indiceActual);
            return true;
        }
        return false;
    }

    /**
     * Ir al estado siguiente (Adelante)
     * @return true si se pudo ir adelante, false si ya estamos al final
     */
    public boolean irAdelante() {
        if (indiceActual < historial.size() - 1) {
            indiceActual++;
            restaurarEstado(indiceActual);
            return true;
        }
        return false;
    }

    /**
     * Ir al inicio del historial
     */
    public void irAlInicio() {
        indiceActual = 0;
        restaurarEstado(0);
    }

    /**
     * Ir al final del historial
     */
    public void irAlFinal() {
        indiceActual = historial.size() - 1;
        restaurarEstado(indiceActual);
    }

    /**
     * Ir a un estado específico del historial
     * @param indice El índice del estado (0-based)
     */
    public void irAEstado(int indice) {
        if (indice >= 0 && indice < historial.size()) {
            indiceActual = indice;
            restaurarEstado(indice);
        }
    }

    // ============ RESTAURAR ESTADOS ============

    /**
     * Restaura el árbol a un estado específico del historial
     */
    private void restaurarEstado(int indice) {
        if (indice >= 0 && indice < historial.size()) {
            EstadoArbol estado = historial.get(indice);
            arbol.raiz = estado.restaurarArbol();

            // Aquí irían animaciones suaves si las quisieras
            // Por ahora solo restauramos directamente
        }
    }

    // ============ ANIMACIONES ============

    /**
     * Inicia la animación suave de movimiento de nodos
     * Interpola posiciones actuales a posiciones target
     */
    public void iniciarAnimacion() {
        if (animando) return;

        animando = true;

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                boolean todosAnimados = animar();

                if (todosAnimados) {
                    animando = false;
                    this.stop();
                }
            }
        };

        animationTimer.start();
    }

    /**
     * Anima un frame de movimiento de nodos
     * @return true si todos los nodos llegaron a su destino
     */
    private boolean animar() {
        List<NodoAVL> todosNodos = arbol.obtenerTodosNodos();
        boolean todoTerminado = true;

        for (NodoAVL nodo : todosNodos) {
            // Interpolar posición X
            if (Math.abs(nodo.posX - nodo.targetX) > 1) {
                nodo.posX += (nodo.targetX - nodo.posX) * velocidadAnimacion;
                todoTerminado = false;
            } else {
                nodo.posX = nodo.targetX;
            }

            // Interpolar posición Y
            if (Math.abs(nodo.posY - nodo.targetY) > 1) {
                nodo.posY += (nodo.targetY - nodo.posY) * velocidadAnimacion;
                todoTerminado = false;
            } else {
                nodo.posY = nodo.targetY;
            }
        }

        return todoTerminado;
    }

    /**
     * Detiene la animación actual
     */
    public void detenerAnimacion() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        animando = false;
    }

    /**
     * Cambia la velocidad de animación
     * @param velocidad Entre 0.01 (muy lento) y 0.5 (muy rápido)
     */
    public void setVelocidadAnimacion(double velocidad) {
        this.velocidadAnimacion = Math.max(0.01, Math.min(0.5, velocidad));
    }

    // ============ UTILIDADES ============

    /**
     * Retorna si hay animación en curso
     */
    public boolean estaAnimando() {
        return animando;
    }

    /**
     * Retorna el índice actual en el historial
     */
    public int obtenerIndiceActual() {
        return indiceActual;
    }

    /**
     * Retorna el total de estados en el historial
     */
    public int obtenerTotalEstados() {
        return historial.size();
    }

    /**
     * Verifica si se puede ir atrás
     */
    public boolean puedeIrAtras() {
        return indiceActual > 0;
    }

    /**
     * Verifica si se puede ir adelante
     */
    public boolean puedeIrAdelante() {
        return indiceActual < historial.size() - 1;
    }

    /**
     * Limpia el historial (para empezar de nuevo)
     */
    public void limpiarHistorial() {
        historial.clear();
        indiceActual = -1;
        guardarEstado("Inicio", "");
    }

    /**
     * Retorna un string con información del historial actual
     */
    public String obtenerInfoEstado() {
        if (indiceActual >= 0 && indiceActual < historial.size()) {
            EstadoArbol estado = historial.get(indiceActual);
            return estado.toString();
        }
        return "Estado: Vacío";
    }
}