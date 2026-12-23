import java.util.List;

/**
 * Plain-Java tests (no libraries needed). Run with assertions enabled:
 *   java -ea -cp out GraphTest
 */
public class GraphTest {

    private static int passed = 0;

    public static void main(String[] args) {
        bfsVisitsLevelByLevel();
        dfsGoesDeepFirst();
        dijkstraFindsShortestPath();
        dijkstraPrefersCheaperLongerRoute();
        dijkstraReportsNoPath();
        startEqualsEnd();
        graphRejectsBadEdges();
        duplicateEdgeUpdatesWeight();
        System.out.println("All " + passed + " tests passed.");
    }

    /** Tree:  0 - 1 - 3
     *          \
     *           2 - 4          */
    private static Graph tree() {
        Graph g = new Graph();
        for (int i = 0; i < 5; i++) g.addNode(i * 10, i * 10);
        g.addEdge(0, 1, 1);
        g.addEdge(0, 2, 1);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 4, 1);
        return g;
    }

    /** The same graph that the "Load Sample" button creates. */
    private static Graph sample() {
        Graph g = new Graph();
        for (int i = 0; i < 7; i++) g.addNode(i, i);
        int[][] edges = {{0, 1, 4}, {0, 2, 2}, {1, 3, 5}, {2, 3, 8}, {2, 4, 10},
                {3, 4, 2}, {3, 5, 6}, {4, 5, 3}, {3, 6, 3}, {6, 5, 4}};
        for (int[] e : edges) g.addEdge(e[0], e[1], e[2]);
        return g;
    }

    private static List<Integer> order(List<Graph.Step> steps) {
        return steps.stream().map(Graph.Step::node).toList();
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("FAILED: " + name);
        passed++;
    }

    static void bfsVisitsLevelByLevel() {
        check(order(tree().bfs(0)).equals(List.of(0, 1, 2, 3, 4)), "BFS order on tree");
    }

    static void dfsGoesDeepFirst() {
        check(order(tree().dfs(0)).equals(List.of(0, 1, 3, 2, 4)), "DFS order on tree");
        check(!order(sample().bfs(0)).equals(order(sample().dfs(0))), "BFS and DFS differ on sample");
    }

    static void dijkstraFindsShortestPath() {
        Graph.PathResult r = sample().dijkstra(0, 5);
        check(r.distance() == 14, "distance A to F is 14");
        check(r.path().equals(List.of(0, 1, 3, 4, 5)), "path A-B-D-E-F");
    }

    static void dijkstraPrefersCheaperLongerRoute() {
        // direct edge costs 10, but going through the middle costs 1 + 1 = 2
        Graph g = new Graph();
        for (int i = 0; i < 3; i++) g.addNode(i, i);
        g.addEdge(0, 2, 10);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        Graph.PathResult r = g.dijkstra(0, 2);
        check(r.distance() == 2 && r.path().equals(List.of(0, 1, 2)), "cheaper two-hop route wins");
    }

    static void dijkstraReportsNoPath() {
        Graph g = new Graph();
        g.addNode(0, 0);
        g.addNode(1, 1);
        Graph.PathResult r = g.dijkstra(0, 1);
        check(r.distance() == -1 && r.path().isEmpty(), "disconnected nodes have no path");
    }

    static void startEqualsEnd() {
        Graph.PathResult r = sample().dijkstra(3, 3);
        check(r.distance() == 0 && r.path().equals(List.of(3)), "path from a node to itself");
    }

    static void graphRejectsBadEdges() {
        Graph g = new Graph();
        g.addNode(0, 0);
        g.addNode(1, 1);
        for (int[] bad : new int[][]{{0, 0, 1}, {0, 5, 1}, {0, 1, 0}, {0, 1, -3}}) {
            try {
                g.addEdge(bad[0], bad[1], bad[2]);
                check(false, "should reject edge " + java.util.Arrays.toString(bad));
            } catch (IllegalArgumentException expected) {
                passed++;
            }
        }
    }

    static void duplicateEdgeUpdatesWeight() {
        Graph g = new Graph();
        g.addNode(0, 0);
        g.addNode(1, 1);
        g.addEdge(0, 1, 5);
        g.addEdge(1, 0, 9);
        check(g.edges().size() == 1 && g.findEdge(0, 1).weight == 9, "duplicate edge replaces weight");
    }
}
