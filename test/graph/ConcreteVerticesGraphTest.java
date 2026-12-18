/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph: empty, vertices without edges, vertices with edges
    //   result has one line per vertex with its outgoing edges

    @Test
    public void testToStringEmpty() {
        assertEquals("", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = emptyInstance();
        graph.add("B");
        graph.add("A");
        assertEquals("A -> {}\nB -> {}", graph.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        graph.set("A", "C", 2);
        assertEquals("A -> {B=5, C=2}\nB -> {}\nC -> {}", graph.toString());
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   constructor: valid label; null label
    //   setTarget(): new target (returns 0), existing target (returns old weight),
    //                invalid weight
    //   removeTarget(): present target, absent target
    //   getTargets(): empty, non-empty; returned map is a copy
    //   getWeightTo(): present, absent
    //   toString(): format "label -> {target=weight, ...}"

    @Test
    public void testVertexNew() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertEquals(Collections.emptyMap(), v.getTargets());
        assertEquals(0, v.getWeightTo("B"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetAndUpdateTarget() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 4));
        assertEquals(4, v.setTarget("B", 9));
        assertEquals(9, v.getWeightTo("B"));
        assertEquals(Map.of("B", 9), v.getTargets());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetTargetZeroWeight() {
        new Vertex("A").setTarget("B", 0);
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        assertEquals(4, v.removeTarget("B"));
        assertEquals(0, v.removeTarget("B"));
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.getTargets().put("C", 2);
        assertEquals(Map.of("B", 1), v.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        v.setTarget("C", 2);
        v.setTarget("B", 1);
        assertEquals("A -> {B=1, C=2}", v.toString());
    }

}
