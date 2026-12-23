import java.util.*;

/**
 * An undirected, weighted graph plus the three algorithms the app visualizes:
 * BFS, DFS and Dijkstra's shortest path.
 *
 * Each algorithm returns a list of Steps (instead of just a final answer) so the
 * GUI can replay the algorithm one step at a time.
 */
public class Graph {

    /** A vertex. Its id is also its index, so ids are always 0, 1, 2, ... */
    public static final class Node {
        public final int id;
        public final String label;
        public final int x, y; // position on screen (only used by the GUI)

        Node(int id, String label, int x, int y) {
            this.id = id;
            this.label = label;
            this.x = x;
            this.y = y;
        }
    }

    /** An undirected edge between nodes a and b. */
    public static final class Edge {
        public final int a, b;
        public final int weight;

        Edge(int a, int b, int weight) {
            this.a = a;
            this.b = b;
            this.weight = weight;
        }

        public boolean connects(int u, int v) {
            return (a == u && b == v) || (a == v && b == u);
        }

        public int other(int u) {
            return u == a ? b : a;
        }
    }

    /** One step of an algorithm: "we just visited `node`, arriving from `parent`" (-1 for the start). */
    public record Step(int node, int parent, String message) {}

    /** Result of a shortest-path search. distance is -1 when there is no path. */
    public record PathResult(List<Step> steps, List<Integer> path, int distance) {}

    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();

    // ---------------------------------------------------------------- building

    public Node addNode(int x, int y) {
        int id = nodes.size();
        String label = id < 26 ? String.valueOf((char) ('A' + id)) : "N" + id;
        Node n = new Node(id, label, x, y);
        nodes.add(n);
        return n;
    }

    /**
     * Adds an edge, or replaces the weight if the edge already exists.
     * @throws IllegalArgumentException for unknown nodes, self-loops or non-positive weights
     */
    public Edge addEdge(int a, int b, int weight) {
        if (!hasNode(a) || !hasNode(b)) throw new IllegalArgumentException("Unknown node");
        if (a == b) throw new IllegalArgumentException("Self-loops are not allowed");
        if (weight <= 0) throw new IllegalArgumentException("Weight must be positive");
        Edge existing = findEdge(a, b);
        Edge e = new Edge(a, b, weight);
        if (existing != null) edges.remove(existing);
        edges.add(e);
        return e;
    }

    public void clear() {
        nodes.clear();
        edges.clear();
    }

    // ----------------------------------------------------------------- queries

    public boolean hasNode(int id) {
        return id >= 0 && id < nodes.size();
    }

    public List<Node> nodes() {
        return Collections.unmodifiableList(nodes);
    }

    public List<Edge> edges() {
        return Collections.unmodifiableList(edges);
    }

    public String label(int id) {
        return nodes.get(id).label;
    }

    public Edge findEdge(int u, int v) {
        for (Edge e : edges) if (e.connects(u, v)) return e;
        return null;
    }

    /** Neighbors of u in increasing id order, so every run gives the same visiting order. */
    public List<Integer> neighbors(int u) {
        List<Integer> result = new ArrayList<>();
        for (Edge e : edges) if (e.a == u || e.b == u) result.add(e.other(u));
        Collections.sort(result);
        return result;
    }

    // -------------------------------------------------------------- algorithms

    /** Breadth-first search: visit nodes in rings of increasing distance (in number of edges). */
    public List<Step> bfs(int start) {
        List<Step> steps = new ArrayList<>();
        if (!hasNode(start)) return steps;

        boolean[] seen = new boolean[nodes.size()];
            // my notes: queue = waiting line, oldest node goes first
        Deque<int[]> queue = new ArrayDeque<>(); // each entry: {node, parent}
        queue.add(new int[]{start, -1});
        seen[start] = true;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int u = current[0], parent = current[1];
            steps.add(new Step(u, parent, parent == -1
                    ? "BFS: start at " + label(u)
                    : "BFS: visit " + label(u) + " (reached from " + label(parent) + ")"));
            // my notes: only add a neighbour if we haven't seen it, so nothing is visited twice
            for (int v : neighbors(u)) {
                if (!seen[v]) {
                    seen[v] = true;
                    queue.add(new int[]{v, u});
                }
            }
        }
        return steps;
    }

    /** Depth-first search: go as deep as possible along one branch before backing up. */
    public List<Step> dfs(int start) {
        List<Step> steps = new ArrayList<>();
        if (!hasNode(start)) return steps;
        dfsVisit(start, -1, new boolean[nodes.size()], steps);
        return steps;
    }

    private void dfsVisit(int u, int parent, boolean[] seen, List<Step> steps) {
        seen[u] = true;
        steps.add(new Step(u, parent, parent == -1
                ? "DFS: start at " + label(u)
                : "DFS: visit " + label(u) + " (reached from " + label(parent) + ")"));
        for (int v : neighbors(u)) {
            if (!seen[v]) dfsVisit(v, u, seen, steps);
        }
    }

    /**
     * Dijkstra's algorithm: repeatedly "settle" the unsettled node with the smallest known
     * distance from start. Stops as soon as the target is settled.
     */
    public PathResult dijkstra(int start, int end) {
        List<Step> steps = new ArrayList<>();
        if (!hasNode(start) || !hasNode(end)) return new PathResult(steps, List.of(), -1);

        int n = nodes.size();
        int[] dist = new int[n];
        int[] prev = new int[n];
        boolean[] settled = new boolean[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);

        PriorityQueue<int[]> queue = new PriorityQueue<>(Comparator.comparingInt(entry -> entry[0]));
        dist[start] = 0;
        queue.add(new int[]{0, start}); // {distance, node}

        while (!queue.isEmpty()) {
            int[] top = queue.poll();
            int d = top[0], u = top[1];
            if (settled[u]) continue; // stale queue entry, a shorter route was already found
            settled[u] = true;
            steps.add(new Step(u, prev[u], "Dijkstra: settle " + label(u) + " at distance " + d));
            if (u == end) break;

            for (Edge e : edges) {
                if (e.a != u && e.b != u) continue;
                int v = e.other(u);
                if (!settled[v] && d + e.weight < dist[v]) {
                    dist[v] = d + e.weight;
                    prev[v] = u;
                    queue.add(new int[]{dist[v], v});
                }
            }
        }

        if (dist[end] == Integer.MAX_VALUE) return new PathResult(steps, List.of(), -1);

        LinkedList<Integer> path = new LinkedList<>();
        for (int at = end; at != -1; at = prev[at]) path.addFirst(at);
        return new PathResult(steps, path, dist[end]);
    }
}
