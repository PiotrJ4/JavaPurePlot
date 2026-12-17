package graphing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JPanel;

import graphing.axis.XAxis;
import graphing.axis.YAxis;
import graphing.data.DataSet;
import graphing.export.ExportHandler;
import graphing.labels.ChartLabels;
import graphing.labels.FontHandler;
import graphing.layout.Grid;
import graphing.layout.MarginCalculator;
import graphing.reference.HLine;
import graphing.reference.VLine;
import graphing.scale.TickRange;
import graphing.scale.TickScaleCalculator;
import graphing.style.Style;
import graphing.style.StyleParser;
import graphing.utils.DrawingUtils;

/**
 * PlotXY - the main chart component (project brief, sections 1, 2 and 9).
 *
 * <p>A drop-in {@code javax.swing.JPanel} subclass: add it to any Swing
 * container, call {@link #addXY(double[], double[], String)} and you have a
 * chart. Zero external dependencies - only {@code java.awt.*},
 * {@code javax.swing.*} and {@code java.io.*}.</p>
 *
 * <p>Everything converges in {@link #paintComponent}, which follows the
 * brief's rendering pipeline (sections 5 and 9):</p>
 * <pre>
 * background -&gt; grid -&gt; axes -&gt; ticks -&gt; labels/title -&gt; data curves
 *            -&gt; reference lines -&gt; border
 * </pre>
 *
 * <p>Ownership (brief section 3): this class is the integration hub for
 * OMEGA-01 (data management), OMEGA-10 (labels/title API), OMEGA-12 (curve
 * rendering) and the OMEGA-13 export wiring; the sections below are tagged
 * accordingly.</p>
 */
public class PlotXY extends JPanel {

    private static final long serialVersionUID = 1L;

    // ===== OMEGA-01: data management =====
    private final List<DataSet> dataSets = new ArrayList<DataSet>();
    private final List<HLine> hLines = new ArrayList<HLine>();
    private final List<VLine> vLines = new ArrayList<VLine>();

    // ===== collaborators =====
    private final XAxis xAxis = new XAxis();
    private final YAxis yAxis = new YAxis();
    private final Grid grid = new Grid();
    private final ChartLabels labels = new ChartLabels();
    private final FontHandler fontHandler = new FontHandler();
    private final MarginCalculator marginCalculator = new MarginCalculator();
    private final TickScaleCalculator tickCalculator = new TickScaleCalculator();
    private final StyleParser styleParser = new StyleParser();
    private final ExportHandler exportHandler = new ExportHandler(this);

    // ===== layout state (recomputed on every paint) =====
    private Insets margins = new Insets(16, 48, 34, 16);
    private Rectangle plotArea = new Rectangle();
    private TickRange xRange = TickScaleCalculator.computeNiceTicks(0.0, 1.0,
            TickScaleCalculator.DEFAULT_TARGET_TICKS, TickScaleCalculator.DEFAULT_MINOR_DIVISIONS);
    private TickRange yRange = TickScaleCalculator.computeNiceTicks(0.0, 1.0,
            TickScaleCalculator.DEFAULT_TARGET_TICKS, TickScaleCalculator.DEFAULT_MINOR_DIVISIONS);
    private double[] xLimits = null; // null = auto-scale
    private double[] yLimits = null;

    private Color plotBackground = Color.WHITE;
    private boolean drawBorder = true;
    private Color borderColor = new Color(170, 170, 170);

    public PlotXY() {
        setOpaque(true);
        setBackground(new Color(252, 252, 252));
        setPreferredSize(new Dimension(640, 460));
    }

    // ==================================================================
    // OMEGA-01: data management
    // ==================================================================

    /**
     * Adds a dataset with a MATLAB-style format code ("r-", "bo", "c-s", ...).
     * The arrays are copied (data immutability principle), so callers may
     * freely modify their originals afterwards.
     *
     * @return index of the new dataset (usable with {@link #delete(int)})
     */
    public int addXY(double[] x, double[] y, String style) {
        dataSets.add(new DataSet(x, y, style));
        repaint();
        return dataSets.size() - 1;
    }

    /** Removes the dataset at the given index. */
    public void delete(int index) {
        if (index < 0 || index >= dataSets.size()) {
            throw new IndexOutOfBoundsException(
                    "No dataset at index " + index + " (count: " + dataSets.size() + ")");
        }
        dataSets.remove(index);
        repaint();
    }

    /** Removes all datasets (reference lines are kept; see {@link #clearAll()}). */
    public void clear() {
        dataSets.clear();
        repaint();
    }

    /** Removes datasets AND reference lines. */
    public void clearAll() {
        dataSets.clear();
        hLines.clear();
        vLines.clear();
        repaint();
    }

    public int getDataSetCount() { return dataSets.size(); }

    public DataSet getDataSet(int index) { return dataSets.get(index); }

