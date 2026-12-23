import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Renders the panel to a PNG without opening a window (used for the README screenshot). */
public class Screenshot {
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        GraphPanel panel = new GraphPanel();
        panel.setSize(900, 560);
        panel.loadSample();
        panel.run(GraphPanel.Algorithm.DIJKSTRA, false);

        BufferedImage img = new BufferedImage(900, 560, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 900, 560);
        panel.paint(g);
        g.dispose();
        ImageIO.write(img, "png", new File(args.length > 0 ? args[0] : "screenshot.png"));
    }
}
