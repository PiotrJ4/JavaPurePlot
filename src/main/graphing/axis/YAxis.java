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
 * Y axis: renders the vertical axis line along the left edge of the plot
 * area and provides Y scaling WITH INVERSION, because Java screen
 * coordinates grow downward while mathematical Y grows upward
 * (project brief, section 5):
 *
 * <pre>
 * pixelY = plotArea.y + (niceMax - dataY) / (niceMax - niceMin) * plotArea.height
 * </pre>
 *
 * <p>Owner: OMEGA-03 (Phase 1).</p>
 */
public class YAxis extends Axis {

    @Override
    public double scale(double dataValue) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        if (p == null || r == null) {
            return 0.0;
        }
        double span = r.span();
        if (span <= 0.0 || p.height <= 0) {
            return p.y;
        }
        return p.y + (r.getNiceMax() - dataValue) / span * p.height; // INVERSION
    }

    @Override
    public double pixelToData(double pixel) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        if (p == null || r == null || p.height <= 0) {
            return 0.0;
        }
        return r.getNiceMax() - (pixel - p.y) / p.height * r.span();
    }

    /** Ticks point outward: leftward. */
    @Override
    public int getTickDirection() {
        return -1;
    }

    @Override
    protected void paintAxisLine(Graphics2D g2) {
        Rectangle p = getPlotArea();
        g2.setColor(getAxisColor());
        g2.setStroke(new BasicStroke(getLineWidth()));
        g2.drawLine(p.x, p.y, p.x, p.y + p.height);
    }

    @Override
    protected void paintTicksAndLabels(Graphics2D g2, FontHandler fonts) {
        Rectangle p = getPlotArea();
        TickRange r = getRange();
        int axisX = p.x;

        // --- minor tick marks -----------------------------------------
        if (isDrawMinorTicks()) {
            g2.setColor(getTickColor());
            g2.setStroke(new BasicStroke(1.0f));
            double[] minors = r.getMinorTicks();
            for (int i = 0; i < minors.length; i++) {
                int py = (int) Math.round(scale(minors[i]));
                g2.drawLine(axisX, py, axisX - getMinorTickLength(), py);
            }
        }

        // --- major tick marks + numeric labels --------------------------
        Font font = fonts.getTickLabelFont();
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);
        double[] majors = r.getMajorTicks();
        for (int i = 0; i < majors.length; i++) {
            int py = (int) Math.round(scale(majors[i]));
            g2.setColor(getTickColor());
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawLine(axisX, py, axisX - getMajorTickLength(), py);
            if (isDrawTickLabels()) {
                String label = r.formatLabel(majors[i]);
                int w = fm.stringWidth(label);
                g2.setColor(getTickLabelColor());
                // right-aligned so all labels share the same right edge,
                // vertically centered on the tick
                g2.drawString(label,
                        axisX - getMajorTickLength() - LayoutConstants.TICK_LABEL_GAP - w,
                        py + fm.getAscent() / 2);
            }
        }
    }
}
