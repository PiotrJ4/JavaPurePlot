package graphing.layout;

import java.awt.Graphics2D;
import java.awt.Insets;

import graphing.PlotXY;
import graphing.labels.FontHandler;
import graphing.scale.TickRange;
import graphing.utils.LayoutConstants;

/**
 * Dynamic margin computation (project brief, section 3, OMEGA-09).
 *
 * <p>Margins are recomputed on every paint from the actual font metrics,
 * the current tick labels and the configured tick lengths, so text can
 * never be clipped, whatever the font, the data range or the locale number
 * formatting.</p>
 *
 * <p>Reconciliation note: the brief's section 9 lists margins (step 2)
 * before the tick ranges (step 3), but margins need the tick labels'
 * widths. PlotXY therefore computes ranges first and margins second; see
 * README "Spec reconciliations".</p>
 *
 * <p>Owner: OMEGA-09 (Phase 3).</p>
 */
public final class MarginCalculator {

    public MarginCalculator() { }

    /**
     * Computes the margins for the next paint.
     *
     * <p>Top: title. Bottom: X tick marks + tick labels + X axis label.
     * Left: Y tick marks + widest Y tick label + (rotated) Y axis label.
     * Right: padding + half of the widest X tick label, because the label
     * of the last X tick is centered on the plot's right edge and
     * overhangs it.</p>
     */
    public Insets calculateMargins(Graphics2D g2, PlotXY plot) {
        FontHandler fonts = plot.getFontHandler();

        java.awt.Font tickFont = fonts.getTickLabelFont();
        int tickTextHeight = fonts.getTextHeight(g2, tickFont);
        int labelTextHeight = fonts.getTextHeight(g2, fonts.getAxisLabelFont());
        int titleTextHeight = fonts.getTextHeight(g2, fonts.getTitleFont());

        // ---- top: title -------------------------------------------------
        int top = LayoutConstants.PADDING;
        if (!plot.getTitle().isEmpty()) {
            top += titleTextHeight + LayoutConstants.GAP;
        }

        // ---- bottom: x ticks, tick labels, x axis label --------------------
        int bottom = LayoutConstants.PADDING
                + plot.getXAxis().getMajorTickLength()
                + LayoutConstants.TICK_LABEL_GAP
                + tickTextHeight;
        if (!plot.getXLabel().isEmpty()) {
            bottom += labelTextHeight + LayoutConstants.GAP;
        }

        // ---- left: y ticks, tick labels, rotated y axis label --------------
        int widestYLabel = 0;
        TickRange yRange = plot.getCurrentYRange();
        if (yRange != null) {
            double[] majors = yRange.getMajorTicks();
            for (int i = 0; i < majors.length; i++) {
                widestYLabel = Math.max(widestYLabel,
                        fonts.getTextWidth(g2, yRange.formatLabel(majors[i]), tickFont));
            }
        }
        int left = LayoutConstants.PADDING
                + plot.getYAxis().getMajorTickLength()
                + LayoutConstants.TICK_LABEL_GAP
                + widestYLabel;
        if (!plot.getYLabel().isEmpty()) {
            left += labelTextHeight + LayoutConstants.GAP;
        }

        // ---- right: padding + last x label overhang -------------------------
        int widestXLabel = 0;
        TickRange xRange = plot.getCurrentXRange();
        if (xRange != null) {
            double[] majors = xRange.getMajorTicks();
            for (int i = 0; i < majors.length; i++) {
                widestXLabel = Math.max(widestXLabel,
                        fonts.getTextWidth(g2, xRange.formatLabel(majors[i]), tickFont));
            }
        }
        int right = LayoutConstants.PADDING + Math.max(4, widestXLabel / 2);

        return new Insets(top, left, bottom, right);
    }
}
