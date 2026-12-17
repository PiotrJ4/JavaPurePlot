package graphing.demo;

import java.awt.GraphicsEnvironment;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * GUI demo launcher (needs a display). Falls back to headless PNG rendering
 * when no display is available.
 *
 * <p>Swing threading (brief, section 2): all UI creation happens on the
 * event dispatch thread via {@code SwingUtilities.invokeLater()}.</p>
 */
public final class DemoApp {

    private DemoApp() { }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("No display available - rendering demo charts headless instead.");
            try {
                HeadlessDemo.main(args);
            } catch (java.io.IOException e) {
                System.err.println("Headless rendering failed: " + e.getMessage());
                System.exit(1);
            }
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                JFrame frame = new JFrame("Java Graphing Library - Demo");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                JTabbedPane tabs = new JTabbedPane();
                tabs.addTab("Line styles", DemoCharts.lineStylesDemo());
                tabs.addTab("Markers", DemoCharts.markersDemo());
                tabs.addTab("Multi + refs", DemoCharts.multiDatasetDemo());
                tabs.addTab("Nice ticks", DemoCharts.walkthroughDemo());
                tabs.addTab("Edge cases", DemoCharts.edgeCasesDemo());

                frame.setContentPane(tabs);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
        });
    }
}
