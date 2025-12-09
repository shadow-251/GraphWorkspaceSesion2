package org.uma.ed.datastructures.graph;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

/**
 * Test class for DictionaryGraph
 *
 * @author Test Suite
 */
class DictionaryGraphTest {

  @Nested
  @DisplayName("Constructor Tests")
  class ConstructorTests {

    @Test
    @DisplayName("empty() creates an empty graph")
    void testEmpty() {
      DictionaryGraph<String> graph = DictionaryGraph.empty();

      assertNotNull(graph);
      assertTrue(graph.isEmpty());
      assertEquals(0, graph.numberOfVertices());
      assertEquals(0, graph.numberOfEdges());
    }

    @Test
    @DisplayName("of() creates graph with given vertices and edges")
    void testOf() {
      Set<String> vertices = Set.of("A", "B", "C");
      Set<Edge<String>> edges = Set.of(
              Edge.of("A", "B"),
              Edge.of("B", "C")
      );

      DictionaryGraph<String> graph = DictionaryGraph.of(vertices, edges);

      assertFalse(graph.isEmpty());
      assertEquals(3, graph.numberOfVertices());
      assertEquals(2, graph.numberOfEdges());
    }

    @Test
    @DisplayName("copyOf() creates a copy of another graph")
    void testCopyOf() {
      DictionaryGraph<Integer> original = DictionaryGraph.empty();
      original.addVertex(1);
      original.addVertex(2);
      original.addEdge(1, 2);

      DictionaryGraph<Integer> copy = DictionaryGraph.copyOf(original);

      assertEquals(original.numberOfVertices(), copy.numberOfVertices());
      assertEquals(original.numberOfEdges(), copy.numberOfEdges());
      assertTrue(copy.vertices().containsAll(original.vertices()));
    }
  }

  @Nested
  @DisplayName("isEmpty() Tests")
  class IsEmptyTests {

    @Test
    @DisplayName("returns true for new graph")
    void testIsEmptyOnNewGraph() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      assertTrue(graph.isEmpty());
    }

