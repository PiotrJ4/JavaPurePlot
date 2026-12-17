package graphing.labels;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * Central font management and text measurement for all text elements of
 * the chart (project brief, section 3).
 *
 * <p>Logical AWT fonts ("SansSerif") are used on purpose: they exist on
 * every JRE, including headless Linux, keeping the zero-dependency
 * promise. The scale factor allows applications to grow or shrink all
 * chart text uniformly.</p>
 *
 * <p>Owner: OMEGA-07 (Phase 2).</p>
 */
public final class FontHandler {

    public static final String DEFAULT_FAMILY = "SansSerif";

    private String family = DEFAULT_FAMILY;
    private int tickSize = 12;
    private int labelSize = 13;
    private int titleSize = 16;
    private double scale = 1.0;

    public FontHandler() { }

    public Font getTickLabelFont() { return new Font(family, Font.PLAIN, scaled(tickSize)); }
    public Font getAxisLabelFont() { return new Font(family, Font.BOLD, scaled(labelSize)); }
    public Font getTitleFont() { return new Font(family, Font.BOLD, scaled(titleSize)); }

    private int scaled(int size) {
        return Math.max(6, (int) Math.round(size * scale));
    }

    /** Measured width of a string in the given font (px). */
    public int getTextWidth(Graphics2D g2, String text, Font font) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return g2.getFontMetrics(font).stringWidth(text);
    }

    /** Measured line height of the given font (px). */
    public int getTextHeight(Graphics2D g2, Font font) {
        return g2.getFontMetrics(font).getHeight();
    }

    /** Direct metrics access for callers that need ascent/descent. */
    public FontMetrics getMetrics(Graphics2D g2, Font font) {
        return g2.getFontMetrics(font);
    }

    // ------------------------------------------------------------------
    // fluent configuration
    // ------------------------------------------------------------------

    public FontHandler setFamily(String family) {
        this.family = (family == null || family.isEmpty()) ? DEFAULT_FAMILY : family;
        return this;
    }

    public FontHandler setTickFontSize(int px) { this.tickSize = Math.max(6, px); return this; }
    public FontHandler setLabelFontSize(int px) { this.labelSize = Math.max(6, px); return this; }
    public FontHandler setTitleFontSize(int px) { this.titleSize = Math.max(6, px); return this; }

    /** Uniform multiplier for all chart text (e.g. 1.25 for large displays). */
    public FontHandler setScale(double scale) {
        this.scale = Math.max(0.25, scale);
        return this;
    }

    public String getFamily() { return family; }
    public int getTickFontSize() { return tickSize; }
    public int getLabelFontSize() { return labelSize; }
    public int getTitleFontSize() { return titleSize; }
    public double getScale() { return scale; }
}
