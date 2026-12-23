import javax.swing.*;
import java.awt.*;

/** Window setup: toolbar buttons around a GraphPanel. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowWindow);
    }

    private static void createAndShowWindow() {
        GraphPanel panel = new GraphPanel();
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        panel.setStatusListener(statusLabel::setText);

        // --- row 1: what a mouse click does
        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        modeRow.add(new JLabel("Click mode:"));
        ButtonGroup group = new ButtonGroup();
        addModeButton(modeRow, group, "Add Node", GraphPanel.Mode.ADD_NODE, panel, true);
        addModeButton(modeRow, group, "Add Edge", GraphPanel.Mode.ADD_EDGE, panel, false);
        addModeButton(modeRow, group, "Set Start", GraphPanel.Mode.SET_START, panel, false);
        addModeButton(modeRow, group, "Set End", GraphPanel.Mode.SET_END, panel, false);

        // --- row 2: algorithms and utilities
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionRow.add(button("Run BFS", () -> panel.run(GraphPanel.Algorithm.BFS, true)));
        actionRow.add(button("Run DFS", () -> panel.run(GraphPanel.Algorithm.DFS, true)));
        actionRow.add(button("Shortest Path (Dijkstra)", () -> panel.run(GraphPanel.Algorithm.DIJKSTRA, true)));
        actionRow.add(Box.createHorizontalStrut(16));
        actionRow.add(button("Load Sample", panel::loadSample));
        actionRow.add(button("Clear", panel::clearAll));
        actionRow.add(Box.createHorizontalStrut(16));
        actionRow.add(new JLabel("Speed:"));
        JSlider speed = new JSlider(100, 1500, 700);
        speed.setInverted(true); // right = faster
        speed.addChangeListener(e -> panel.setDelay(speed.getValue()));
        actionRow.add(speed);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(modeRow);
        top.add(actionRow);

        JFrame frame = new JFrame("Graph Algorithm Visualizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(top, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void addModeButton(JPanel row, ButtonGroup group, String text,
                                      GraphPanel.Mode mode, GraphPanel panel, boolean selected) {
        JRadioButton b = new JRadioButton(text, selected);
        b.addActionListener(e -> panel.setMode(mode));
        group.add(b);
        row.add(b);
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }
}
