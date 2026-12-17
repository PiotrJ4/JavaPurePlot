package graphing.layout;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import graphing.axis.XAxis;
import graphing.axis.YAxis;
import graphing.scale.TickRange;

/**
 * Major and minor grid lines, horizontal and vertical (project brief,
 * section 3, OMEGA-06).
 *
 * <p>Minor lines are drawn first and lighter, so major lines sit on top.
 * Grid lines exactly on the plot border are skipped: the border/axes draw
 * there anyway.</p>
 *
 * <p>Signature reconciliation: the brief lists
 * {@code drawGrid(Graphics2D, Axis, Axis)} in section 3 but
 * {@code grid.draw(g2d, xRange, yRange)} in section 9. Both are satisfied
 * here: drawing through the axes gives exact positions, and each axis
 * carries its own {@link TickRange}. See README "Spec reconciliations".</p>
 *
 * <p>Owner: OMEGA-06 (Phase 3).</p>
 */
public final class Grid {

    private boolean visible = true;
    private boolean minorVisible = true;

    private Color majorColor = new Color(214, 214, 214);
    private Color minorColor = new Color(240, 240, 240);
    private float majorWidth = 1.0f;
    private float minorWidth = 0.7f;

    public Grid() { }

    /** Draws grid lines for the given (already updated) axes. */
    public void draw(Graphics2D g2, XAxis xAxis, YAxis yAxis) {
        if (!visible || !xAxis.isReady() || !yAxis.isReady()) {
            return;
        }
        Graphics2D g = (Graphics2D) g2.create();
        try {
            Rectangle area = xAxis.getPlotArea();
            g.setClip(area.x, area.y, area.width, area.height);

            // minors first (lighter, below)
            if (minorVisible) {
                g.setColor(minorColor);
                g.setStroke(new BasicStroke(minorWidth));
                drawLines(g, xAxis, yAxis, true);
            }
            g.setColor(majorColor);
            g.setStroke(new BasicStroke(majorWidth));
            drawLines(g, xAxis, yAxis, false);
        } finally {
            g.dispose();
        }
    }

    private void drawLines(Graphics2D g, XAxis xAxis, YAxis yAxis, boolean minor) {
        Rectangle area = xAxis.getPlotArea();
        TickRange xr = xAxis.getRange();
        TickRange yr = yAxis.getRange();

        // vertical lines at X ticks
        double[] xs = minor ? xr.getMinorTicks() : xr.getMajorTicks();
        for (int i = 0; i < xs.length; i++) {
            if (!minor && (i == 0 || i == xs.length - 1)) {
                continue; // border positions: skip
            }
            int px = (int) Math.round(xAxis.scale(xs[i]));
            g.drawLine(px, area.y, px, area.y + area.height);
        }

        // horizontal lines at Y ticks
        double[] ys = minor ? yr.getMinorTicks() : yr.getMajorTicks();
        for (int i = 0; i < ys.length; i++) {
            if (!minor && (i == 0 || i == ys.length - 1)) {
                continue; // border positions: skip
            }
            int py = (int) Math.round(yAxis.scale(ys[i]));
            g.drawLine(area.x, py, area.x + area.width, py);
        }
    }

    // ------------------------------------------------------------------
    // configuration
    // ------------------------------------------------------------------

    public boolean isVisible() { return visible; }
    public Grid setVisible(boolean visible) { this.visible = visible; return this; }

    public boolean isMinorVisible() { return minorVisible; }
    public Grid setMinorVisible(boolean minorVisible) { this.minorVisible = minorVisible; return this; }

    public Color getMajorColor() { return majorColor; }
    public Grid setMajorColor(Color majorColor) { this.majorColor = majorColor; return this; }

    public Color getMinorColor() { return minorColor; }
    public Grid setMinorColor(Color minorColor) { this.minorColor = minorColor; return this; }

    public float getMajorWidth() { return majorWidth; }
    public Grid setMajorWidth(float majorWidth) { this.majorWidth = Math.max(0.25f, majorWidth); return this; }

    public float getMinorWidth() { return minorWidth; }
    public Grid setMinorWidth(float minorWidth) { this.minorWidth = Math.max(0.25f, minorWidth); return this; }
}
