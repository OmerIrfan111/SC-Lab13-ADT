/* Lab 13 demo: exercises both Graph<String> implementations. */
package graph;
public class GraphDemo {
  public static void main(String[] args) {
    for (Graph<String> g : java.util.List.<Graph<String>>of(new ConcreteEdgesGraph(), new ConcreteVerticesGraph())) {
      System.out.println("=== " + g.getClass().getSimpleName() + " ===");
      System.out.println("add(\"A\")            -> " + g.add("A"));
      System.out.println("add(\"A\") again      -> " + g.add("A"));
      System.out.println("set(A, B, 5)        -> " + g.set("A", "B", 5));
      System.out.println("set(A, C, 2)        -> " + g.set("A", "C", 2));
      System.out.println("set(C, B, 4)        -> " + g.set("C", "B", 4));
      System.out.println("set(A, B, 10)       -> " + g.set("A", "B", 10) + "   (previous weight)");
      System.out.println("vertices()          -> " + new java.util.TreeSet<>(g.vertices()));
      System.out.println("targets(A)          -> " + new java.util.TreeMap<>(g.targets("A")));
      System.out.println("sources(B)          -> " + new java.util.TreeMap<>(g.sources("B")));
      System.out.println("toString():\n" + g);
      System.out.println("set(A, C, 0)        -> " + g.set("A", "C", 0) + "   (edge removed)");
      System.out.println("remove(\"B\")         -> " + g.remove("B"));
      System.out.println("remove(\"Z\")         -> " + g.remove("Z"));
      System.out.println("toString():\n" + g + "\n");
    }
    Edge e = new Edge("A", "B", 3);
    System.out.println("Edge: getSource()=" + e.getSource() + ", getTarget()=" + e.getTarget() + ", getWeight()=" + e.getWeight() + ", toString()=" + e);
    try { new Edge("A", "B", -1); } catch (IllegalArgumentException ex) { System.out.println("new Edge(A, B, -1) -> IllegalArgumentException: " + ex.getMessage()); }
  }
}
