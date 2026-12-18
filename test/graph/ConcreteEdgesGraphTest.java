/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph: empty, vertices without edges, vertices with edges
    //   result lists every vertex and every edge with its weight

    @Test
    public void testToStringEmpty() {
        assertEquals("Vertices: []\nEdges: []", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = emptyInstance();
        graph.add("B");
        graph.add("A");
        assertEquals("Vertices: [A, B]\nEdges: []", graph.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        String s = graph.toString();
        assertTrue(s.contains("Vertices: [A, B]"));
        assertTrue(s.contains("A -> B (5)"));
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   constructor: valid inputs; null source; null target; negative weight;
    //                zero weight (allowed by the spec); source == target
    //   getSource(), getTarget(), getWeight(): return constructor values
    //   toString(): format "source -> target (weight)"

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 3);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(3, e.getWeight());
    }

    @Test
    public void testEdgeSelfLoopAndZeroWeight() {
        Edge e = new Edge("A", "A", 0);
        assertEquals("A", e.getSource());
        assertEquals("A", e.getTarget());
        assertEquals(0, e.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (7)", new Edge("A", "B", 7).toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }

}
