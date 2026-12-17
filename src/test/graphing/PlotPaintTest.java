package graphing.test;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import graphing.PlotXY;
import graphing.export.ExportHandler;

/**
 * End-to-end paint + export tests: multiple styled datasets, grid,
 * reference lines, labels and title, margin growth, PNG round trip and
 * the documented headless clipboard behaviour.
 */
public class PlotPaintTest implements TestSuite {

    public String name() { return "PlotPaint (integration)"; }

    public void run(Assertions a) {
        PlotXY plot = new PlotXY();
        int n = 140;
        double[] x = new double[n];
        double[] sin = new double[n];
        double[] cos = new double[n];
        double[] scatter = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = i * (2.0 * Math.PI / (n - 1));
            sin[i] = Math.sin(x[i]);
            cos[i] = Math.cos(x[i]);
            scatter[i] = Math.sin(x[i] * 3.0) * 0.4;
        }
        plot.addXY(x, sin, "r-");
        plot.addXY(x, cos, "b--");
        plot.addXY(x, scatter, "go");
        plot.addHLine(0.0);
        plot.addVLine(Math.PI);
        plot.setXLabel("x (radians)");
        plot.setYLabel("amplitude");
        plot.setTitle("Integration: multiple datasets");

        // ---- capture ------------------------------------------------------
        BufferedImage img = ExportHandler.capture(plot, 800, 500);
        a.check("capture returns requested size",
                img != null && img.getWidth() == 800 && img.getHeight() == 500);
        a.check("plot area computed", plot.getPlotArea().width > 200);
        a.check("margins computed", plot.getCurrentMargins().left > 10
                && plot.getCurrentMargins().bottom > 10);
        a.check("image has ink (curves/grid/axes painted)", hasInk(img, 300));

        // ---- labels reserve space --------------------------------------------
        PlotXY bare = new PlotXY();
        bare.addXY(x, sin, "r-");
        ExportHandler.capture(bare, 800, 500);
        a.check("title grows the top margin",
                plot.getCurrentMargins().top > bare.getCurrentMargins().top);
        a.check("y label grows the left margin",
                plot.getCurrentMargins().left > bare.getCurrentMargins().left);
        a.check("x label grows the bottom margin",
                plot.getCurrentMargins().bottom > bare.getCurrentMargins().bottom);

        // ---- reference lines ------------------------------------------------
        a.check("HLine stored", plot.getHLines().size() == 1
                && plot.getHLines().get(0).getValue() == 0.0);
        a.check("VLine stored", plot.getVLines().size() == 1
                && Math.abs(plot.getVLines().get(0).getValue() - Math.PI) < 1e-9);

        // ---- PNG round trip ----------------------------------------------------
        File tmp = new File(System.getProperty("java.io.tmpdir"),
                "graphing-test-" + System.nanoTime() + ".png");
        boolean saved = plot.saveToFile(tmp.getPath(), 800, 500);
        a.check("saveToFile succeeds", saved);
        a.check("saved file exists and is non-empty", tmp.isFile() && tmp.length() > 1000);
        try {
            BufferedImage back = ImageIO.read(tmp);
            a.check("PNG reloads with same dimensions",
                    back != null && back.getWidth() == 800 && back.getHeight() == 500);
        } catch (IOException e) {
            a.check("PNG reload failed: " + e.getMessage(), false);
        } finally {
            tmp.delete();
        }

        // ---- headless clipboard behaviour -----------------------------------------
        a.checkThrows("headless clipboard throws documented exception",
                UnsupportedOperationException.class, new Runnable() {
                    public void run() { plot.copyToClipboard(); }
                });

        // ---- zero-data chart must still paint ------------------------------------
        PlotXY emptyPlot = new PlotXY();
        BufferedImage emptyImg = ExportHandler.capture(emptyPlot, 300, 200);
        a.check("empty chart paints axes/ticks/labels", emptyImg != null && hasInk(emptyImg, 20));
    }

    /** Counts "ink" pixels (anything darker than near-white), sampled. */
    private static boolean hasInk(BufferedImage img, int minInkPixels) {
        int w = img.getWidth();
        int h = img.getHeight();
        int ink = 0;
        for (int yy = 0; yy < h; yy += 2) {
            for (int xx = 0; xx < w; xx += 2) {
                int rgb = img.getRGB(xx, yy);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (r < 230 || g < 230 || b < 230) {
                    ink++;
                }
            }
        }
        return ink >= minInkPixels;
    }
}
