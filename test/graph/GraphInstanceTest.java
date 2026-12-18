/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    // add(vertex):
    //   graph: empty, non-empty
    //   vertex: new label, label already in graph
    //   result: true, false
    //
    // set(source, target, weight):
    //   weight: 0, > 0
    //   edge before call: absent, present
    //   source/target: both already vertices, one or both new, source == target
    //   result: 0 (no previous edge), previous weight
    //
    // remove(vertex):
    //   vertex: in graph, not in graph
    //   vertex has: no edges, outgoing edges, incoming edges, both
    //   result: true, false
    //
    // vertices():
    //   graph: empty, one vertex, many vertices
    //   result is unmodifiable (client cannot mutate the graph through it)
    //
    // sources(target) / targets(source):
    //   label: not in graph, in graph with 0 edges, with 1 edge, with >1 edges
    //   self-loop present / absent
    //   mutating the returned map does not change the graph

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // ---------------- add ----------------

    // covers: empty graph, new label, result true
    @Test
    public void testAddNewVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected add to return true for new vertex", graph.add("A"));
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: non-empty graph, label already present, result false
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse("expected add to return false for duplicate", graph.add("A"));
        assertEquals("graph must not be modified by duplicate add",
                Set.of("A"), graph.vertices());
    }

    // covers: non-empty graph, several new labels
    @Test
    public void testAddMultipleVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));
        assertEquals(Set.of("A", "B", "C"), graph.vertices());
    }

    // ---------------- set ----------------

    // covers: weight > 0, edge absent, both vertices new, result 0
    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals("expected 0 when there was no edge", 0, graph.set("A", "B", 5));
        assertEquals(Set.of("A", "B"), graph.vertices());
        assertEquals(Map.of("B", 5), graph.targets("A"));
        assertEquals(Map.of("A", 5), graph.sources("B"));
    }

    // covers: weight > 0, edge absent, both vertices already present
    @Test
    public void testSetNewEdgeExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 3));
        assertEquals(Set.of("A", "B"), graph.vertices());
        assertEquals(Map.of("B", 3), graph.targets("A"));
    }

    // covers: weight > 0, edge present, result previous weight
    @Test
    public void testSetUpdateEdgeWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        assertEquals("expected previous weight", 5, graph.set("A", "B", 10));
        assertEquals(Map.of("B", 10), graph.targets("A"));
        assertEquals(Map.of("A", 10), graph.sources("B"));
    }

    // covers: weight 0, edge present, result previous weight
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 7);
        assertEquals(7, graph.set("A", "B", 0));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("B"));
        assertEquals("vertices must stay after edge removal",
                Set.of("A", "B"), graph.vertices());
    }

    // covers: weight 0, edge absent, vertices new -> graph not modified
    @Test
    public void testSetZeroNoEdgeDoesNotModify() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("X", "Y", 0));
        assertEquals("graph must not be modified", Collections.emptySet(), graph.vertices());
    }

    // covers: edges are directed (A->B does not imply B->A)
    @Test
    public void testSetIsDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        assertEquals(Collections.emptyMap(), graph.targets("B"));
        assertEquals(Collections.emptyMap(), graph.sources("A"));
        assertEquals(0, graph.set("B", "A", 2));
        assertEquals(Map.of("B", 4), graph.targets("A"));
        assertEquals(Map.of("A", 2), graph.targets("B"));
    }

    // covers: source == target (self-loop)
    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 1));
        assertEquals(Set.of("A"), graph.vertices());
        assertEquals(Map.of("A", 1), graph.targets("A"));
        assertEquals(Map.of("A", 1), graph.sources("A"));
    }

    // ---------------- remove ----------------

    // covers: vertex in graph with no edges, result true
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertTrue(graph.remove("A"));
        assertEquals(Set.of("B"), graph.vertices());
    }

    // covers: vertex not in graph, result false, graph unchanged
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse(graph.remove("Z"));
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: vertex with outgoing and incoming edges
    @Test
    public void testRemoveVertexRemovesItsEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("B", "C", 2);
        graph.set("C", "A", 3);
        assertTrue(graph.remove("B"));
        assertEquals(Set.of("A", "C"), graph.vertices());
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("C"));
        assertEquals("unrelated edge must remain", Map.of("A", 3), graph.targets("C"));
    }

    // covers: vertex with a self-loop
    @Test
    public void testRemoveVertexWithSelfLoop() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "A", 5);
        assertTrue(graph.remove("A"));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // ---------------- vertices ----------------

    // covers: returned set cannot be used to mutate the graph
    @Test
    public void testVerticesCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        Set<String> vs = graph.vertices();
        try {
            vs.add("B");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable view is an acceptable defence
        }
        assertEquals("graph must not change through vertices()", Set.of("A"), graph.vertices());
    }

    // ---------------- sources / targets ----------------

    // covers: label not in graph
    @Test
    public void testSourcesTargetsMissingVertex() {
        Graph<String> graph = emptyInstance();
        assertEquals(Collections.emptyMap(), graph.sources("Q"));
        assertEquals(Collections.emptyMap(), graph.targets("Q"));
    }

    // covers: vertex with more than one incoming edge
    @Test
    public void testSourcesMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "C", 1);
        graph.set("B", "C", 2);
        graph.set("C", "D", 3);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        assertEquals(expected, graph.sources("C"));
    }

    // covers: vertex with more than one outgoing edge
    @Test
    public void testTargetsMultiple() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        graph.set("A", "C", 6);
        graph.set("D", "A", 1);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 4);
        expected.put("C", 6);
        assertEquals(expected, graph.targets("A"));
    }

    // covers: returned maps cannot be used to mutate the graph
    @Test
    public void testSourcesTargetsCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 2);
        try {
            graph.targets("A").put("C", 9);
        } catch (UnsupportedOperationException e) {
            // acceptable
        }
        try {
            graph.sources("B").clear();
        } catch (UnsupportedOperationException e) {
            // acceptable
        }
        assertEquals(Map.of("B", 2), graph.targets("A"));
        assertEquals(Map.of("A", 2), graph.sources("B"));
        assertEquals(new HashSet<>(Set.of("A", "B")), graph.vertices());
    }

}
