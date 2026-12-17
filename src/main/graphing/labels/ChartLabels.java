package graphing.labels;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;

import graphing.utils.LayoutConstants;

/**
 * Storage, styling and positioning of the X label, Y label and chart title
 * (project brief, section 3, OMEGA-10).
 *
 * <p>The X label is centered below the plot, the Y label is rotated 90
 * degrees counter-clockwise to the left of the plot, and the title is
 * centered above the plot. Positioning uses the shared layout constants
 * (see {@link LayoutConstants}), so reserved space and label placement
 * always agree.</p>
 *
 * <p>Owner: OMEGA-10 (Phase 3).</p>
 */
public final class ChartLabels {

    private final Color textColor = new Color(35, 35, 35);

    private String xLabel = "";
    private String yLabel = "";
    private String title = "";

    public ChartLabels() { }

    public ChartLabels setXLabel(String xLabel) { this.xLabel = nullSafe(xLabel); return this; }
    public ChartLabels setYLabel(String yLabel) { this.yLabel = nullSafe(yLabel); return this; }
    public ChartLabels setTitle(String title) { this.title = nullSafe(title); return this; }

    public String getXLabel() { return xLabel; }
    public String getYLabel() { return yLabel; }
    public String getTitle() { return title; }

    public boolean hasXLabel() { return !xLabel.isEmpty(); }
    public boolean hasYLabel() { return !yLabel.isEmpty(); }
    public boolean hasTitle() { return !title.isEmpty(); }

    private static String nullSafe(String s) {
        return (s == null) ? "" : s;
    }

    /**
     * Draws title and axis labels into their margin bands. Called from
     * PlotXY.paintComponent (step 7 of the brief's rendering pipeline).
     */
    public void draw(Graphics2D g2, Rectangle plotArea, Insets margins,
                     int panelWidth, int panelHeight, FontHandler fonts) {

        // ---- title: centered on top ------------------------------------
        if (!title.isEmpty()) {
            Font font = fonts.getTitleFont();
            FontMetrics fm = g2.getFontMetrics(font);
            int w = fm.stringWidth(title);
            int x = Math.max(0, (panelWidth - w) / 2);
            g2.setFont(font);
            g2.setColor(textColor);
            g2.drawString(title, x, LayoutConstants.PADDING + fm.getAscent());
        }

        // ---- X label: centered under the plot ---------------------------
        if (!xLabel.isEmpty()) {
            Font font = fonts.getAxisLabelFont();
            FontMetrics fm = g2.getFontMetrics(font);
            int w = fm.stringWidth(xLabel);
            int cx = plotArea.x + plotArea.width / 2 - w / 2;
            if (cx < 0) {
                cx = 0;
            }
            g2.setFont(font);
            g2.setColor(textColor);
            g2.drawString(xLabel, cx, panelHeight - LayoutConstants.PADDING - fm.getDescent());
        }

        // ---- Y label: rotated, left of the plot --------------------------
        if (!yLabel.isEmpty()) {
            Font font = fonts.getAxisLabelFont();
            FontMetrics fm = g2.getFontMetrics(font);
            int w = fm.stringWidth(yLabel);
            int stripHeight = fm.getHeight();   // horizontal space it occupies when rotated
            int anchorX = LayoutConstants.PADDING + stripHeight / 2;
            int centerY = plotArea.y + plotArea.height / 2;

            Graphics2D gr = (Graphics2D) g2.create();
            try {
                gr.setFont(font);
                gr.setColor(textColor);
                gr.translate(anchorX, centerY);
                gr.rotate(-Math.PI / 2.0);
                // centered horizontally around the anchor, baseline-corrected
                gr.drawString(yLabel, -w / 2, (fm.getAscent() - fm.getDescent()) / 2);
            } finally {
                gr.dispose();
            }
        }
    }
}