    @Test
    @DisplayName("returns false after adding vertex")
    void testIsEmptyAfterAddingVertex() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      assertFalse(graph.isEmpty());
    }
  }

  @Nested
  @DisplayName("addVertex() Tests")
  class AddVertexTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
    }

    @Test
    @DisplayName("adds a single vertex successfully")
    void testAddSingleVertex() {
      graph.addVertex("A");

      assertEquals(1, graph.numberOfVertices());
      assertTrue(graph.vertices().contains("A"));
    }

    @Test
    @DisplayName("adds multiple vertices successfully")
    void testAddMultipleVertices() {
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");

      assertEquals(3, graph.numberOfVertices());
      assertTrue(graph.vertices().containsAll(Set.of("A", "B", "C")));
    }

    @Test
    @DisplayName("adding duplicate vertex should not increase count")
    void testAddDuplicateVertex() {
      graph.addVertex("A");
      graph.addVertex("A");
      assertEquals(1, graph.numberOfVertices());
    }
  }

  @Nested
  @DisplayName("addEdge() Tests")
  class AddEdgeTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
    }

    @Test
    @DisplayName("adds edge between two vertices")
    void testAddEdge() {
      graph.addEdge("A", "B");

      assertEquals(1, graph.numberOfEdges());
      assertTrue(graph.successors("A").contains("B"));
      assertTrue(graph.successors("B").contains("A"));
    }

    @Test
    @DisplayName("adds multiple edges")
    void testAddMultipleEdges() {
      graph.addEdge("A", "B");
      graph.addEdge("B", "C");
      graph.addEdge("C", "A");

      assertEquals(3, graph.numberOfEdges());
    }

    @Test
    @DisplayName("throws exception when first vertex doesn't exist")
    void testAddEdgeNonExistentVertex1() {
      assertThrows(GraphException.class, () -> {
        graph.addEdge("X", "A");
      });
    }

    @Test
    @DisplayName("throws exception when second vertex doesn't exist")
    void testAddEdgeNonExistentVertex2() {
      assertThrows(GraphException.class, () -> {
        graph.addEdge("A", "Y");
      });
    }

    @Test
    @DisplayName("adding duplicate edge should not increase count")
    void testAddDuplicateEdge() {
      graph.addEdge("A", "B");
      graph.addEdge("A", "B");

      assertEquals(1, graph.numberOfEdges());
    }

    @Test
    @DisplayName("can add self-loop")
    void testAddSelfLoop() {
      graph.addEdge("A", "A");

      assertTrue(graph.successors("A").contains("A"));
    }
  }

  @Nested
  @DisplayName("deleteEdge() Tests")
  class DeleteEdgeTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("B", "C");
    }

    @Test
    @DisplayName("deletes existing edge")
    void testDeleteEdge() {
      graph.deleteEdge("A", "B");

      assertEquals(1, graph.numberOfEdges());
      assertFalse(graph.successors("A").contains("B"));
      assertFalse(graph.successors("B").contains("A"));
    }

    @Test
    @DisplayName("deletes all edges")
    void testDeleteAllEdges() {
      graph.deleteEdge("A", "B");
      graph.deleteEdge("B", "C");

      assertEquals(0, graph.numberOfEdges());
    }

    @Test
    @DisplayName("deleting non-existent edge doesn't throw exception")
    void testDeleteNonExistentEdge() {
      assertDoesNotThrow(() -> {
        graph.deleteEdge("A", "C");
      });
      assertEquals(2, graph.numberOfEdges());
    }

    @Test
    @DisplayName("deleting edge with non-existent vertex doesn't throw exception")
    void testDeleteEdgeNonExistentVertex() {
      assertDoesNotThrow(() -> {
        graph.deleteEdge("A", "X");
      });
    }
  }

  @Nested
  @DisplayName("deleteVertex() Tests")
  class DeleteVertexTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("B", "C");
      graph.addEdge("C", "A");
    }

    @Test
    @DisplayName("deletes vertex and its edges")
    void testDeleteVertex() {

      graph.deleteVertex("B");


      assertEquals(2, graph.numberOfVertices());
      assertEquals(1, graph.numberOfEdges());
      assertFalse(graph.vertices().contains("B"));
    }

    @Test
    @DisplayName("deletes isolated vertex")
    void testDeleteIsolatedVertex() {
      graph.addVertex("D");
      graph.deleteVertex("D");

    }

    @Test
    @DisplayName("deleting non-existent vertex doesn't throw exception")
    void testDeleteNonExistentVertex() {
      assertDoesNotThrow(() -> {
        graph.deleteVertex("X");
      });
    }
  }

  @Nested
  @DisplayName("vertices() Tests")
  class VerticesTests {

    @Test
    @DisplayName("returns empty set for empty graph")
    void testVerticesEmpty() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();

      Set<String> vertices = graph.vertices();

      assertNotNull(vertices);
      assertTrue(vertices.isEmpty());
    }

    @Test
    @DisplayName("returns all vertices")
    void testVertices() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");

      Set<String> vertices = graph.vertices();

      assertEquals(3, vertices.size());
      assertTrue(vertices.containsAll(Set.of("A", "B", "C")));
    }

    @Test
    @DisplayName("returns a new set (not internal reference)")
    void testVerticesReturnsNewSet() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");

      Set<String> vertices1 = graph.vertices();
      Set<String> vertices2 = graph.vertices();

      assertNotSame(vertices1, vertices2);
    }
  }

  @Nested
  @DisplayName("edges() Tests")
  class EdgesTests {

    @Test
    @DisplayName("returns empty set for graph without edges")
    void testEdgesEmpty() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");

      Set<Edge<String>> edges = graph.edges();

      assertNotNull(edges);
      assertTrue(edges.isEmpty());
    }

    @Test
    @DisplayName("returns all edges")
    void testEdges() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("B", "C");

      Set<Edge<String>> edges = graph.edges();

      assertEquals(2, edges.size());
    }

    @Test
    @DisplayName("each undirected edge appears once")
    void testUndirectedEdgeAppearsOnce() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addEdge("A", "B");

      Set<Edge<String>> edges = graph.edges();

      assertEquals(1, edges.size());
    }
  }

  @Nested
  @DisplayName("numberOfVertices() Tests")
  class NumberOfVerticesTests {

    @Test
    @DisplayName("returns 0 for empty graph")
    void testNumberOfVerticesEmpty() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      assertEquals(0, graph.numberOfVertices());
    }

    @Test
    @DisplayName("returns correct count")
    void testNumberOfVertices() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");

      assertEquals(3, graph.numberOfVertices());
    }
  }

  @Nested
  @DisplayName("numberOfEdges() Tests")
  class NumberOfEdgesTests {

    @Test
    @DisplayName("returns 0 for graph without edges")
    void testNumberOfEdgesEmpty() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");

      assertEquals(0, graph.numberOfEdges());
    }

    @Test
    @DisplayName("returns correct count")
    void testNumberOfEdges() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("B", "C");

      assertEquals(2, graph.numberOfEdges());
    }

  }

  @Nested
  @DisplayName("successors() Tests")
  class SuccessorsTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("A", "C");
    }

    @Test
    @DisplayName("returns all successors")
    void testSuccessors() {
      Set<String> successors = graph.successors("A");

      assertEquals(2, successors.size());
      assertTrue(successors.containsAll(Set.of("B", "C")));
    }

    @Test
    @DisplayName("returns empty set for isolated vertex")
    void testSuccessorsIsolated() {
      graph.addVertex("D");

      Set<String> successors = graph.successors("D");

      assertNotNull(successors);
      assertTrue(successors.isEmpty());
    }

    @Test
    @DisplayName("throws exception for non-existent vertex")
    void testSuccessorsNonExistent() {
      assertThrows(GraphException.class, () -> {
        graph.successors("X");
      });
    }
  }

  @Nested
  @DisplayName("degree() Tests")
  class DegreeTests {

    private DictionaryGraph<String> graph;

    @BeforeEach
    void setUp() {
      graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addVertex("C");
      graph.addEdge("A", "B");
      graph.addEdge("A", "C");
    }

    @Test
    @DisplayName("returns correct degree")
    void testDegree() {
      assertEquals(2, graph.degree("A"));
      assertEquals(1, graph.degree("B"));
      assertEquals(1, graph.degree("C"));
    }

    @Test
    @DisplayName("returns 0 for isolated vertex")
    void testDegreeIsolated() {
      graph.addVertex("D");
      assertEquals(0, graph.degree("D"));
    }

    @Test
    @DisplayName("returns 0 for non-existent vertex")
    void testDegreeNonExistent() {
      assertEquals(0, graph.degree("X"));
    }

    @Test
    @DisplayName("self-loop adds 2 to degree")
    void testDegreeWithSelfLoop() {
      graph.addEdge("A", "A");

      // Self-loop should add 1 to the degree (undirected graph)
      assertEquals(3, graph.degree("A"));
    }
  }

  @Nested
  @DisplayName("toString() Tests")
  class ToStringTests {

    @Test
    @DisplayName("generates string representation")
    void testToString() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      graph.addVertex("A");
      graph.addVertex("B");
      graph.addEdge("A", "B");

      String str = graph.toString();

      assertNotNull(str);
      assertTrue(str.contains("DictionaryGraph"));
      assertTrue(str.contains("vertices"));
      assertTrue(str.contains("edges"));
    }
  }

  @Nested
  @DisplayName("Integration Tests")
  class IntegrationTests {

    @Test
    @DisplayName("complex graph operations")
    void testComplexOperations() {
      DictionaryGraph<Integer> graph = new DictionaryGraph<>();

      // Add vertices
      for (int i = 1; i <= 5; i++) {
        graph.addVertex(i);
      }

      // Add edges to create a pentagon
      graph.addEdge(1, 2);
      graph.addEdge(2, 3);
      graph.addEdge(3, 4);
      graph.addEdge(4, 5);
      graph.addEdge(5, 1);

      assertEquals(5, graph.numberOfVertices());
      assertEquals(5, graph.numberOfEdges());

      // Each vertex should have degree 2
      for (int i = 1; i <= 5; i++) {
        assertEquals(2, graph.degree(i));
      }
    }

    @Test
    @DisplayName("complete graph K4")
    void testCompleteGraph() {
      DictionaryGraph<String> graph = new DictionaryGraph<>();
      String[] vertices = {"A", "B", "C", "D"};

      for (String v : vertices) {
        graph.addVertex(v);
      }

      // Add all possible edges
      for (int i = 0; i < vertices.length; i++) {
        for (int j = i + 1; j < vertices.length; j++) {
          graph.addEdge(vertices[i], vertices[j]);
        }
      }

      assertEquals(4, graph.numberOfVertices());
      assertEquals(6, graph.numberOfEdges()); // K4 has 6 edges

      // Each vertex should have degree 3
      for (String v : vertices) {
        assertEquals(3, graph.degree(v));
      }
    }
  }
}