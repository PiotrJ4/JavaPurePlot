package graphing.axis;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import graphing.labels.FontHandler;
import graphing.scale.TickRange;
import graphing.utils.LayoutConstants;

/**
 * X axis: renders the horizontal axis line along the bottom edge of the
 * plot area and provides data-to-pixel scaling for the X dimension
 * (project brief, section 5):
 *
 * <pre>
 * pixelX = plotArea.x + (dataX - niceMin) / (niceMax - niceMin) * plotArea.width
 * </pre>
 *
 * <p>Owner: OMEGA-02 (Phase 1).</p>
 */
public class XAxis extends Axis {

    @Override
    public double scale(double dataValue) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        if (p == null || r == null) {
            return 0.0;
        }
        double span = r.span();
        if (span <= 0.0 || p.width <= 0) {
            return p.x;
        }
        return p.x + (dataValue - r.getNiceMin()) / span * p.width;
    }

    @Override
    public double pixelToData(double pixel) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        if (p == null || r == null || p.width <= 0) {
            return 0.0;
        }
        return r.getNiceMin() + (pixel - p.x) / p.width * r.span();
    }

    /** Ticks point outward: downward. */
    @Override
    public int getTickDirection() {
        return 1;
    }

    @Override
    protected void paintAxisLine(Graphics2D g2) {
        Rectangle p = getPlotArea();
        g2.setColor(getAxisColor());
        g2.setStroke(new BasicStroke(getLineWidth()));
        int y = p.y + p.height;
        g2.drawLine(p.x, y, p.x + p.width, y);
    }

    @Override
    protected void paintTicksAndLabels(Graphics2D g2, FontHandler fonts) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        int axisY = p.y + p.height;

        // --- minor tick marks -----------------------------------------
        if (isDrawMinorTicks()) {
            g2.setColor(getTickColor());
            g2.setStroke(new BasicStroke(1.0f));
            double[] minors = r.getMinorTicks();
            for (int i = 0; i < minors.length; i++) {
                int px = (int) Math.round(scale(minors[i]));
                g2.drawLine(px, axisY, px, axisY + getMinorTickLength());
            }
        }

        // --- major tick marks + numeric labels --------------------------
        Font font = fonts.getTickLabelFont();
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);
        double[] majors = r.getMajorTicks();
        for (int i = 0; i < majors.length; i++) {
            int px = (int) Math.round(scale(majors[i]));
            g2.setColor(getTickColor());
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawLine(px, axisY, px, axisY + getMajorTickLength());
            if (isDrawTickLabels()) {
                String label = r.formatLabel(majors[i]);
                int w = fm.stringWidth(label);
                g2.setColor(getTickLabelColor());
                g2.drawString(label,
                        px - w / 2,
                        axisY + getMajorTickLength() + LayoutConstants.TICK_LABEL_GAP + fm.getAscent());
            }
        }
    }
}
