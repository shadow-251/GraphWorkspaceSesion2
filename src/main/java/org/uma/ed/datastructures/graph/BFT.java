package org.uma.ed.datastructures.graph;


import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

/**
 * This class implements a breadth-first traversal strategy on a data structure that implements the Traversable
 * interface. Breadth-first traversal visits vertices in a graph in the order of their distance from the source vertex,
 * visiting vertices that are closer before the ones that are further away.
 *
 * @param <V> The type of the elements stored in the data structure.
 */
public class BFT<V> {
    private final List<V> traversal; // traversal
    /**
     * Constructs a new BreadthFirstTraversal object.
     *
     * @param traversable The data structure to be traversed.
     * @param source The starting point for the traversal.
     */
    public BFT(Traversable<V> traversable, V source) {
        traversal=new ArrayList<>();
        LinkedList<V> cola=new LinkedList<>();
        cola.add(source);
        while(!cola.isEmpty()){
            V elm=cola.remove();
            if(!traversal.contains(elm)){
                traversal.add(elm);
                for (V suc:traversable.successors(elm)){
                    if(!traversal.contains(suc)){
                        cola.add(suc);
                    }
                }
            }
        }
    }

    /**
     * Creates a breadth-first traversal of a traversable data structure.
     *
     * @param traversable The data structure to be traversed.
     * @param source The starting point for the traversal.
     * @param <V> The type of the elements stored in the data structure.
     *
     * @return A BreadthFirstTraversal object that can be used to perform a breadth-first traversal of the data structure.
     */
    public static <V> BFT<V> of(Traversable<V> traversable, V source) {
        return new BFT<>(traversable, source);
    }
    public List<V> traversal() {
        return traversal;
    }
}