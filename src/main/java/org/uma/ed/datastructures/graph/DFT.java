package org.uma.ed.datastructures.graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Stack;

public class DFT<V> {
    private final List<V> traversal; // traversal

    public DFT(Traversable<V> graph, V source) {
        traversal=new ArrayList<>();
        Stack<V> pila=new Stack<>();
        traversal.add(source);
        pila.addAll(graph.successors(source));
        while(!pila.empty()){
            V elm=pila.pop();
            if(!traversal.contains(elm)){
                traversal.add(elm);
                pila.addAll(graph.successors(elm));
            }
        }
    }
    public static <V> DFT<V> of(Traversable<V> graph, V source) {
        return new DFT<>(graph, source);
    }

    public List<V> traversal() {
        return traversal;
    }
}
