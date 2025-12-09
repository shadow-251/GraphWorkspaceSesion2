package org.uma.ed.datastructures.graph;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BFTTest {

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

            BFT<String> bft = BFT.of(graph, "A");

            assertEquals(List.of("A"), bft.traversal());
        }

        @Test
        @DisplayName("Grafo lineal: A -> B -> C")
        void testLinearGraph() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("B", "C");

            BFT<String> bft = BFT.of(graph, "A");

            assertEquals(List.of("A", "B", "C"), bft.traversal());
        }

        @Test
        @DisplayName("Grafo con bifurcación: A -> B, A -> C")
        void testBifurcation() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(3, result.size());
            assertEquals("A", result.get(0));
            // B y C deben estar en las posiciones 1 y 2 (mismo nivel)
            assertTrue(result.contains("B"));
            assertTrue(result.contains("C"));
        }
    }

    @Nested
    @DisplayName("Verificación de orden por niveles")
    class LevelOrderTests {

        @Test
        @DisplayName("Árbol binario - verificar orden por niveles")
        void testBinaryTreeLevelOrder() {
            /*
                    A (nivel 0)
                   / \
                  B   C (nivel 1)
                 / \
                D   E (nivel 2)
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("B", "E");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(5, result.size());

            // Verificar que se visitan por niveles
            assertEquals("A", result.get(0)); // Nivel 0

            // B y C deben estar antes que D y E (nivel 1 antes que nivel 2)
            int indexB = result.indexOf("B");
            int indexC = result.indexOf("C");
            int indexD = result.indexOf("D");
            int indexE = result.indexOf("E");

            assertTrue(indexB < indexD && indexB < indexE,
                    "B debe visitarse antes que D y E");
            assertTrue(indexC < indexD && indexC < indexE,
                    "C debe visitarse antes que D y E");
        }

        @Test
        @DisplayName("Árbol de tres niveles - orden estricto por niveles")
        void testThreeLevelTree() {
            /*
                      A (nivel 0)
                     / \
                    B   C (nivel 1)
                   /|   |\
                  D E   F G (nivel 2)
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("B", "E");
            graph.addEdge("C", "F");
            graph.addEdge("C", "G");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(7, result.size());

            // Nivel 0
            assertEquals("A", result.get(0));

            // Nivel 1: B y C deben estar en posiciones 1-2
            assertTrue(result.subList(1, 3).containsAll(Arrays.asList("B", "C")));

            // Nivel 2: D, E, F, G deben estar en posiciones 3-6
            assertTrue(result.subList(3, 7).containsAll(Arrays.asList("D", "E", "F", "G")));
        }

        @Test
        @DisplayName("Grafo en forma de diamante - caminos de diferente longitud")
        void testDiamondGraph() {
            /*
                  A
                 / \
                B   C
                 \ /
                  D
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("C", "D");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(4, result.size());

            // A primero
            assertEquals("A", result.get(0));

            // B y C antes que D
            int indexB = result.indexOf("B");
            int indexC = result.indexOf("C");
            int indexD = result.indexOf("D");

            assertTrue(indexB < indexD && indexC < indexD,
                    "D debe visitarse después de B y C (está más lejos de A)");

            // D debe aparecer solo una vez
            assertEquals(1, result.stream().filter(v -> v.equals("D")).count());
        }
    }

    @Nested
    @DisplayName("Grafos con ramificaciones")
    class BranchingGraphs {

        @Test
        @DisplayName("Grafo en forma de estrella")
        void testStarGraph() {
            SimpleGraph<Integer> graph = new SimpleGraph<>();
            graph.addEdge(0, 1);
            graph.addEdge(0, 2);
            graph.addEdge(0, 3);
            graph.addEdge(0, 4);

            BFT<Integer> bft = BFT.of(graph, 0);

            List<Integer> result = bft.traversal();
            assertEquals(5, result.size());
            assertEquals(0, result.get(0));
            // Todos los demás nodos están al mismo nivel
            assertTrue(result.containsAll(Arrays.asList(1, 2, 3, 4)));
        }

        @Test
        @DisplayName("Grafo con múltiples ramas de diferente profundidad")
        void testVariableDepthBranches() {
            /*
                A -> B -> C -> D
                |
                +-> E -> F
                |
                +-> G
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "E");
            graph.addEdge("A", "G");
            graph.addEdge("B", "C");
            graph.addEdge("E", "F");
            graph.addEdge("C", "D");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(7, result.size());

            // Verificar orden por niveles
            assertEquals("A", result.get(0)); // Nivel 0

            // Nivel 1: B, E, G
            assertTrue(result.subList(1, 4).containsAll(Arrays.asList("B", "E", "G")));

            // Nivel 2: C y F deben estar antes que D
            int indexC = result.indexOf("C");
            int indexF = result.indexOf("F");
            int indexD = result.indexOf("D");

            assertTrue(indexC < indexD);
            assertTrue(indexF < indexD);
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

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(3, result.size());
            assertEquals("A", result.get(0));
            // B debe estar antes que C (está más cerca de A)
            assertTrue(result.indexOf("B") < result.indexOf("C"));
        }

        @Test
        @DisplayName("Grafo con autociclo: A -> A")
        void testSelfLoop() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "A");

            BFT<String> bft = BFT.of(graph, "A");

            assertEquals(List.of("A"), bft.traversal());
        }

        @Test
        @DisplayName("Grafo complejo con múltiples ciclos")
        void testComplexCycles() {
            /*
                A -> B -> D
                |    |    |
                v    v    v
                C <- E -> F
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "C");
            graph.addEdge("B", "D");
            graph.addEdge("B", "E");
            graph.addEdge("E", "C");
            graph.addEdge("E", "F");
            graph.addEdge("D", "F");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(6, result.size());
            assertEquals("A", result.get(0));
            assertFalse(result.stream().distinct().count() < result.size(),
                    "No debe haber duplicados en el recorrido");

            // Verificar que se mantiene el orden por niveles
            int indexB = result.indexOf("B");
            int indexC = result.indexOf("C");
            int indexD = result.indexOf("D");
            int indexE = result.indexOf("E");
            int indexF = result.indexOf("F");

            // B y C están en nivel 1
            assertTrue(indexB < indexD && indexB < indexE && indexB < indexF);
            assertTrue(indexC < indexD && indexC < indexE && indexC < indexF);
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

            BFT<String> bft = BFT.of(graph, "Isolated");

            assertEquals(List.of("Isolated"), bft.traversal());
        }

        @Test
        @DisplayName("Grafo desconectado - solo visita componente del origen")
        void testDisconnectedGraph() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            // Componente 1
            graph.addEdge("A", "B");
            // Componente 2 (desconectado)
            graph.addEdge("C", "D");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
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

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();
            assertEquals(4, result.size());

            // D debe aparecer una sola vez
            assertEquals(1, result.stream().filter(v -> v.equals("D")).count());

            // D debe visitarse después de B y C (está en nivel 2)
            int indexB = result.indexOf("B");
            int indexC = result.indexOf("C");
            int indexD = result.indexOf("D");

            assertTrue(indexB < indexD && indexC < indexD,
                    "D debe visitarse después de B y C");
        }

        @Test
        @DisplayName("Camino largo vs camino corto - el corto se explora primero")
        void testShortPathFirst() {
            /*
                A -> B -> C -> D -> E
                |                   ^
                +-------------------+
            */
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("A", "E"); // Camino corto directo a E
            graph.addEdge("B", "C");
            graph.addEdge("C", "D");
            graph.addEdge("D", "E");

            BFT<String> bft = BFT.of(graph, "A");

            List<String> result = bft.traversal();

            // E debe aparecer en nivel 1 (acceso directo desde A)
            // no en nivel 4 (a través de B->C->D)
            int indexE = result.indexOf("E");
            int indexB = result.indexOf("B");

            // E y B están al mismo nivel (vecinos directos de A)
            assertTrue(Math.abs(indexE - indexB) <= 1,
                    "E debe visitarse en el mismo nivel que B (ambos son vecinos de A)");
        }
    }

    @Nested
    @DisplayName("Comparación DFT vs BFT")
    class ComparisonTests {

        @Test
        @DisplayName("Mismo grafo produce diferente orden en DFT y BFT")
        void testDifferentOrderFromDFT() {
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

            BFT<String> bft = BFT.of(graph, "A");
            List<String> bftResult = bft.traversal();

            // En BFT: A, B, C, D, E (o A, C, B, D, E)
            // Lo importante es que C se visite antes que D y E
            int indexC = bftResult.indexOf("C");
            int indexD = bftResult.indexOf("D");
            int indexE = bftResult.indexOf("E");

            assertTrue(indexC < indexD && indexC < indexE,
                    "En BFT, C (nivel 1) debe visitarse antes que D y E (nivel 2)");
        }
    }

    @Nested
    @DisplayName("Verificación de inmutabilidad")
    class ImmutabilityTests {

        @Test
        @DisplayName("La lista devuelta debe ser consistente")
        void testTraversalListConsistency() {
            SimpleGraph<String> graph = new SimpleGraph<>();
            graph.addEdge("A", "B");
            graph.addEdge("B", "C");

            BFT<String> bft = BFT.of(graph, "A");
            List<String> traversal1 = bft.traversal();
            List<String> traversal2 = bft.traversal();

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

            BFT<Integer> bft = BFT.of(graph, 1);

            List<Integer> result = bft.traversal();
            assertEquals(4, result.size());
            assertEquals(Integer.valueOf(1), result.get(0));

            // 2 y 4 están al mismo nivel (vecinos directos de 1)
            // 3 está en el siguiente nivel
            int index2 = result.indexOf(2);
            int index4 = result.indexOf(4);
            int index3 = result.indexOf(3);

            assertTrue(index2 < index3 && index4 < index3,
                    "3 debe visitarse después de 2 y 4");
        }

        @Test
        @DisplayName("Grafo de objetos personalizados")
        void testCustomObjectGraph() {
            record Person(String name, int age) {}

            SimpleGraph<Person> graph = new SimpleGraph<>();
            Person alice = new Person("Alice", 30);
            Person bob = new Person("Bob", 25);
            Person charlie = new Person("Charlie", 35);
            Person diana = new Person("Diana", 28);

            graph.addEdge(alice, bob);
            graph.addEdge(alice, charlie);
            graph.addEdge(bob, diana);

            BFT<Person> bft = BFT.of(graph, alice);

            List<Person> result = bft.traversal();
            assertEquals(4, result.size());
            assertEquals(alice, result.get(0));

            // Bob y Charlie deben estar antes que Diana
            int indexBob = result.indexOf(bob);
            int indexCharlie = result.indexOf(charlie);
            int indexDiana = result.indexOf(diana);

            assertTrue(indexBob < indexDiana && indexCharlie < indexDiana);
        }
    }
}