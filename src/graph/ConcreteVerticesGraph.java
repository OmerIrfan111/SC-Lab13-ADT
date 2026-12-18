/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertex set is
    //     { v.getLabel() : v in vertices }, and which has an edge from
    //     v.getLabel() to t with weight w exactly when v.getTargets() maps
    //     t to w.
    //
    // Representation invariant:
    //   - vertices != null and contains no null element
    //   - no two Vertex objects in vertices have the same label
    //   - for every Vertex v in vertices, every key of v.getTargets() is the
    //     label of some Vertex in vertices, and every value is > 0
    //
    // Safety from rep exposure:
    //   - the field is private and final
    //   - Vertex is mutable, but Vertex objects are created only inside this
    //     class and are never returned to clients
    //   - vertices() builds and returns a new unmodifiable set of labels
    //     (Strings are immutable)
    //   - sources() and targets() build and return new HashMap objects
    //   - Vertex.getTargets() itself returns a copy, so even this class cannot
    //     accidentally alias a vertex's internal map

    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Assert the rep invariant. */
    private void checkRep() {
        assert vertices != null : "vertices list is null";
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "null vertex";
            assert labels.add(v.getLabel()) : "duplicate vertex label: " + v.getLabel();
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> edge : v.getTargets().entrySet()) {
                assert labels.contains(edge.getKey()) : "edge to unknown vertex: " + edge.getKey();
                assert edge.getValue() > 0 : "non-positive edge weight: " + edge.getValue();
            }
        }
    }

    /** @return the Vertex with the given label, or null if there is none */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    /** @return the Vertex with the given label, creating it if necessary */
    private Vertex findOrCreate(String label) {
        Vertex v = find(label);
        if (v == null) {
            v = new Vertex(label);
            vertices.add(v);
        }
        return v;
    }

    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("vertex labels must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous;
        if (weight == 0) {
            Vertex src = find(source);
            previous = (src == null) ? 0 : src.removeTarget(target);
        } else {
            Vertex src = findOrCreate(source);
            findOrCreate(target);
            previous = src.setTarget(target, weight);
        }
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            int w = v.getWeightTo(target);
            if (w > 0) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return (v == null) ? new HashMap<>() : v.getTargets();
    }

    /**
     * @return a human-readable representation of this graph, one line per
     *         vertex in the form "label -> {target=weight, ...}"
     */
    @Override public String toString() {
        List<Vertex> sorted = new ArrayList<>(vertices);
        sorted.sort((a, b) -> a.getLabel().compareTo(b.getLabel()));
        StringBuilder sb = new StringBuilder();
        for (Vertex v : sorted) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(v);
        }
        return sb.toString();
    }

}

/**
 * Mutable. A labelled vertex together with its outgoing weighted edges.
 *
 * <p>This class is internal to the rep of ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex named 'label' that has an outgoing
    //     edge to t with weight w for every entry (t, w) in 'targets'
    //
    // Representation invariant:
    //   label != null; targets != null; targets has no null keys and every
    //   value is > 0
    //
    // Safety from rep exposure:
    //   both fields are private and final; label is an immutable String;
    //   getTargets() returns a new copy of the map, never 'targets' itself

    /**
     * Create a vertex with no outgoing edges.
     *
     * @param label label of the vertex, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }

    /** Assert the rep invariant. */
    private void checkRep() {
        assert label != null;
        assert targets != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() != null && e.getValue() > 0;
        }
    }

    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }

    /** @return a new map from each target label to the weight of the edge to it */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * @param target a label
     * @return weight of the edge from this vertex to target, or 0 if none
     */
    public int getWeightTo(String target) {
        return targets.getOrDefault(target, 0);
    }

    /**
     * Add or update the outgoing edge to target.
     *
     * @param target label of the target vertex, not null
     * @param weight new weight, must be > 0
     * @return previous weight of the edge, or 0 if there was none
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("invalid edge: " + target + ", " + weight);
        }
        Integer previous = targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /**
     * Remove the outgoing edge to target, if present.
     *
     * @param target a label
     * @return previous weight of the edge, or 0 if there was none
     */
    public int removeTarget(String target) {
        Integer previous = targets.remove(target);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** @return this vertex in the form "label -> {target=weight, ...}" */
    @Override public String toString() {
        return label + " -> " + new TreeMap<>(targets);
    }

}
