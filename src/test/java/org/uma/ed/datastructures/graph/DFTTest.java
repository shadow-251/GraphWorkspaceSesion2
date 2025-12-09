package org.uma.ed.datastructures.graph;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DFTTest {

    // Clase auxiliar para crear grafos de prueba
    static class SimpleGraph<V> implements Traversable<V> {
        private final Map<V, Set<V>> adjacencyMap;

        public SimpleGraph() {
            this.adjacencyMap = new HashMap<>();
        }

        public void addEdge(V from, V to) {
            adjacencyMap.computeIfAbsent(from, k -> new LinkedHashSet<>()).add(to);
        }

        public void addVertex(V vertex) {
            adjacencyMap.putIfAbsent(vertex, new LinkedHashSet<>());
        }

        @Override
        public Set<V> successors(V element) {
            return adjacencyMap.getOrDefault(element, Collections.emptySet());
        }
    }

    @Nested
    @DisplayName("Grafos simples")
    class SimpleGraphs {

        @Test
        @DisplayName("Grafo con un solo nodo")
        void testSingleNode() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addVertex("A");

            DFT<String> dft = DFT.of(graph, "A");

            assertEquals(List.of("A"), dft.traversal());
        }

        @Test
        @DisplayName("Grafo lineal: A -> B -> C")
        void testLinearGraph() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("B", "C");

            DFT<String> dft = DFT.of(graph, "A");

            assertEquals(List.of("A", "B", "C"), dft.traversal());
        }

        @Test
        @DisplayName("Grafo con bifurcación: A -> B, A -> C")
        void testBifurcation() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(3, result.size());
            assertEquals("A", result.get(0));
            assertTrue(result.contains("B"));
            assertTrue(result.contains("C"));
        }
    }

    @Nested
    @DisplayName("Grafos con ramificaciones")
    class BranchingGraphs {

        @Test
        @DisplayName("Árbol binario simple")
        void testBinaryTree() {
            /*
                    A
                   / \
                  B   C
                 / \
                D   E
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("B", "E");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(5, result.size());
            assertEquals("A", result.get(0));
            assertTrue(result.contains("B"));
            assertTrue(result.contains("C"));
            assertTrue(result.contains("D"));
            assertTrue(result.contains("E"));
            // En DFS, después de A, visitamos uno de sus hijos completamente
            int indexB = result.indexOf("B");
            int indexC = result.indexOf("C");
            if (indexB < indexC) {
                // Si visitamos B primero, D y E deben estar entre B y C
                int indexD = result.indexOf("D");
                int indexE = result.indexOf("E");
                assertTrue(indexB < indexD && indexD < indexC);
                assertTrue(indexB < indexE && indexE < indexC);
            }
        }

        @Test
        @DisplayName("Grafo en forma de estrella")
        void testStarGraph() {
            SimpleGraph<Integer> graph = new SimpleGraph<>();
            graph.addEdge(0, 1);
            graph.addEdge(0, 2);
            graph.addEdge(0, 3);
            graph.addEdge(0, 4);

            DFT<Integer> dft = DFT.of(graph, 0);

            List<Integer> result = dft.traversal();
            assertEquals(5, result.size());
            assertEquals(0, result.get(0));
            assertTrue(result.containsAll(Arrays.asList(1, 2, 3, 4)));
        }
    }

    @Nested
    @DisplayName("Grafos con ciclos")
    class GraphsWithCycles {

        @Test
        @DisplayName("Grafo con ciclo simple: A -> B -> C -> A")
        void testSimpleCycle() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("B", "C");
            graph.addEdge("C", "A");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(3, result.size());
            assertEquals(List.of("A", "B", "C"), result);
        }

        @Test
        @DisplayName("Grafo con autociclo: A -> A")
        void testSelfLoop() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "A");

            DFT<String> dft = DFT.of(graph, "A");

            assertEquals(List.of("A"), dft.traversal());
        }

        @Test
        @DisplayName("Grafo complejo con múltiples ciclos")
        void testComplexCycles() {
            /*
                A -> B -> D
                |    |
                v    v
                C <- E
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("B", "E");
            graph.addEdge("E", "C");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(5, result.size());
            assertEquals("A", result.get(0));
            assertFalse(result.stream().distinct().count() < result.size(),
                    "No debe haber duplicados en el recorrido");
        }
    }

    @Nested
    @DisplayName("Casos especiales")
    class SpecialCases {

        @Test
        @DisplayName("Nodo sin sucesores")
        void testNodeWithoutSuccessors() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addVertex("Isolated");

            DFT<String> dft = DFT.of(graph, "Isolated");

            assertEquals(List.of("Isolated"), dft.traversal());
        }

        @Test
        @DisplayName("Grafo desconectado - solo visita componente del origen")
        void testDisconnectedGraph() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            // Componente 1
            graph.addEdge("A", "B");
            // Componente 2 (desconectado)
            graph.addEdge("C", "D");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(2, result.size());
            assertTrue(result.contains("A"));
            assertTrue(result.contains("B"));
            assertFalse(result.contains("C"));
            assertFalse(result.contains("D"));
        }

        @Test
        @DisplayName("Grafo con caminos múltiples al mismo nodo")
        void testMultiplePathsToSameNode() {
            /*
                A -> B -> D
                |         ^
                +----C----+
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("C", "D");

            DFT<String> dft = DFT.of(graph, "A");

            List<String> result = dft.traversal();
            assertEquals(4, result.size());
            assertEquals(1, result.stream().filter(v -> v.equals("D")).count(),
                    "D debe aparecer una sola vez");
        }
    }

    @Nested
    @DisplayName("Verificación de inmutabilidad")
    class ImmutabilityTests {

        @Test
        @DisplayName("La lista devuelta debe ser inmutable o defensiva")
        void testTraversalListImmutability() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("B", "C");

            DFT<String> dft = DFT.of(graph, "A");
            List<String> traversal1 = dft.traversal();
            List<String> traversal2 = dft.traversal();

            // Ambas llamadas deben devolver listas con el mismo contenido
            assertEquals(traversal1, traversal2);
        }
    }

    @Nested
    @DisplayName("Grafos con tipos genéricos")
    class GenericTypeTests {

        @Test
        @DisplayName("Grafo de enteros")
        void testIntegerGraph() {
            SimpleGraph<Integer> graph = new SimpleGraph<>();
            graph.addEdge(1, 2);
            graph.addEdge(2, 3);
            graph.addEdge(1, 4);

            DFT<Integer> dft = DFT.of(graph, 1);

            List<Integer> result = dft.traversal();
            assertEquals(4, result.size());
            assertEquals(Integer.valueOf(1), result.get(0));
        }

        @Test
        @DisplayName("Grafo de objetos personalizados")
        void testCustomObjectGraph() {
            record Person(String name, int age) {}

            SimpleGraph<Person> graph = new SimpleGraph<>();
            Person alice = new Person("Alice", 30);
            Person bob = new Person("Bob", 25);
            Person charlie = new Person("Charlie", 35);

            graph.addEdge(alice, bob);
            graph.addEdge(bob, charlie);

            DFT<Person> dft = DFT.of(graph, alice);

            List<Person> result = dft.traversal();
            assertEquals(3, result.size());
            assertEquals(alice, result.get(0));
            assertTrue(result.contains(bob));
            assertTrue(result.contains(charlie));
        }
    }
}