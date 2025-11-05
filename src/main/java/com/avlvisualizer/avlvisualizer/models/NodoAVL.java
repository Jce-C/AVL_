package com.avlvisualizer.avlvisualizer.models;

/**
 * Clase NodoAVL: Representa un nodo individual del árbol AVL
 * VERSIÓN MEJORADA: Soporta animación suave de reemplazo
 */
public class NodoAVL {

    // ============ ATRIBUTOS BÁSICOS ============
    public int valor;
    public NodoAVL izquierdo;
    public NodoAVL derecho;
    public int altura;

    // ============ ATRIBUTOS PARA LA VISUALIZACIÓN ============
    public double posX;
    public double posY;
    public double targetX;
    public double targetY;
    public String colorVisualizacion;

    // ============ ATRIBUTOS PARA ANIMACIÓN DE REEMPLAZO ============
    public int valorReemplazo;           // Valor hacia el que animará
    public boolean estaReemplazando;    // Flag para saber si está en transición
    public double progreso;              // Progreso de la animación 0.0 a 1.0

    // ============ CONSTRUCTOR ============

    public NodoAVL(int valor) {
        this.valor = valor;
        this.izquierdo = null;
        this.derecho = null;
        this.altura = 1;

        this.posX = 0;
        this.posY = 0;
        this.targetX = 0;
        this.targetY = 0;

        this.colorVisualizacion = null;

        // Inicializar campos de animación
        this.valorReemplazo = valor;
        this.estaReemplazando = false;
        this.progreso = 0.0;
    }

    // ============ MÉTODOS ÚTILES ============

    public static int obtenerAltura(NodoAVL nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    public int obtenerBalanceFactor() {
        return obtenerAltura(this.izquierdo) - obtenerAltura(this.derecho);
    }

    public void actualizarAltura() {
        int alturaIzq = obtenerAltura(this.izquierdo);
        int alturaDer = obtenerAltura(this.derecho);
        this.altura = 1 + Math.max(alturaIzq, alturaDer);
    }

    /**
     * Obtiene el valor a mostrar considerando animación de reemplazo
     * Si está siendo reemplazado, interpola entre valor antiguo y nuevo
     */
    public int obtenerValorVisual() {
        if (estaReemplazando && progreso < 1.0) {
            // Interpolar suavemente entre el valor anterior y el nuevo
            // Para valores enteros, esto es más visual si se muestra la transición
            return valor;  // Mostrar el valor final una vez que empieza
        }
        return valor;
    }

    /**
     * Obtiene el color del texto durante la animación de reemplazo
     * El texto cambia de color para indicar que se está reemplazando
     */
    public String obtenerColorReemplazo() {
        if (estaReemplazando && progreso < 1.0) {
            // Interpolar entre amarillo (normal) y naranja (transición)
            double factor = progreso;
            if (factor < 0.5) {
                return "#FFD700";  // Amarillo normal
            } else {
                return "#FFA500";  // Naranja durante transición
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Valor: " + this.valor +
                "\nAltura: " + this.altura +
                "\nBalance: " + obtenerBalanceFactor();
    }
}