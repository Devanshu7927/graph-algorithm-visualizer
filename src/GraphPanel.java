import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * The drawing area. It owns a Graph, reacts to mouse clicks, and replays the
 * steps of an algorithm with a Swing Timer so you can watch it work.
 */
public class GraphPanel extends JPanel {

    /** What a mouse click does. */
    public enum Mode { ADD_NODE, ADD_EDGE, SET_START, SET_END }

    public enum Algorithm { BFS, DFS, DIJKSTRA }

    private static final int RADIUS = 22;

    private static final Color EDGE_DEFAULT = new Color(156, 163, 175);
    private static final Color EDGE_VISITED = new Color(59, 130, 246);
    private static final Color EDGE_PATH = new Color(22, 163, 74);
    private static final Color NODE_DEFAULT = new Color(229, 231, 235);
    private static final Color NODE_VISITED = new Color(147, 197, 253);
    private static final Color NODE_CURRENT = new Color(168, 85, 247);
    private static final Color NODE_PATH = new Color(134, 239, 172);

    private final Graph graph = new Graph();
    private Mode mode = Mode.ADD_NODE;
    private int pendingEdgeFrom = -1;
    private int startId = -1, endId = -1, currentId = -1;

    // what the visualization has drawn so far
    private final Set<Integer> visited = new HashSet<>();
    private final Set<Integer> pathNodes = new HashSet<>();
    private final Set<Graph.Edge> visitedEdges = new HashSet<>();
    private final Set<Graph.Edge> pathEdges = new HashSet<>();

    // the animation
    private final javax.swing.Timer timer;
    private List<Graph.Step> steps = List.of();
    private int stepIndex;
    private Algorithm running;
    private List<Integer> finalPath = List.of();
    private int finalDistance = -1;

    private Consumer<String> statusListener = s -> {};

