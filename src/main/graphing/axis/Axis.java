package graphing.axis;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import graphing.labels.FontHandler;
import graphing.scale.TickRange;
import graphing.utils.LayoutConstants;

/**
 * Abstract base class shared by {@link XAxis} and {@link YAxis}
 * (project brief, section 2/3).
 *
 * <p>Holds the common axis properties (color, line width, visibility) and
 * the shared tick-mark infrastructure. The current geometry and tick range
 * are pushed in by PlotXY before every paint via
 * {@link #update(Rectange, TickRange)}.</p>
 *
 * <p>Signature note: the brief lists {@code paintSelf(Graphics2D)} in
 * section 3 but {@code paintSelf(g2d, margin)} in section 9. This build
 * unifies them as {@code paintSelf(Graphics2D, FontHandler)} - margins and
 * geometry arrive via {@code update()} - see README "Spec reconciliations".</p>
 *
 * <p>Owner: OMEGA-05 (Phase 1).</p>
 */
public abstract class Axis {

    private Color axisColor = new Color(60, 60, 60);
    private Color tickColor = new Color(60, 60, 60);
    private Color tickLabelColor = new Color(40, 40, 40);
    private float lineWidth = 1.2f;

    private boolean visible = true;
    private boolean drawMinorTicks = true;
    private boolean drawTickLabels = true;

    private int majorTickLength = 7;
    private int minorTickLength = 4;

    /** Current geometry + scale model; set by PlotXY before each paint. */
    private Rectangle plotArea = null;
    private TickRange range = null;

    /** Pushes the current geometry and tick range (called by PlotXY). */
    public void update(Rectangle plotArea, TickRange range) {
        this.plotArea = plotArea;
        this.range = range;
    }

    /** True once geometry and tick range are available. */
    public boolean isReady() {
        return plotArea != null && range != null;
    }

    /** Data value -&gt; pixel coordinate along this axis. */
    public abstract double scale(double dataValue);

    /** Pixel coordinate -&gt; data value (inverse of {@link #scale(double)}). */
    public abstract double pixelToData(double pixel);

    /** Outward tick direction along the axis normal: +1 = down/right, -1 = up/left. */
    public abstract int getTickDirection();

    /** Draws the axis line itself. */
    protected abstract void paintAxisLine(Graphics2D g2);

    /** Draws tick marks and numeric tick labels. */
    protected abstract void paintTicksAndLabels(Graphics2D g2, FontHandler fonts);

    /**
     * Paints the whole axis (line + ticks + labels). Works on a defensive
     * graphics copy, per the brief's "defensive graphics" principle.
     */
    public void paintSelf(Graphics2D g2, FontHandler fonts) {
        if (!visible || !isReady()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2.create();
        try {
            paintAxisLine(g);
            paintTicksAndLabels(g, fonts);
        } finally {
            g.dispose();
        }
    }

    // ------------------------------------------------------------------
    // shared property accessors
    // ------------------------------------------------------------------

    /** Current plot area; also used by Grid and the reference lines. */
    public Rectangle getPlotArea() { return plotArea; }

    /** Current tick range; also used by Grid and the margin calculator. */
    public TickRange getRange() { return range; }

    public Color getAxisColor() { return axisColor; }
    public Axis setAxisColor(Color axisColor) { this.axisColor = axisColor; return this; }

    public Color getTickColor() { return tickColor; }
    public Axis setTickColor(Color tickColor) { this.tickColor = tickColor; return this; }

    public Color getTickLabelColor() { return tickLabelColor; }
    public Axis setTickLabelColor(Color tickLabelColor) { this.tickLabelColor = tickLabelColor; return this; }

    public float getLineWidth() { return lineWidth; }
    public Axis setLineWidth(float lineWidth) { this.lineWidth = Math.max(0.25f, lineWidth); return this; }

    public boolean isVisible() { return visible; }
    public Axis setVisible(boolean visible) { this.visible = visible; return this; }

    public boolean isDrawMinorTicks() { return drawMinorTicks; }
    public Axis setDrawMinorTicks(boolean drawMinorTicks) { this.drawMinorTicks = drawMinorTicks; return this; }

    public boolean isDrawTickLabels() { return drawTickLabels; }
    public Axis setDrawTickLabels(boolean drawTickLabels) { this.drawTickLabels = drawTickLabels; return this; }

    public int getMajorTickLength() { return majorTickLength; }
    public Axis setMajorTickLength(int majorTickLength) { this.majorTickLength = Math.max(0, majorTickLength); return this; }

    public int getMinorTickLength() { return minorTickLength; }
    public Axis setMinorTickLength(int minorTickLength) { this.minorTickLength = Math.max(0, minorTickLength); return this; }

    /** Shared gap between a tick mark and its label (px). */
    public static int tickLabelGap() { return LayoutConstants.TICK_LABEL_GAP; }
}
