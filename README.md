# Graph Algorithm Visualizer (Java)

A desktop app (Java Swing) that lets you draw a graph and watch **BFS**, **DFS** and
**Dijkstra's shortest path** run step by step. Built to apply ideas from a Discrete
Structures course (graphs, traversal, shortest paths) in working code.

![Screenshot: shortest path from A to F highlighted in green](docs/screenshot.png)

## Features
- Click to add nodes, connect them with weighted edges
- Choose start and end nodes
- Animated **BFS**, **DFS** and **Dijkstra** with a speed slider
- Colors show what is happening: orange = current node, blue = visited, green = final shortest path
- A status bar explains every step in words
- "Load Sample" button with a ready-made graph

## How to run
You need JDK 17 or newer.

```bash
javac -d out src/*.java
java -cp out Main
```

## How to use
1. Press **Load Sample** (or choose *Add Node* and click the canvas, then *Add Edge* and click two nodes).
2. Use **Set Start** / **Set End** and click nodes.
3. Press **Run BFS**, **Run DFS** or **Shortest Path (Dijkstra)**.

## Run the tests
```bash
javac -d out src/*.java test/*.java
java -ea -cp out GraphTest
```

## Project structure
| File | What it does |
|------|--------------|
| `src/Graph.java` | Graph data structure and the three algorithms. Each returns a list of *steps* so the UI can replay them |
| `src/GraphPanel.java` | Drawing, mouse handling and the animation timer |
| `src/Main.java` | Window and toolbar |
| `test/GraphTest.java` | Tests for the algorithms and input validation |

## Concepts used
Graph theory (vertices, edges, weights), breadth-first and depth-first traversal,
Dijkstra's algorithm with a priority queue, object-oriented design, Java Swing event handling.

## Ideas for future work
- Directed graphs and edge deletion
- Dragging nodes to move them
- Minimum spanning tree (Prim / Kruskal)
- Saving and loading graphs from a file
