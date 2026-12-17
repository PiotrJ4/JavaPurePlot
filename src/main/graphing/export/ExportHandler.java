package graphing.export;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.JComponent;

import graphing.PlotXY;

/**
 * Exports the rendered chart to the clipboard or to an image file (project
 * brief, section 3; the brief's section 12 timeline also refers to this
)
 *
 * <p>The capture pipeline goes through {@code Component.printAll} and works
 * headless, so automated pipelines and the test suite can produce PNGs
 * without a display. Clipboard access inherently requires a display and
 * throws a documented exception in headless mode.</p>
 *
 * <p>Security notes (brief section 8): the clipboard is system-wide and
 * readable by any application - do not copy sensitive data to it. ImageIO
 * and the AWT clipboard ship with the (patched) JDK; no external codecs,
 * no external Base64, nothing to scan.</p>
 *
 * <p>Owner: OMEGA-13 (Phase 3).</p>
 */
public final class ExportHandler {

    private final PlotXY plot;

    public ExportHandler(PlotXY plot) {
        this.plot = plot;
    }

    // ------------------------------------------------------------------
    // capture
    // ------------------------------------------------------------------

    /** Captures the chart at its current size (or preferred size if unset). */
    public BufferedImage captureChart() {
        Dimension d = plot.getSize();
        if (d == null || d.width <= 0 || d.height <= 0) {
            d = plot.getPreferredSize();
        }
        return captureChart(d.width, d.height);
    }

    /** Captures the chart at an explicit size. */
    public BufferedImage captureChart(int width, int height) {
        return capture(plot, width, height);
    }

    /**
     * Captures any Swing component at an explicit size. Works headless.
     * The component's size is restored afterwards.
     */
    public static BufferedImage capture(JComponent component, int width, int height) {
        if (component == null) throw new IllegalArgumentException("component must not be null");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be positive (" + width + "x" + height + ")");
        }
        Dimension oldSize = component.getSize();
        component.setSize(width, height);
        component.doLayout();

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            Color bg = component.getBackground();
            g.setColor((component.isOpaque() && bg != null) ? bg : Color.WHITE);
            g.fillRect(0, 0, width, height);
            component.printAll(g);
        } finally {
            g.dispose();
        }
        component.setSize(oldSize);
        return image;
    }

    // ------------------------------------------------------------------
    // file export
    // ------------------------------------------------------------------

    /** Renders and writes the chart to a file at its current/preferred size. */
    public boolean saveToFile(String path) {
        Dimension d = plot.getSize();
        if (d == null || d.width <= 0 || d.height <= 0) {
            d = plot.getPreferredSize();
        }
        return saveToFile(path, d.width, d.height);
    }

    /** Renders and writes the chart to a file at an explicit size. */
    public boolean saveToFile(String path, int width, int height) {
        return saveImage(captureChart(width, height), path);
    }

    /**
     * Writes a buffered image; PNG unless the file extension says jpg/jpeg.
     * Creates missing parent directories.
     */
    public static boolean saveImage(BufferedImage image, String path) {
        if (image == null) throw new IllegalArgumentException("image must not be null");
        if (path == null || path.isEmpty()) throw new IllegalArgumentException("path must not be empty");

        String format = "png";
        int dot = path.lastIndexOf('.');
        if (dot >= 0 && dot < path.length() - 1) {
            String ext = path.substring(dot + 1).toLowerCase(Locale.ROOT);
            if (ext.equals("jpg") || ext.equals("jpeg")) {
                format = "jpg";
            }
        }
        File file = new File(path);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try {
            return ImageIO.write(image, format, file);
        } catch (IOException e) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // clipboard export
    // ------------------------------------------------------------------

    /**
     * Copies the rendered chart to the system clipboard.
     *
     * <p>Requires a display: in headless mode this throws
     * {@link UnsupportedOperationException} (use {@link #saveToFile(String)}
     * instead). Remember that the clipboard is readable by every
     * application on the system.</p>
     */
    public void copyToClipboard() {
        if (GraphicsEnvironment.isHeadless()) {
            throw new UnsupportedOperationException(
                    "Clipboard export requires a display (running headless). Use saveToFile(path) instead.");
        }
        BufferedImage image = captureChart();
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new ImageTransferable(image), null);
    }

    /** Transferable adapter for images (pure AWT, no external libraries). */
    private static final class ImageTransferable implements Transferable {

        private final BufferedImage image;

        ImageTransferable(BufferedImage image) {
            this.image = image;
        }

        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.imageFlavor };
        }

        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
}
