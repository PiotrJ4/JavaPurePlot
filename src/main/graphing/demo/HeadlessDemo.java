package graphing.demo;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JComponent;

import graphing.export.ExportHandler;

/**
 * Renders all demo charts to PNG files without a display, going through the
 * exact same painting code path as the GUI ({@code printAll}). This is how
 * the build script produces the {@code samples/} directory.
 */
public final class HeadlessDemo {

    private HeadlessDemo() { }

    public static void main(String[] args) throws IOException {
        String outDirName = (args.length > 0) ? args[0] : "samples";
        File outDir = new File(outDirName);
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        System.out.println("Rendering demo charts to " + outDir.getAbsolutePath() + " ...");

        save(outDir, DemoCharts.lineStylesDemo(), "01-line-styles.png", 900, 560);
        save(outDir, DemoCharts.markersDemo(), "02-markers.png", 900, 560);
        save(outDir, DemoCharts.multiDatasetDemo(), "03-multi-dataset-reference-lines.png", 900, 560);
        save(outDir, DemoCharts.walkthroughDemo(), "04-nice-ticks-walkthrough.png", 800, 520);
        save(outDir, DemoCharts.edgeCasesDemo(), "05-edge-cases.png", 1100, 400);

        System.out.println("Done.");
    }

    private static void save(File dir, JComponent component, String name, int w, int h) throws IOException {
        BufferedImage img = ExportHandler.capture(component, w, h);
        File file = new File(dir, name);
        ImageIO.write(img, "png", file);
        System.out.println("  wrote " + file.getPath() + " (" + file.length() + " bytes)");
    }
}