    public List<DataSet> getDataSets() { return Collections.unmodifiableList(dataSets); }

    // ==================================================================
    // OMEGA-08: reference lines
    // ==================================================================

    public void addHLine(double yValue) { hLines.add(new HLine(yValue)); repaint(); }
    public void addHLine(double yValue, Color color) { hLines.add(new HLine(yValue, color)); repaint(); }
    public void addVLine(double xValue) { vLines.add(new VLine(xValue)); repaint(); }
    public void addVLine(double xValue, Color color) { vLines.add(new VLine(xValue, color)); repaint(); }

    public void clearReferenceLines() {
        hLines.clear();
        vLines.clear();
        repaint();
    }

    public List<HLine> getHLines() { return Collections.unmodifiableList(hLines); }
    public List<VLine> getVLines() { return Collections.unmodifiableList(vLines); }

    // ==================================================================
    // OMEGA-10: labels and title
    // ==================================================================

    public void setXLabel(String text) { labels.setXLabel(text); repaint(); }
    public void setYLabel(String text) { labels.setYLabel(text); repaint(); }
    public void setTitle(String text) { labels.setTitle(text); repaint(); }

    public String getXLabel() { return labels.getXLabel(); }
    public String getYLabel() { return labels.getYLabel(); }
    public String getTitle() { return labels.getTitle(); }

    // ==================================================================
    // Range control: auto-scale by default, manual override possible
    // ==================================================================