    public GraphPanel() {
        setPreferredSize(new Dimension(900, 560));
        setBackground(Color.WHITE);
        timer = new javax.swing.Timer(700, e -> tick());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getPoint());
            }
        });
        status("Click the canvas to add nodes, or press 'Load Sample'.");
    }

    // ------------------------------------------------------------ public API

    public void setStatusListener(Consumer<String> listener) {
        this.statusListener = listener;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        pendingEdgeFrom = -1;
        repaint();
        switch (mode) {
            case ADD_NODE -> status("Add Node: click an empty spot to place a node.");
            case ADD_EDGE -> status("Add Edge: click two nodes to connect them.");
            case SET_START -> status("Set Start: click the node where the algorithm should begin.");
            case SET_END -> status("Set End: click the destination node (used by Dijkstra).");
        }
    }

    public void setDelay(int millis) {
        timer.setDelay(millis);
    }

    public Graph graph() {
        return graph;
    }

    public void setStart(int id) {
        startId = graph.hasNode(id) ? id : -1;
        resetVisualization();
    }

    public void setEnd(int id) {
        endId = graph.hasNode(id) ? id : -1;
        resetVisualization();
    }

    public void addEdge(int a, int b, int weight) {
        graph.addEdge(a, b, weight);
        resetVisualization();
    }

    public void clearAll() {
        timer.stop();
        graph.clear();
        startId = endId = pendingEdgeFrom = -1;
        resetVisualization();
        status("Cleared. Click the canvas to add nodes.");
    }

    /** Loads a small example graph so you can try the algorithms straight away. */
    public void loadSample() {
        clearAll();
        int[][] pos = {{100, 280}, {260, 130}, {260, 430}, {450, 250}, {620, 430}, {790, 280}, {620, 110}};
        for (int[] p : pos) graph.addNode(p[0], p[1]);
        int[][] edges = {{0, 1, 4}, {0, 2, 2}, {1, 3, 5}, {2, 3, 8}, {2, 4, 10},
                {3, 4, 2}, {3, 5, 6}, {4, 5, 3}, {3, 6, 3}, {6, 5, 4}};
        for (int[] e : edges) graph.addEdge(e[0], e[1], e[2]);
        startId = 0;
        endId = 5;
        resetVisualization();
        status("Sample loaded: start = A, end = F. Try 'Run BFS' or 'Shortest Path'.");
    }

    /**
     * Runs an algorithm from the current start node.
     * @param animate true to replay step by step, false to jump straight to the final picture
     */
    public void run(Algorithm algorithm, boolean animate) {
        timer.stop();
        resetVisualization();

        if (graph.nodes().isEmpty()) {
            status("Add some nodes first (or press 'Load Sample').");
            return;
        }
        if (startId < 0) {
            status("Pick a start node first: choose 'Set Start' and click a node.");
            return;
        }
        if (algorithm == Algorithm.DIJKSTRA && endId < 0) {
            status("Dijkstra needs an end node: choose 'Set End' and click a node.");
            return;
        }

        running = algorithm;
        switch (algorithm) {
            case BFS -> steps = graph.bfs(startId);
            case DFS -> steps = graph.dfs(startId);
            case DIJKSTRA -> {
                Graph.PathResult result = graph.dijkstra(startId, endId);
                steps = result.steps();
                finalPath = result.path();
                finalDistance = result.distance();
            }
        }
        stepIndex = 0;

        if (animate) {
            timer.start();
        } else {
            while (stepIndex < steps.size()) applyStep(steps.get(stepIndex++));
            finish();
        }
    }

    // -------------------------------------------------------- animation logic

    private void tick() {
        if (stepIndex < steps.size()) {
            applyStep(steps.get(stepIndex++));
        } else {
            timer.stop();
            finish();
        }
    }

    private void applyStep(Graph.Step step) {
        currentId = step.node();
        visited.add(step.node());
        if (step.parent() >= 0) {
            Graph.Edge edge = graph.findEdge(step.parent(), step.node());
            if (edge != null) visitedEdges.add(edge);
        }
        status(step.message());
        repaint();
    }

    private void finish() {
        currentId = -1;
        if (running == Algorithm.DIJKSTRA) {
            if (finalPath.isEmpty()) {
                status("No path exists from " + graph.label(startId) + " to " + graph.label(endId) + ".");
            } else {
                pathNodes.addAll(finalPath);
                for (int i = 0; i + 1 < finalPath.size(); i++) {
                    pathEdges.add(graph.findEdge(finalPath.get(i), finalPath.get(i + 1)));
                }
                StringBuilder sb = new StringBuilder("Shortest path: ");
                for (int i = 0; i < finalPath.size(); i++) {
                    if (i > 0) sb.append(" -> ");
                    sb.append(graph.label(finalPath.get(i)));
                }
                status(sb.append("   (total distance ").append(finalDistance).append(")").toString());
            }
        } else {
            status("Done: " + (running == Algorithm.BFS ? "BFS" : "DFS") + " visited " + visited.size() + " node(s).");
        }
        repaint();
    }

    private void resetVisualization() {
        timer.stop();
        steps = List.of();
        stepIndex = 0;
        running = null;
        currentId = -1;
        finalPath = List.of();
        finalDistance = -1;
        visited.clear();
        pathNodes.clear();
        visitedEdges.clear();
        pathEdges.clear();
        repaint();
    }

    // ------------------------------------------------------------ mouse input

    private void handleClick(Point p) {
        int hit = nodeAt(p);
        switch (mode) {
            case ADD_NODE -> {
                if (hit < 0) {
                    Graph.Node n = graph.addNode(p.x, p.y);
                    resetVisualization();
                    status("Added node " + n.label + ".");
                }
            }
            case ADD_EDGE -> handleEdgeClick(hit);
            case SET_START -> {
                if (hit >= 0) {
                    setStart(hit);
                    status("Start node = " + graph.label(hit));
                }
            }
            case SET_END -> {
                if (hit >= 0) {
                    setEnd(hit);
                    status("End node = " + graph.label(hit));
                }
            }
        }
    }

    private void handleEdgeClick(int hit) {
        if (hit < 0) {
            pendingEdgeFrom = -1;
            repaint();
            return;
        }
        if (pendingEdgeFrom < 0) {
            pendingEdgeFrom = hit;
            status("Now click the second node for the edge from " + graph.label(hit) + ".");
        } else if (pendingEdgeFrom == hit) {
            pendingEdgeFrom = -1; // clicked the same node twice: cancel
            status("Edge cancelled.");
        } else {
            int from = pendingEdgeFrom;
            pendingEdgeFrom = -1;
            int weight = askWeight();
            if (weight > 0) {
                addEdge(from, hit, weight);
                status("Added edge " + graph.label(from) + " - " + graph.label(hit) + " (weight " + weight + ").");
            }
        }
        repaint();
    }

    private int askWeight() {
        String input = JOptionPane.showInputDialog(this, "Edge weight (positive whole number):", "1");
        if (input == null) return -1; // user pressed Cancel
        try {
            int w = Integer.parseInt(input.trim());
            if (w > 0) return w;
        } catch (NumberFormatException ignored) {
            // fall through to the message below
        }
        status("Weight must be a positive whole number. Edge not added.");
        return -1;
    }

    private int nodeAt(Point p) {
        for (Graph.Node n : graph.nodes()) {
            if (p.distance(n.x, n.y) <= RADIUS) return n.id;
        }
        return -1;
    }

    private void status(String message) {
        statusListener.accept(message);
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (Graph.Edge e : graph.edges()) drawEdge(g, e);
        for (Graph.Node n : graph.nodes()) drawNode(g, n);
    }

    private void drawEdge(Graphics2D g, Graph.Edge e) {
        Graph.Node a = graph.nodes().get(e.a), b = graph.nodes().get(e.b);
        if (pathEdges.contains(e)) {
            g.setColor(EDGE_PATH);
            g.setStroke(new BasicStroke(6f));
        } else if (visitedEdges.contains(e)) {
            g.setColor(EDGE_VISITED);
            g.setStroke(new BasicStroke(4f));
        } else {
            g.setColor(EDGE_DEFAULT);
            g.setStroke(new BasicStroke(2f));
        }
        g.drawLine(a.x, a.y, b.x, b.y);

        // weight label with a white background so it stays readable on top of the line
        String text = String.valueOf(e.weight);
        FontMetrics fm = g.getFontMetrics();
        int mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2;
        int w = fm.stringWidth(text) + 10, h = fm.getHeight();
        g.setColor(Color.WHITE);
        g.fillRoundRect(mx - w / 2, my - h / 2, w, h, 8, 8);
        g.setColor(new Color(55, 65, 81));
        g.drawString(text, mx - fm.stringWidth(text) / 2, my + fm.getAscent() / 2 - 1);
    }

    private void drawNode(Graphics2D g, Graph.Node n) {
        Color fill = NODE_DEFAULT;
        if (pathNodes.contains(n.id)) fill = NODE_PATH;
        else if (visited.contains(n.id)) fill = NODE_VISITED;
        if (n.id == currentId) fill = NODE_CURRENT;

        g.setColor(fill);
        g.fillOval(n.x - RADIUS, n.y - RADIUS, 2 * RADIUS, 2 * RADIUS);

        Color outline = new Color(75, 85, 99);
        float width = 2f;
        if (n.id == pendingEdgeFrom) { outline = new Color(234, 179, 8); width = 4f; }
        else if (n.id == startId) { outline = new Color(22, 163, 74); width = 4f; }
        else if (n.id == endId) { outline = new Color(220, 38, 38); width = 4f; }
        g.setColor(outline);
        g.setStroke(new BasicStroke(width));
        g.drawOval(n.x - RADIUS, n.y - RADIUS, 2 * RADIUS, 2 * RADIUS);

        g.setFont(getFont().deriveFont(Font.BOLD, 16f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(new Color(17, 24, 39));
        g.drawString(n.label, n.x - fm.stringWidth(n.label) / 2, n.y + fm.getAscent() / 2 - 2);

        String tag = n.id == startId ? "START" : n.id == endId ? "END" : null;
        if (tag != null) {
            g.setFont(getFont().deriveFont(Font.BOLD, 11f));
            fm = g.getFontMetrics();
            g.setColor(n.id == startId ? new Color(22, 163, 74) : new Color(220, 38, 38));
            g.drawString(tag, n.x - fm.stringWidth(tag) / 2, n.y + RADIUS + 14);
        }
        g.setFont(getFont());
    }
}
