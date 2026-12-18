/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex set is
    //     exactly 'vertices', and which has an edge from e.getSource() to
    //     e.getTarget() with weight e.getWeight() for every Edge e in 'edges'.
    //     Any pair of vertices with no Edge in 'edges' has no edge between them.
    //
    // Representation invariant:
    //   - vertices != null, edges != null, and neither contains null
    //   - for every Edge e in edges: vertices contains e.getSource() and
    //     e.getTarget(), and e.getWeight() > 0
    //   - no two Edges in edges have the same (source, target) pair
    //
    // Safety from rep exposure:
    //   - both fields are private and final, so clients cannot reach or
    //     reassign them
    //   - String and Edge are immutable, so sharing them with clients is safe
    //   - vertices() returns an unmodifiable view, so the client cannot change
    //     the rep through it
    //   - sources() and targets() build and return new HashMap objects that
    //     are not part of the rep
    //   - the edges list is never returned to clients

    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Assert the rep invariant. */
    private void checkRep() {
        assert vertices != null : "vertices set is null";
        assert edges != null : "edges list is null";
        assert !vertices.contains(null) : "null vertex label";
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null : "null edge";
            assert vertices.contains(e.getSource()) : "edge source not a vertex: " + e;
            assert vertices.contains(e.getTarget()) : "edge target not a vertex: " + e;
            assert e.getWeight() > 0 : "edge with non-positive weight: " + e;
            String pair = e.getSource() + "\u0000" + e.getTarget();
            assert seenPairs.add(pair) : "duplicate edge: " + e;
        }
    }

    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("vertex labels must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        if (!vertices.contains(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        vertices.remove(vertex);
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(vertices);
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * @return a human-readable representation of this graph, listing its
     *         vertices followed by its edges, e.g.
     *         "Vertices: [A, B]\nEdges: [A -> B (5)]"
     */
    @Override public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        return "Vertices: " + sortedVertices + "\nEdges: " + edges;
    }

}

/**
 * Immutable. A directed, weighted edge from a source vertex to a target vertex.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the directed edge source -> target whose
    //     weight is 'weight'
    //
    // Representation invariant:
    //   source != null, target != null, weight >= 0
    //
    // Safety from rep exposure:
    //   all fields are private and final; String and int are immutable, so
    //   the getters can return them directly

    /**
     * Create a new edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight weight of the edge, nonnegative
     * @throws IllegalArgumentException if source or target is null, or weight
     *         is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Assert the rep invariant. */
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    /** @return the label of the source vertex of this edge */
    public String getSource() {
        return source;
    }

    /** @return the label of the target vertex of this edge */
    public String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }

    /** @return this edge in the format "source -> target (weight)" */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }

}
