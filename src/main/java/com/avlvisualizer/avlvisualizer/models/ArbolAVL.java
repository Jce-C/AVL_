package com.avlvisualizer.avlvisualizer.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase ArbolAVL: Implementa la lógica completa de un árbol AVL
 * VERSIÓN MEJORADA: Eliminación suave con animación
 */
public class ArbolAVL {

    public NodoAVL raiz;
    private List<String> operacionesRealizadas;

    // ============ CONSTRUCTOR ============

    public ArbolAVL() {
        this.raiz = null;
        this.operacionesRealizadas = new ArrayList<>();
    }

    // ============ INSERCIÓN ============

    public boolean insertar(int valor) {
        if (buscar(valor) != null) {
            operacionesRealizadas.add("Inserción fallida: " + valor + " ya existe");
            return false;
        }
        raiz = insertarRecursivo(raiz, valor);
        operacionesRealizadas.add("Insertado: " + valor);
        return true;
    }

    public List<Integer> insertarMultiples(int[] valores) {
        List<Integer> insertados = new ArrayList<>();
        for (int valor : valores) {
            if (insertar(valor)) {
                insertados.add(valor);
            }
        }
        return insertados;
    }

    private NodoAVL insertarRecursivo(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return new NodoAVL(valor);
        }

        if (valor < nodo.valor) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            nodo.derecho = insertarRecursivo(nodo.derecho, valor);
        } else {
            return nodo;
        }

        nodo.actualizarAltura();

        int balanceFactor = nodo.obtenerBalanceFactor();

        // ============ ROTACIONES ============

        // Caso Izquierda-Izquierda (LL)
        if (balanceFactor > 1 && valor < nodo.izquierdo.valor) {
            operacionesRealizadas.add("Rotación Derecha en nodo " + nodo.valor);
            return rotacionDerecha(nodo);
        }

        // Caso Derecha-Derecha (RR)
        if (balanceFactor < -1 && valor > nodo.derecho.valor) {
            operacionesRealizadas.add("Rotación Izquierda en nodo " + nodo.valor);
            return rotacionIzquierda(nodo);
        }

        // Caso Izquierda-Derecha (LR)
        if (balanceFactor > 1 && valor > nodo.izquierdo.valor) {
            operacionesRealizadas.add("Rotación Izquierda-Derecha en nodo " + nodo.valor);
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        // Caso Derecha-Izquierda (RL)
        if (balanceFactor < -1 && valor < nodo.derecho.valor) {
            operacionesRealizadas.add("Rotación Derecha-Izquierda en nodo " + nodo.valor);
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    // ============ ROTACIONES ============

    private NodoAVL rotacionDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL B = x.derecho;

        x.derecho = y;
        y.izquierdo = B;

        y.actualizarAltura();
        x.actualizarAltura();

        return x;
    }

    private NodoAVL rotacionIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL B = y.izquierdo;

        y.izquierdo = x;
        x.derecho = B;

        x.actualizarAltura();
        y.actualizarAltura();

        return y;
    }

    // ============ BÚSQUEDA ============

    public NodoAVL buscar(int valor) {
        return buscarRecursivo(raiz, valor);
    }

    private NodoAVL buscarRecursivo(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return null;
        }

        if (valor < nodo.valor) {
            return buscarRecursivo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            return buscarRecursivo(nodo.derecho, valor);
        } else {
            return nodo;
        }
    }

    public List<Integer> buscarMultiples(int[] valores) {
        List<Integer> encontrados = new ArrayList<>();
        for (int valor : valores) {
            if (buscar(valor) != null) {
                encontrados.add(valor);
            }
        }
        operacionesRealizadas.add("Búsqueda de: " + java.util.Arrays.toString(valores));
        return encontrados;
    }

    // ============ ELIMINACIÓN ============

    public boolean eliminar(int valor) {
        if (buscar(valor) == null) {
            operacionesRealizadas.add("Eliminación fallida: " + valor + " no existe");
            return false;
        }
        raiz = eliminarRecursivo(raiz, valor);
        operacionesRealizadas.add("Eliminado: " + valor);
        return true;
    }

    public boolean eliminarMultiples(int[] valores) {
        for (int valor : valores) {
            if (buscar(valor) == null) {
                operacionesRealizadas.add("Eliminación múltiple fallida: " + valor + " no existe");
                return false;
            }
        }

        for (int valor : valores) {
            eliminar(valor);
        }
        return true;
    }

    private NodoAVL eliminarRecursivo(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return null;
        }

        if (valor < nodo.valor) {
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            nodo.derecho = eliminarRecursivo(nodo.derecho, valor);
        } else {
            // Nodo a eliminar encontrado

            // Caso 1: Sin hijos (hoja)
            if (nodo.izquierdo == null && nodo.derecho == null) {
                return null;
            }

            // Caso 2: Un hijo
            if (nodo.izquierdo == null) {
                return nodo.derecho;
            }
            if (nodo.derecho == null) {
                return nodo.izquierdo;
            }

            // Caso 3: Dos hijos
            // Buscar el MÁXIMO del subárbol izquierdo (predecesor inorden)
            NodoAVL maxIzquierda = encontrarMaximo(nodo.izquierdo);

            // ============ AQUÍ ES LO IMPORTANTE PARA ANIMACIÓN ============
            // En lugar de cambiar el valor directamente, marcar el nodo actual
            // como "siendo reemplazado" y el nodo sucesor como "siendo promovido"

            // Guardar el valor del predecesor para la transición suave
            nodo.valorReemplazo = maxIzquierda.valor;  // Valor que va a tomar
            nodo.estaReemplazando = true;              // Flag para animación

            // Ahora sí cambiar el valor
            nodo.valor = maxIzquierda.valor;

            // Eliminar el predecesor del subárbol izquierdo
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, maxIzquierda.valor);

            // Limpiar flag después de cambiar
            nodo.estaReemplazando = false;
        }

        // Actualizar altura y balancear
        if (nodo != null) {
            nodo.actualizarAltura();

            int balanceFactor = nodo.obtenerBalanceFactor();

            // Rotación Derecha (LL)
            if (balanceFactor > 1 && nodo.izquierdo.obtenerBalanceFactor() >= 0) {
                operacionesRealizadas.add("Rotación Derecha tras eliminación en nodo " + nodo.valor);
                return rotacionDerecha(nodo);
            }

            // Rotación Izquierda (RR)
            if (balanceFactor < -1 && nodo.derecho.obtenerBalanceFactor() <= 0) {
                operacionesRealizadas.add("Rotación Izquierda tras eliminación en nodo " + nodo.valor);
                return rotacionIzquierda(nodo);
            }

            // Rotación Izquierda-Derecha (LR)
            if (balanceFactor > 1 && nodo.izquierdo.obtenerBalanceFactor() < 0) {
                operacionesRealizadas.add("Rotación LR tras eliminación en nodo " + nodo.valor);
                nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
                return rotacionDerecha(nodo);
            }

            // Rotación Derecha-Izquierda (RL)
            if (balanceFactor < -1 && nodo.derecho.obtenerBalanceFactor() > 0) {
                operacionesRealizadas.add("Rotación RL tras eliminación en nodo " + nodo.valor);
                nodo.derecho = rotacionDerecha(nodo.derecho);
                return rotacionIzquierda(nodo);
            }
        }

        return nodo;
    }

    private NodoAVL encontrarMaximo(NodoAVL nodo) {
        while (nodo.derecho != null) {
            nodo = nodo.derecho;
        }
        return nodo;
    }

    // ============ UTILIDADES ============

    public List<NodoAVL> obtenerEnOrden() {
        List<NodoAVL> resultado = new ArrayList<>();
        inorden(raiz, resultado);
        return resultado;
    }

    private void inorden(NodoAVL nodo, List<NodoAVL> resultado) {
        if (nodo != null) {
            inorden(nodo.izquierdo, resultado);
            resultado.add(nodo);
            inorden(nodo.derecho, resultado);
        }
    }

    public List<NodoAVL> obtenerTodosNodos() {
        List<NodoAVL> resultado = new ArrayList<>();
        obtenerTodosNodosRecursivo(raiz, resultado);
        return resultado;
    }

    private void obtenerTodosNodosRecursivo(NodoAVL nodo, List<NodoAVL> resultado) {
        if (nodo != null) {
            resultado.add(nodo);
            obtenerTodosNodosRecursivo(nodo.izquierdo, resultado);
            obtenerTodosNodosRecursivo(nodo.derecho, resultado);
        }
    }

    public void limpiar() {
        raiz = null;
        operacionesRealizadas.add("Árbol limpiado");
    }

    public List<String> obtenerOperaciones() {
        return operacionesRealizadas;
    }

    public boolean estaVacio() {
        return raiz == null;
    }
}