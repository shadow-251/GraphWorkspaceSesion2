package org.uma.ed.datastructures.graph;


import java.util.*;

/**
 * Class for undirected graphs implemented with a dictionary
 *
 * @param <V> Type for vertices in graph
 *
 * @author Joaquín Ballesteros, Data Structures, Grado en Informática. UMA.
 */
public class DictionaryGraph<V> implements Graph<V> {
    // dictionary with keys as vertices in Graph and values as adjacent vertices
    private final Map<V, Set<V>> adjacentsOf;

    /**
     * Creates an empty graph.
     */
    public DictionaryGraph() {
        adjacentsOf = new HashMap<>();
    }

    /**
     * Creates an empty graph.
     *
     * @param <V> Type for vertices in graph.
     *
     * @return An empty DictionaryGraph.
     */
    public static <V> DictionaryGraph<V> empty() {
        return new DictionaryGraph<>();
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return adjacentsOf.size()==0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addVertex(V vertex) {
        adjacentsOf.put(vertex,adjacentsOf.getOrDefault(vertex,new HashSet<>()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addEdge(V vertex1, V vertex2) {
        if(!adjacentsOf.containsKey(vertex1)||!adjacentsOf.containsKey(vertex2)){
            throw new GraphException("No existe algún vertice.");
        }
        adjacentsOf.get(vertex1).add(vertex2);
        adjacentsOf.get(vertex2).add(vertex1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteEdge(V vertex1, V vertex2) {
        if(!adjacentsOf.containsKey(vertex1)||!adjacentsOf.containsKey(vertex2)){
        }else{
            adjacentsOf.get(vertex1).remove(vertex2);
            adjacentsOf.get(vertex2).remove(vertex1);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteVertex(V vertex) {
        if(!adjacentsOf.containsKey(vertex)){
        }else{
            for(V v:successors(vertex)){
                adjacentsOf.get(v).remove(vertex);
            }
            adjacentsOf.remove(vertex);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<V> vertices() {
        return Set.copyOf(adjacentsOf.keySet());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Edge<V>> edges() {
        Set<Edge<V>> sol=new HashSet<>();
        for(var set: adjacentsOf.entrySet()){
            V v=set.getKey();
            for(V aux: set.getValue()){
                sol.add(new Edge<>(v,aux));
            }
        }
        return sol;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int numberOfVertices() {
        return adjacentsOf.size();
    }


    @Override
    public int numberOfEdges() {
        return edges().size();
    }

    /**
     * Returns the successors of a vertex in graph (i.e. vertices to which there is an edge from given vertex).
     *
     * @param vertex vertex for which we want to obtain its successors.
     *
     * @return Successors of a vertex.
     */

    public Set<V> successors(V vertex) {
        Set<V> conjunto=adjacentsOf.get(vertex);
        if(conjunto==null) throw new GraphException("No existe el vertice");
        return conjunto;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int degree(V vertex) {
        Set<V> conjunto=adjacentsOf.get(vertex);
        return conjunto!=null? conjunto.size():0;
    }

    @Override
    public String toString() {
        String className = getClass().getSimpleName();

        StringJoiner verticesSJ = new StringJoiner(", ", "vertices(", ")");
        for (V vertex : vertices()) {
            verticesSJ.add(vertex.toString());
        }

        StringJoiner edgesSJ = new StringJoiner(", ", "edges(", ")");
        for (Edge<V> edge : edges()) {
            edgesSJ.add(edge.toString());
        }

        StringJoiner sj = new StringJoiner(", ", className + "(", ")");
        sj.add(verticesSJ.toString());
        sj.add(edgesSJ.toString());
        return sj.toString();
    }

    /**
     * Creates a graph with given vertices and edges.
     *
     * @param vertices vertices to add to graph.
     * @param edges edges to add to graph.
     * @param <V> Type for vertices in graph.
     *
     * @return A DictionaryGraph with given vertices and edges.
     */
    public static <V> DictionaryGraph<V> of(Set<V> vertices, Set<Edge<V>> edges) {
        DictionaryGraph<V> newGraph = new DictionaryGraph<>();
        // Crear el conjunto vacío de adyacentes para cada vértice
        for (V v : vertices) {
            newGraph.adjacentsOf.put(v, new HashSet<>());
        }
        // Añadir las aristas
        for (Edge<V> edge : edges) {
            V v1 = edge.vertex1();
            V v2 = edge.vertex2();
            // Como es no dirigido, conectar en ambas direcciones
            newGraph.adjacentsOf.get(v1).add(v2);
            newGraph.adjacentsOf.get(v2).add(v1);
        }
        return newGraph;
    }

    /**
     * Creates a graph with same vertices and edges as given graph.
     *
     * @param graph Graph to copy.
     * @param <V> Type for vertices in graph.
     *
     * @return A DictionaryGraph with same vertices and edges as given graph.
     */
    public static <V> DictionaryGraph<V> copyOf(Graph<V> graph) {
        DictionaryGraph newGraph=new DictionaryGraph();
        for(V v:graph.vertices()){
            newGraph.adjacentsOf.put(v,graph.successors(v));
        }
        return newGraph;
    }
}