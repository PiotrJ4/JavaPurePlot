package graphing.reference;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import graphing.axis.YAxis;

/**
 * Horizontal reference line (project brief, section 3, OMEGA-08): drawn at
 * a fixed data y-value across the whole plot area. Used for zero
 * crossings, thresholds, target values, and so on.
 *
 * <p>Owner: OMEGA-08 (Phase 3).</p>
 */
public final class HLine {

    private final double value;
    private Color color = new Color(110, 110, 110);
    private float lineWidth = 1.0f;
    private boolean dashed = true;
    private String label = null;

    public HLine(double value) {
        this.value = value;
    }

    public HLine(double value, Color color) {
        this(value);
        this.color = color;
    }

    /** Draws the line (and its optional label) inside the plot area. */
    public void draw(Graphics2D g2, YAxis yAxis) {
        if (!yAxis.isReady()) {
            return;
        }
        Rectangle area = yAxis.getPlotArea();
        Graphics2D g = (Graphics2D) g2.create();
        try {
            int py = (int) Math.round(yAxis.scale(value));
            g.setColor(color);
            g.setStroke(dashed
                    ? new BasicStroke(lineWidth, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 5f, 4f }, 0f)
                    : new BasicStroke(lineWidth));
            g.drawLine(area.x, py, area.x + area.width, py);

            if (label != null && !label.isEmpty()) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g.setColor(color);
                int w = g.getFontMetrics().stringWidth(label);
                g.drawString(label, area.x + area.width - w - 6, py - 4);
            }
        } finally {
            g.dispose();
        }
    }

    public double getValue() { return value; }

    public Color getColor() { return color; }
    public HLine setColor(Color color) { this.color = color; return this; }

    public float getLineWidth() { return lineWidth; }
    public HLine setLineWidth(float lineWidth) { this.lineWidth = Math.max(0.25f, lineWidth); return this; }

    public boolean isDashed() { return dashed; }
    public HLine setDashed(boolean dashed) { this.dashed = dashed; return this; }

    public String getLabel() { return label; }
    public HLine setLabel(String label) { this.label = label; return this; }
}