    /** Overrides auto-scaling for X (brief: "external range can be set as override"). */
    public void setXLim(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min > max (" + min + " > " + max + ")");
        }
        xLimits = new double[] { min, max };
        repaint();
    }

    /** Overrides auto-scaling for Y. */
    public void setYLim(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min > max (" + min + " > " + max + ")");
        }
        yLimits = new double[] { min, max };
        repaint();
    }

    public void clearXLim() { xLimits = null; repaint(); }
    public void clearYLim() { yLimits = null; repaint(); }

    public boolean isAutoScaleX() { return xLimits == null; }
    public boolean isAutoScaleY() { return yLimits == null; }

    // ==================================================================
    // component accessors (used by collaborators, tests and power users)
    // ==================================================================

    public XAxis getXAxis() { return xAxis; }
    public YAxis getYAxis() { return yAxis; }
    public Grid getGrid() { return grid; }
    public ChartLabels getLabels() { return labels; }
    public FontHandler getFontHandler() { return fontHandler; }
    public MarginCalculator getMarginCalculator() { return marginCalculator; }
    public TickScaleCalculator getTickCalculator() { return tickCalculator; }
    public StyleParser getStyleParser() { return styleParser; }
    public ExportHandler getExportHandler() { return exportHandler; }

    /** Tick range currently used for the X axis (null before the first paint). */
    public TickRange getCurrentXRange() { return xRange; }

    /** Tick range currently used for the Y axis (null before the first paint). */
    public TickRange getCurrentYRange() { return yRange; }

    /** Margins computed by the most recent paint (useful for tests). */
    public Insets getCurrentMargins() { return margins; }

    /** Plot area (data region) computed by the most recent paint. Returns a copy. */
    public Rectangle getPlotArea() { return new Rectangle(plotArea); }

    public Color getPlotBackground() { return plotBackground; }
    public PlotXY setPlotBackground(Color c) {
        this.plotBackground = (c == null) ? Color.WHITE : c;
        repaint();
        return this;
    }

    public boolean isDrawBorder() { return drawBorder; }
    public PlotXY setDrawBorder(boolean drawBorder) {
        this.drawBorder = drawBorder;
        repaint();
        return this;
    }

    public Color getBorderColor() { return borderColor; }
    public PlotXY setBorderColor(Color c) {
        this.borderColor = (c == null) ? new Color(170, 170, 170) : c;
        repaint();
        return this;
    }

    // ==================================================================
    // OMEGA-13: export convenience (delegates to ExportHandler)
    // ==================================================================

    public BufferedImage captureChart() { return exportHandler.captureChart(); }
    public BufferedImage captureChart(int width, int height) { return exportHandler.captureChart(width, height); }
    public boolean saveToFile(String path) { return exportHandler.saveToFile(path); }
    public boolean saveToFile(String path, int width, int height) { return exportHandler.saveToFile(path, width, height); }
    public void copyToClipboard() { exportHandler.copyToClipboard(); }

    // ==================================================================
    // Rendering pipeline (project brief, sections 5 and 9)
    // ==================================================================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);          // 1. clear dirty pixels / opaque background

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();   // defensive graphics copy
        try {
            DrawingUtils.applyQualityHints(g2);   // 2. anti-aliasing

            g2.setColor(getBackground());        // 3. panel background
            g2.fillRect(0, 0, w, h);

            // 3b. tick ranges FIRST (margins depend on tick label widths -
            //     see README "Spec reconciliations" about section 9's ordering)
            xRange = computeRange(true);
            yRange = computeRange(false);

            // 3c. margins, then plot area geometry
            margins = marginCalculator.calculateMargins(g2, this);
            int plotW = Math.max(10, w - margins.left - margins.right);
            int plotH = Math.max(10, h - margins.top - margins.bottom);
            plotArea = new Rectangle(margins.left, margins.top, plotW, plotH);
            xAxis.update(plotArea, xRange);
            yAxis.update(plotArea, yRange);

            g2.setColor(plotBackground);         // 4. plot background
            g2.fillRect(plotArea.x, plotArea.y, plotArea.width, plotArea.height);

            grid.draw(g2, xAxis, yAxis);         // 5. grid (OMEGA-06)

            xAxis.paintSelf(g2, fontHandler);    // 6. axes (OMEGA-05/02/03)
            yAxis.paintSelf(g2, fontHandler);

            labels.draw(g2, plotArea, margins, w, h, fontHandler);  // 7. labels + title (OMEGA-10/07)

            java.awt.Shape oldClip = g2.getClip();   // 8. data + reference lines (OMEGA-12/04/08)
            g2.clip(plotArea);
            for (int i = 0; i < dataSets.size(); i++) {
                drawDataSet(g2, dataSets.get(i));
            }
            for (int i = 0; i < hLines.size(); i++) {
                hLines.get(i).draw(g2, yAxis);
            }
            for (int i = 0; i < vLines.size(); i++) {
                vLines.get(i).draw(g2, xAxis);
            }
            g2.setClip(oldClip);

            if (drawBorder) {                    // 9. border (brief step 11, optional)
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(plotArea);
            }
        } finally {
            g2.dispose();                        // 10. dispose the defensive copy
        }
    }

    /**
     * Union of all dataset ranges (or the manual limits), turned into a nice
     * tick range. With no data at all the fallback range is 0..1 (acceptance
     * criterion: zero data must not break rendering).
     */
    private TickRange computeRange(boolean forX) {
        double[] limits = forX ? xLimits : yLimits;
        if (limits != null) {
            return TickScaleCalculator.computeNiceTicks(limits[0], limits[1],
                    tickCalculator.getTargetTicks(), tickCalculator.getMinorDivisions());
        }

        boolean any = false;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < dataSets.size(); i++) {
            DataSet ds = dataSets.get(i);
            boolean has = forX ? ds.hasXRange() : ds.hasYRange();
            if (!has) {
                continue;
            }
            double dmin = forX ? ds.getMinX() : ds.getMinY();
            double dmax = forX ? ds.getMaxX() : ds.getMaxY();
            if (!any || dmin < min) {
                min = dmin;
            }
            if (!any || dmax > max) {
                max = dmax;
            }
            any = true;
        }
        if (!any) {
            min = 0.0;
            max = 1.0; // zero-data edge case
        }
        return tickCalculator.computeNiceTicks(min, max);
    }

    // ==================================================================
    // OMEGA-12: curve rendering
    // ==================================================================

    /**
     * Draws one dataset: a {@link GeneralPath} polyline through the valid
     * points (NaN/Inf cause a gap, not a crash) plus optional markers.
     * Drawing happens inside the plot-area clip set by paintComponent.
     */
    protected void drawDataSet(Graphics2D g2, DataSet ds) {
        Style style = styleParser.parse(ds.getStyleCode());
        int n = ds.size();
        if (n == 0) {
            return;
        }

        // ---- line connectors ------------------------------------------
        if (style.drawsLine()) {
            GeneralPath path = new GeneralPath();
            boolean penDown = false;
            for (int i = 0; i < n; i++) {
                double xv = ds.getX(i);
                double yv = ds.getY(i);
                if (!DrawingUtils.isPlottable(xv) || !DrawingUtils.isPlottable(yv)) {
                    penDown = false; // gap at NaN/Inf points
                    continue;
                }
                float px = (float) xAxis.scale(xv);
                float py = (float) yAxis.scale(yv);
                if (!penDown) {
                    path.moveTo(px, py);
                    penDown = true;
                } else {
                    path.lineTo(px, py);
                }
            }
            g2.setColor(style.getColor());
            g2.setStroke(style.createStroke());
            g2.draw(path);
        }

        // ---- markers ---------------------------------------------------
        if (style.drawsMarkers()) {
            for (int i = 0; i < n; i++) {
                double xv = ds.getX(i);
                double yv = ds.getY(i);
                if (!DrawingUtils.isPlottable(xv) || !DrawingUtils.isPlottable(yv)) {
                    continue;
                }
                DrawingUtils.drawMarker(g2, style.getMarker(),
                        xAxis.scale(xv), yAxis.scale(yv),
                        style.getMarkerSize(), style.getColor());
            }
        }
    }
}
